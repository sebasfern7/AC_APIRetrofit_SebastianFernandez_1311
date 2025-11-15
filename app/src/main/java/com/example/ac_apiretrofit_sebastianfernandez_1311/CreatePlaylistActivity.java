package com.example.ac_apiretrofit_sebastianfernandez_1311;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.CreatePlaylistRequest;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.Playlist;
import com.example.ac_apiretrofit_sebastianfernandez_1311.service.RetrofitClient;
import com.example.ac_apiretrofit_sebastianfernandez_1311.service.SpotifyService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import retrofit2.Call;
import retrofit2.Callback;

public class CreatePlaylistActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "extra_user_id";
    public static final String EXTRA_ACCESS_TOKEN = "extra_access_token";

    private static final String TAG = "CreatePlaylistActivity";

    private ImageView playlistPreviewImage;
    private EditText imageUrlInput;
    private EditText playlistNameInput;
    private EditText playlistDescriptionInput;
    private Switch playlistPublicSwitch;
    private Button savePlaylistButton;

    private SpotifyService spotifyService;
    private OkHttpClient httpClient = new OkHttpClient();
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private String userId;
    private String accessToken;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_playlist);

        playlistPreviewImage = findViewById(R.id.playlistPreviewImage);
        imageUrlInput = findViewById(R.id.playlistImageUrlInput);
        playlistNameInput = findViewById(R.id.playlistNameInput);
        playlistDescriptionInput = findViewById(R.id.playlistDescriptionInput);
        playlistPublicSwitch = findViewById(R.id.playlistPublicSwitch);
        savePlaylistButton = findViewById(R.id.savePlaylistButton);

        spotifyService = RetrofitClient.getInstance().getSpotifyService();
        userId = getIntent().getStringExtra(EXTRA_USER_ID);
        accessToken = getIntent().getStringExtra(EXTRA_ACCESS_TOKEN);

        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(accessToken)) {
            Toast.makeText(this, R.string.error_creating_playlist, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        imageUrlInput.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePreviewImage(s.toString());
            }
        });

        savePlaylistButton.setOnClickListener(v -> createPlaylist());
    }

    private void updatePreviewImage(String url) {
        if (TextUtils.isEmpty(url)) {
            playlistPreviewImage.setImageResource(R.drawable.playlist_placeholder);
            return;
        }

        Glide.with(this)
                .load(url)
                .placeholder(R.drawable.playlist_placeholder)
                .into(playlistPreviewImage);
    }

    private void createPlaylist() {
        String name = playlistNameInput.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            playlistNameInput.setError(getString(R.string.playlist_name_hint));
            return;
        }

        toggleLoading(true);
        String description = playlistDescriptionInput.getText().toString().trim();
        boolean isPublic = playlistPublicSwitch.isChecked();
        CreatePlaylistRequest request = new CreatePlaylistRequest(name, description, isPublic);

        spotifyService.createPlaylist("Bearer " + accessToken, userId, request)
                .enqueue(new Callback<Playlist>() {
                    @Override
                    public void onResponse(Call<Playlist> call, Response<Playlist> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Log.e(TAG, "Error creating playlist: " + response.code());
                            showCreationError();
                            return;
                        }

                        Playlist created = response.body();
                        String imageUrl = imageUrlInput.getText().toString().trim();
                        if (TextUtils.isEmpty(imageUrl)) {
                            finishSuccess();
                        } else {
                            uploadPlaylistImage(created.getId(), imageUrl);
                        }
                    }

                    @Override
                    public void onFailure(Call<Playlist> call, Throwable t) {
                        Log.e(TAG, "Error creating playlist", t);
                        showCreationError();
                    }
                });
    }

    private void uploadPlaylistImage(String playlistId, String imageUrl) {
        executorService.execute(() -> {
            try {
                Request request = new Request.Builder().url(imageUrl).build();
                Response response = httpClient.newCall(request).execute();
                if (!response.isSuccessful() || response.body() == null) {
                    Log.e(TAG, "Failed to download image for playlist");
                    runOnUiThread(this::finishSuccess);
                    return;
                }

                byte[] data = response.body().bytes();
                Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                if (bitmap == null) {
                    runOnUiThread(this::finishSuccess);
                    return;
                }

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                String base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP);

                RequestBody body = RequestBody.create(MediaType.parse("image/jpeg"), base64Image);
                spotifyService.uploadPlaylistCover("Bearer " + accessToken, playlistId, body)
                        .enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                runOnUiThread(() -> {
                                    if (!response.isSuccessful()) {
                                        Log.e(TAG, "Image upload failed: " + response.code());
                                    }
                                    finishSuccess();
                                });
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Log.e(TAG, "Image upload error", t);
                                runOnUiThread(() -> finishSuccess());
                            }
                        });
            } catch (IOException e) {
                Log.e(TAG, "Error downloading image", e);
                runOnUiThread(this::finishSuccess);
            }
        });
    }

    private void showCreationError() {
        runOnUiThread(() -> {
            toggleLoading(false);
            Toast.makeText(this, R.string.error_creating_playlist, Toast.LENGTH_SHORT).show();
        });
    }

    private void finishSuccess() {
        Toast.makeText(this, R.string.playlist_created_success, Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private void toggleLoading(boolean loading) {
        savePlaylistButton.setEnabled(!loading);
        savePlaylistButton.setText(loading ? getString(R.string.save_playlist) + "..." : getString(R.string.save_playlist));
    }

    private abstract static class SimpleTextWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
        @Override public void afterTextChanged(Editable s) {}
    }
}

