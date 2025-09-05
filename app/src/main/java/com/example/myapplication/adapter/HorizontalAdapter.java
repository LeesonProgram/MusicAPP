package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.data.MusicInfo;
import com.example.myapplication.R;

import java.util.List;

public class HorizontalAdapter extends RecyclerView.Adapter<HorizontalAdapter.ViewHolder> {
    private final List<MusicInfo> musicList;

    public HorizontalAdapter(List<MusicInfo> musicList) {
        this.musicList = musicList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MusicInfo music = musicList.get(position);
        MusicAdapter.bindItem(holder.itemView, music);
        // 点击事件：传入当前模块的音乐列表（musicList）和位置（position）
        holder.itemView.setOnClickListener(v ->
                MusicAdapter.showToast(v.getContext(), musicList, position)
        );

        holder.itemView.findViewById(R.id.iv_add).setOnClickListener(v ->
                MusicAdapter.showAddToast(v.getContext(), music)
        );
    }

    @Override
    public int getItemCount() {
        return musicList.size();
    }

    // 内部类 ViewHolder
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}