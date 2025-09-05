package com.example.myapplication.fragment;

import android.app.Dialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.activity.MusicPlayerActivity;
import com.example.myapplication.adapter.MusicListDialogAdapter;
import com.example.myapplication.data.MusicInfo;

import java.util.List;
import java.util.Random;

public class MusicListDialogFragment extends DialogFragment implements MusicListDialogAdapter.OnItemDeleteListener, MusicListDialogAdapter.OnItemClickListener {

    private List<MusicInfo> musicList;
    private TextView tvSongSum;
    private MusicPlayerActivity activity;
    private MusicListDialogAdapter adapter;

    public List<MusicInfo> getMusicList() {
        return musicList;
    }

    public void setMusicList(List<MusicInfo> musicList) {
        this.musicList = musicList;
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_music_list, container, false);

        RecyclerView rvMusicList = view.findViewById(R.id.rv_music_list);
        rvMusicList.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new MusicListDialogAdapter(musicList, this, this);
        rvMusicList.setAdapter(adapter);

        tvSongSum = view.findViewById(R.id.tv_song_sum);
        tvSongSum.setText(String.valueOf(musicList.size()));

        return view;
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        if (window != null) {
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = WindowManager.LayoutParams.MATCH_PARENT;
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            params.gravity = Gravity.BOTTOM;
            params.windowAnimations = R.style.BottomSheetAnimation;
            window.setAttributes(params);
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    @Override
    public void onItemDelete(int position) {
        musicList.remove(position);
        tvSongSum.setText(String.valueOf(musicList.size()));
        adapter.notifyItemRemoved(position);

        // 处理删除当前播放音乐的情况
        if (activity != null) {
            int currentPosition = activity.getCurrentPosition();
            if (position == currentPosition) {
                if (musicList.isEmpty()) {
                    // 如果删除后播放列表为空,则直接关闭播放列表,返回首页,隐藏首页悬浮View
                    dismiss();
                    activity.finish();
                    // 隐藏首页悬浮View的逻辑需要根据实际情况添加
                } else {
                    int playMode = activity.getPlayMode();
                    switch (playMode) {
                        case 0: // 顺序播放
                        case 1: // 单曲循环
                            // 直接播放下十首音乐,如果当前音乐是最后一首,自动播放第一首音乐
                            currentPosition = (currentPosition + 10) % musicList.size();
                            break;
                        case 2: // 随机播放
                            Random random = new Random();
                            currentPosition = random.nextInt(musicList.size());
                            break;
                    }
                    activity.playMusic(currentPosition);
                    activity.setCurrentPosition(currentPosition);
                    activity.updateMusicInfo();
                    activity.updateFragments();
                }
            }
        }
    }

    @Override
    public void onItemClick(int position) {
        if (activity != null) {
            activity.playMusic(position);
            activity.setCurrentPosition(position);
            activity.updateMusicInfo();
            activity.updateFragments();
            dismiss(); // 可选：点击后关闭对话框
        }
    }

    private void updatePlayModeIcon(ImageView iv) {
        if (activity == null) return;
        int playMode = activity.getPlayMode();
        switch (playMode) {
            case 0: // 顺序模式
                iv.setImageResource(R.drawable.order_mode);
                break;
            case 1: // 单曲循环
                iv.setImageResource(R.drawable.single_mode);
                break;
            case 2: // 随机模式
                iv.setImageResource(R.drawable.random_mode);
                break;
        }
    }
}