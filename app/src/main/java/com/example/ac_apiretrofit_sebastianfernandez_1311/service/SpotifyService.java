package com.example.ac_apiretrofit_sebastianfernandez_1311.service;

import com.example.ac_apiretrofit_sebastianfernandez_1311.model.AlbumResponse;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.CreatePlaylistRequest;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.PerfilSpotify;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.Playlist;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.PlaylistsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import okhttp3.RequestBody;
import retrofit2.http.Path;
import retrofit2.http.PUT;

public interface SpotifyService {

    @GET("v1/me")
    Call<PerfilSpotify> getPerfil(@Header("Authorization") String token);

    @GET("v1/me/playlists")
    Call<PlaylistsResponse> getPlaylists(@Header("Authorization") String token);

    @GET("v1/albums/{album_id}")
    Call<AlbumResponse> getAlbum(
            @Header("Authorization") String token,
            @Path("album_id") String albumId
    );

    @POST("v1/users/{user_id}/playlists")
    Call<Playlist> createPlaylist(
            @Header("Authorization") String token,
            @Path("user_id") String userId,
            @Body CreatePlaylistRequest request
    );

    @PUT("v1/playlists/{playlist_id}/images")
    Call<Void> uploadPlaylistCover(
            @Header("Authorization") String token,
            @Path("playlist_id") String playlistId,
            @Body RequestBody base64Image
    );
}