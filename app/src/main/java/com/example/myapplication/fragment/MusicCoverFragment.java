package com.example.myapplication.fragment;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.palette.graphics.Palette;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.myapplication.MusicCoverView;
import com.example.myapplication.R;

public class MusicCoverFragment extends Fragment {
    private LinearLayout rootLayout;
    private OnColorReceivedListener listener;
    private MusicCoverView musicCoverView;

    public interface OnColorReceivedListener {
        void onColorReceived(int color);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.song_cover, container, false);
        rootLayout = view.findViewById(R.id.song_cover_root);
        musicCoverView = view.findViewById(R.id.music_cover ); // 假设布局文件中有一个 id 为 music_cover_view 的 MusicCoverView

        // 获取歌曲图片URL
        Bundle args = getArguments();
        if (args != null) {
            String coverUrl = args.getString("cover_url");
            if (coverUrl != null) {
                loadCoverImage(coverUrl);
            }
        }

        return view;
    }

    // 设置监听器
    public void setOnColorReceivedListener(OnColorReceivedListener listener) {
        this.listener = listener;
    }

    public void loadCoverImage(String coverUrl) {
        Glide.with(this)
                .asBitmap()
                .load(coverUrl)
                .into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        setBackgroundColor(resource);
                        musicCoverView.setCoverBitmap(resource); // 将加载的 Bitmap 对象传递给 MusicCoverView
                    }
                });
    }

    private void setBackgroundColor(Bitmap bitmap) {
        Palette.from(bitmap).generate(palette -> {
            Palette.Swatch swatch = palette.getDominantSwatch();
            if (swatch != null) {
                int color = swatch.getRgb();
                rootLayout.setBackgroundColor(color);
                // 调用监听器方法传递颜色
                if (listener != null) {
                    listener.onColorReceived(color);
                }
            }
        });
    }
}