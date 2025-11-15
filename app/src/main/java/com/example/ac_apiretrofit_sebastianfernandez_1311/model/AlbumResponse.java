package com.example.ac_apiretrofit_sebastianfernandez_1311.model;

import com.google.gson.annotations.SerializedName;

public class AlbumResponse {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("images")
    private Image[] images;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Image[] getImages() {
        return images == null ? new Image[0] : images;
    }
}

