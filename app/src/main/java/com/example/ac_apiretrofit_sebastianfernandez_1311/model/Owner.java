package com.example.ac_apiretrofit_sebastianfernandez_1311.model;

import com.google.gson.annotations.SerializedName;

public class Owner {

    @SerializedName("display_name")
    private String displayName;

    @SerializedName("id")
    private String id;

    public String getDisplayName() {
        return displayName;
    }

    public String getId() {
        return id;
    }
}
