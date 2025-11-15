package com.example.ac_apiretrofit_sebastianfernandez_1311.model;

import com.google.gson.annotations.SerializedName;

public class PerfilSpotify {
    @SerializedName("country")
    private String country;
    @SerializedName("display_name")
    private String displayName;
    @SerializedName("email")
    private String email;
    @SerializedName("followers")
    private Followers followers;
    @SerializedName("href")
    private String href;
    @SerializedName("id")
    private String id;
    @SerializedName("images")
    private Image[] images;
    @SerializedName("product")
    private String product;
    @SerializedName("type")
    private String type;
    @SerializedName("uri")
    private String uri;

    // Getters
    public String getCountry() { return country; }
    public String getDisplayName() { return displayName; }
    public String getEmail() { return email; }
    public Followers getFollowers() { return followers; }
    public String getHref() { return href; }
    public String getId() { return id; }
    public Image[] getImages() { return images == null ? new Image[0] : images; }
    public String getProduct() { return product; }
    public String getType() { return type; }
    public String getUri() { return uri; }
}