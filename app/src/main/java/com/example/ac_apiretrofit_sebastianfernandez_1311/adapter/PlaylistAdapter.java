package com.example.ac_apiretrofit_sebastianfernandez_1311.adapter;

import com.example.ac_apiretrofit_sebastianfernandez_1311.R;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ac_apiretrofit_sebastianfernandez_1311.R;
import com.example.ac_apiretrofit_sebastianfernandez_1311.model.Playlist;

import java.util.ArrayList;
import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.PlaylistViewHolder> {

    private List<Playlist> playlists = new ArrayList<>();

    public void setPlaylists(List<Playlist> playlists) {
        this.playlists.clear();
        this.playlists.addAll(playlists);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PlaylistViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.playlist_item, parent, false);
        return new PlaylistViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaylistViewHolder holder, int position) {
        Playlist playlist = playlists.get(position);
        holder.name.setText(playlist.getName());

        String description = playlist.getDescription();
        if (TextUtils.isEmpty(description)) {
            description = holder.itemView.getContext().getString(R.string.playlist_no_description);
        }
        holder.description.setText(description);

        if (playlist.getImages().length > 0 && playlist.getImages()[0] != null && !TextUtils.isEmpty(playlist.getImages()[0].getUrl())) {
            Glide.with(holder.itemView.getContext())
                    .load(playlist.getImages()[0].getUrl())
                    .into(holder.image);
        } else {
            holder.image.setImageResource(R.drawable.playlist_placeholder);
        }
    }

    @Override
    public int getItemCount() {
        return playlists.size();
    }

    public static class PlaylistViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name;
        TextView description;

        public PlaylistViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.playlistImage);
            name = itemView.findViewById(R.id.playlistName);
            description = itemView.findViewById(R.id.playlistDescription);
        }
    }
}