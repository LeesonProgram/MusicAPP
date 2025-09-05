package com.example.myapplication.adapter;

import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import com.example.myapplication.data.HomePageInfo;
import com.example.myapplication.data.MusicInfo;
import com.example.myapplication.R;

import java.util.List;

public class TwoColumnAdapter {

    public static void bind(View itemView, HomePageInfo module) {

        TextView title = itemView.findViewById(R.id.tv_title4);
        title.setText("热门金曲");
        GridLayout gridLayout = itemView.findViewById(R.id.grid_layout);
        List<MusicInfo> musics = module.getMusicInfoList();

        for (int i = 0; i < gridLayout.getChildCount() && i < musics.size(); i++) {
            View child = gridLayout.getChildAt(i);
            MusicInfo music = musics.get(i);
            MusicAdapter.bindItem(child, music);
            // 子项点击事件
            int finalI = i;
            child.setOnClickListener(v -> MusicAdapter.showToast(v.getContext(), musics, finalI));
            child.findViewById(R.id.iv_add).setOnClickListener(v -> MusicAdapter.showAddToast(v.getContext(), music));
        }
    }
}
