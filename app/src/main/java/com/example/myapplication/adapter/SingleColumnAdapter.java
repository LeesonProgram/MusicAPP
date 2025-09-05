package com.example.myapplication.adapter;

import android.view.View;
import android.widget.TextView;

import com.example.myapplication.data.HomePageInfo;
import com.example.myapplication.data.MusicInfo;
import com.example.myapplication.R;

public class SingleColumnAdapter {
    public static void bind(View itemView, HomePageInfo module) {

        TextView title = itemView.findViewById(R.id.tv_title3);
        title.setText("每日推荐");
        // 绑定第一个音乐项
        if (!module.getMusicInfoList().isEmpty()) {
            MusicInfo music = module.getMusicInfoList().get(0);
            View itemContainer = itemView.findViewById(R.id.item);
            MusicAdapter.bindItem(itemContainer, music);
            // 点击事件
            itemContainer.setOnClickListener(v ->
                    MusicAdapter.showToast(v.getContext(), module.getMusicInfoList(), 0)
            );
            // +号点击事件
            itemContainer.findViewById(R.id.iv_add).setOnClickListener(v -> MusicAdapter.showAddToast(v.getContext(), music));
        }
    }
}