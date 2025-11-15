package com.example.ac_apiretrofit_sebastianfernandez_1311.model;

import com.google.gson.annotations.SerializedName;

public class Playlist {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("images")
    private Image[] images;

    @SerializedName("owner")
    private Owner owner;

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Image[] getImages() {
        return images == null ? new Image[0] : images;
    }

    public Owner getOwner() {
        return owner;
    }
}
