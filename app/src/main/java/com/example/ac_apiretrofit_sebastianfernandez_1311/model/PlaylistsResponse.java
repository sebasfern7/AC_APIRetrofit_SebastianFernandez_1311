package com.example.ac_apiretrofit_sebastianfernandez_1311.model;

import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class PlaylistsResponse {

    @SerializedName("items")
    private List<Playlist> items;

    public List<Playlist> getItems() {
        return items == null ? Collections.emptyList() : items;
    }
}
