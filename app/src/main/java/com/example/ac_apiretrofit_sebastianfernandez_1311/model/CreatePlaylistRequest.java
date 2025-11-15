package com.example.ac_apiretrofit_sebastianfernandez_1311.model;

import com.google.gson.annotations.SerializedName;

public class CreatePlaylistRequest {
    @SerializedName("name")
    private String name;
    @SerializedName("description")
    private String description;
    @SerializedName("public")
    private boolean isPublic;

    public CreatePlaylistRequest(String name, String description, boolean isPublic) {
        this.name = name;
        this.description = description;
        this.isPublic = isPublic;
    }
}