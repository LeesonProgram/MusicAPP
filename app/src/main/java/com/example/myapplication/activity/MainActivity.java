package com.example.myapplication.activity;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.myapplication.fragment.HomeFragment;
import com.example.myapplication.fragment.MusicListDialogFragment;
import com.example.myapplication.R;

import android.view.View;
import android.widget.ImageView;

public class MainActivity extends AppCompatActivity {
    private HomeFragment homeFragment;

    private MusicListDialogFragment musicListDialogFragment;

    public MusicListDialogFragment getMusicListDialogFragment() {
        return musicListDialogFragment;
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();

//        ImageView ivPlaylist = findViewById(R.id.ivPlaylist1);
//        if (ivPlaylist != null) {
//            ivPlaylist.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    // 打开 MusicListDialogFragment
//                    openMusicListDialogFragment();
//                }
//            });
//        }
//        findViewById(R.id.playbackbar_root).setOnClickListener(v -> jumpToMusicPlayer());
    }

    private void jumpToMusicPlayer() {
        Intent intent = new Intent(this, MusicPlayerActivity.class);
        startActivity(intent);
        // 应用从底部向上滑入的动画（需创建动画资源）
        overridePendingTransition(R.anim.slide_in_up, 0);
    }

    private void openMusicListDialogFragment() {
        // 获取 FragmentManager
        FragmentManager fragmentManager = getSupportFragmentManager();
        // 创建 MusicListDialogFragment 实例
        MusicListDialogFragment musicListDialogFragment = new MusicListDialogFragment();
        // 显示对话框
        musicListDialogFragment.show(fragmentManager, "MusicListDialogFragment");
    }
}
