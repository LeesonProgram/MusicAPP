package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.bumptech.glide.Glide;
import com.example.myapplication.fragment.MusicListDialogFragment;
import com.example.myapplication.activity.MainActivity;
import com.example.myapplication.activity.MusicPlayerActivity;
import com.example.myapplication.data.MusicInfo;
import com.example.myapplication.R;

import java.util.ArrayList;
import java.util.List;

public class MusicAdapter {

    public static void bindItem(View itemView, MusicInfo music) {

        ImageView cover = itemView.findViewById(R.id.iv_cover);

        Glide.with(itemView)
                .load(music.getCoverUrl())
                .override(300, 300)
                .into(cover);

        TextView songName = itemView.findViewById(R.id.tv_song_name);
        songName.setText(music.getMusicName());

        TextView artist = itemView.findViewById(R.id.tv_artist);
        artist.setText(music.getAuthor());
    }

    public static void showToast(Context context, List<MusicInfo> musicList, int currentPosition) {

        String songName = musicList.get(currentPosition).getMusicName();
        Toast.makeText(context, songName, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(context, MusicPlayerActivity.class);

        intent.putParcelableArrayListExtra("music_list", (ArrayList<MusicInfo>) musicList);
        intent.putExtra("current_position", currentPosition);
        context.startActivity(intent);
    }

    public static void showAddToast(Context context, MusicInfo music) {
        Toast.makeText(context, "将《" + music.getMusicName() + "》添加到音乐列表", Toast.LENGTH_SHORT).show();

        // 获取 MainActivity 实例
        MainActivity mainActivity = (MainActivity) ((FragmentActivity) context);
        // 获取 MusicListDialogFragment 实例

        MusicListDialogFragment musicListDialogFragment = mainActivity.getMusicListDialogFragment();
        if (musicListDialogFragment == null) {
            musicListDialogFragment = new MusicListDialogFragment();
        }

        // 获取当前播放列表
        List<MusicInfo> currentMusicList = musicListDialogFragment.getMusicList();
        if (currentMusicList == null) {
            currentMusicList = new ArrayList<>();
        }

        // 检查歌曲是否已经存在于列表中
        if (!currentMusicList.contains(music)) {
            currentMusicList.add(music);
        }

        // 更新 MusicListDialogFragment 的音乐列表
        musicListDialogFragment.setMusicList(currentMusicList);
        // 通知适配器数据发生变化
        if (musicListDialogFragment.getView() != null) {
            androidx.recyclerview.widget.RecyclerView rvMusicList = musicListDialogFragment.getView().findViewById(R.id.rv_music_list);
            if (rvMusicList.getAdapter() != null) {
                rvMusicList.getAdapter().notifyDataSetChanged();
            }
        }
    }
}