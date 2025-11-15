package com.example.ac_apiretrofit_sebastianfernandez_1311;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ac_apiretrofit_sebastianfernandez_1311.adapter.PlaylistAdapter;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.AlbumResponse;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.PerfilSpotify;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.Playlist;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.PlaylistsResponse;
import com.example.ac_apiretrofit_sebastianfernandez_1311.service.RetrofitClient;
import com.example.ac_apiretrofit_sebastianfernandez_1311.service.SpotifyService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String ACCESS_TOKEN = "BQD8a7-EL9lnmYR_itPUq30YUtSo636o-qLxuIRyG6ZdG1-6rxUCB_CK34BPpcaQNcwWlF3NAkpwC2hKwdEuivx3id_Zu6h2wXTTQbviZOBWJsnXiyLTWhGp3na3shlDzEyaWqdl9wzO_nBISM4mXJF4H5hh5XTp6OzaxGKtFwaQiM-rmocKrGer38ExDuaZpqOOXtCtHfn9IFqLYdMMQKQ2RIHbt1cW7CNj5_EWJIcygGcdwLGi"; // Reemplaza con tu access token
    private static final String FAVORITE_ALBUM_ID = "0fO1KemWL2uCCQmM22iKlj";

    private ImageView profilePic;
    private ImageView albumCover;
    private TextView username;
    private TextView followers;
    private TextView albumName;
    private RecyclerView playlistsRecyclerView;
    private Button createPlaylistButton;
    private static final int REQUEST_CREATE_PLAYLIST = 1001;
    private PlaylistAdapter playlistAdapter;
    private SpotifyService spotifyService;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        profilePic = findViewById(R.id.profilePic);
        username = findViewById(R.id.username);
        followers = findViewById(R.id.followers);
        albumCover = findViewById(R.id.albumCover);
        albumName = findViewById(R.id.albumName);
        playlistsRecyclerView = findViewById(R.id.playlistsRecyclerView);
        createPlaylistButton = findViewById(R.id.createPlaylistButton);
        createPlaylistButton.setEnabled(false);
        createPlaylistButton.setOnClickListener(v -> {
            if (TextUtils.isEmpty(currentUserId)) {
                Toast.makeText(MainActivity.this, R.string.error_loading_profile, Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(MainActivity.this, CreatePlaylistActivity.class);
            intent.putExtra(CreatePlaylistActivity.EXTRA_USER_ID, currentUserId);
            intent.putExtra(CreatePlaylistActivity.EXTRA_ACCESS_TOKEN, ACCESS_TOKEN);
            startActivityForResult(intent, REQUEST_CREATE_PLAYLIST);
        });

        playlistsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        playlistAdapter = new PlaylistAdapter();
        playlistsRecyclerView.setAdapter(playlistAdapter);

        spotifyService = RetrofitClient.getInstance().getSpotifyService();

        fetchPerfil();
        fetchPlaylists();
        fetchFavoriteAlbum();
    }

    private void fetchPerfil() {
        spotifyService.getPerfil("Bearer " + ACCESS_TOKEN)
                .enqueue(new Callback<PerfilSpotify>() {
                    @Override
                    public void onResponse(Call<PerfilSpotify> call, Response<PerfilSpotify> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Log.e(TAG, "Error fetching perfil: " + response.code());
                            showError(R.string.error_loading_profile);
                            return;
                        }
                        PerfilSpotify perfil = response.body();
                        username.setText(perfil.getDisplayName() != null ? perfil.getDisplayName() : getString(R.string.app_name));
                        currentUserId = perfil.getId();
                        createPlaylistButton.setEnabled(!TextUtils.isEmpty(currentUserId));
                        if (perfil.getFollowers() != null) {
                            followers.setText(getString(R.string.followers_format, perfil.getFollowers().getTotal()));
                        } else {
                            followers.setText(R.string.followers_placeholder);
                        }
                        if (perfil.getImages().length > 0 && perfil.getImages()[0] != null) {
                            Glide.with(MainActivity.this)
                                    .load(perfil.getImages()[0].getUrl())
                                    .into(profilePic);
                        } else {
                            profilePic.setImageResource(R.drawable.profile_placeholder);
                        }
                    }
                    @Override
                    public void onFailure(Call<PerfilSpotify> call, Throwable t) {
                        Log.e(TAG, "Error fetching perfil: " + t.getMessage());
                        showError(R.string.error_loading_profile);
                    }
                });
    }

    private void fetchFavoriteAlbum() {
        spotifyService.getAlbum("Bearer " + ACCESS_TOKEN, FAVORITE_ALBUM_ID)
                .enqueue(new Callback<AlbumResponse>() {
                    @Override
                    public void onResponse(Call<AlbumResponse> call, Response<AlbumResponse> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Log.e(TAG, "Error fetching favorite album: " + response.code());
                            showError(R.string.error_loading_album);
                            return;
                        }
                        AlbumResponse album = response.body();
                        String name = album.getName() != null ? album.getName() : getString(R.string.favorite_album_placeholder);
                        albumName.setText(name);

                        if (album.getImages().length > 0 && album.getImages()[0] != null) {
                            Glide.with(MainActivity.this)
                                    .load(album.getImages()[0].getUrl())
                                    .into(albumCover);
                        } else {
                            albumCover.setImageResource(R.drawable.album_placeholder);
                        }
                    }
                    @Override
                    public void onFailure(Call<AlbumResponse> call, Throwable t) {
                        Log.e(TAG, "Error fetching favorite album: " + t.getMessage());
                        showError(R.string.error_loading_album);
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CREATE_PLAYLIST && resultCode == RESULT_OK) {
            fetchPlaylists();
        }
    }

    private void fetchPlaylists() {
        spotifyService.getPlaylists("Bearer " + ACCESS_TOKEN)
                .enqueue(new Callback<PlaylistsResponse>() {
                    @Override
                    public void onResponse(Call<PlaylistsResponse> call, Response<PlaylistsResponse> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            Log.e(TAG, "Error fetching playlists: " + response.code());
                            showError(R.string.error_loading_playlists);
                            return;
                        }

                        List<Playlist> playlists = response.body().getItems();
                        playlistAdapter.setPlaylists(playlists);
                    }

                    @Override
                    public void onFailure(Call<PlaylistsResponse> call, Throwable t) {
                        Log.e(TAG, "Error fetching playlists: " + t.getMessage());
                        showError(R.string.error_loading_playlists);
                    }
                });
    }

    private void showError(int messageResId) {
        Toast.makeText(this, getString(messageResId), Toast.LENGTH_SHORT).show();
    }
}