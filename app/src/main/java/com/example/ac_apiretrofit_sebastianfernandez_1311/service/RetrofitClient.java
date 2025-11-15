package com.example.ac_apiretrofit_sebastianfernandez_1311.service;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://api.spotify.com/";
    private static RetrofitClient instance;
    private SpotifyService spotifyService;

    private RetrofitClient() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        spotifyService = retrofit.create(SpotifyService.class);
    }

    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }

    public SpotifyService getSpotifyService() {
        return spotifyService;
    }
}