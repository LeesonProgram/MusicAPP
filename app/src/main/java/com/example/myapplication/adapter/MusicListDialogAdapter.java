package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.data.MusicInfo;

import java.util.List;

public class MusicListDialogAdapter extends RecyclerView.Adapter<MusicListDialogAdapter.MusicViewHolder> {
    private List<MusicInfo> musicList;
    private OnItemDeleteListener onItemDeleteListener;
    private OnItemClickListener onItemClickListener;

    public MusicListDialogAdapter(List<MusicInfo> musicList, OnItemDeleteListener onItemDeleteListener, OnItemClickListener onItemClickListener) {
        this.musicList = musicList;
        this.onItemDeleteListener = onItemDeleteListener;
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public MusicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_music_list, parent, false);
        return new MusicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MusicViewHolder holder, int position) {
        MusicInfo music = musicList.get(position);
        holder.tvSongName.setText(music.getMusicName());
        holder.tvArtist.setText(music.getAuthor());
        holder.ivClose.setOnClickListener(v -> {
            if (onItemDeleteListener != null) {
                onItemDeleteListener.onItemDelete(position);
            }
        });
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }

    public static class MusicViewHolder extends RecyclerView.ViewHolder {
        TextView tvSongName;
        TextView tvArtist;
        ImageView ivClose;

        public MusicViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSongName = itemView.findViewById(R.id.tv_song_name);
            tvArtist = itemView.findViewById(R.id.tv_artist);
            ivClose = itemView.findViewById(R.id.iv_close);
        }
    }

    public interface OnItemDeleteListener {
        void onItemDelete(int position);
    }

    public interface OnItemClickListener {
        void onItemClick(int position);
    }
}