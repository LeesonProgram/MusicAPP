package com.example.myapplication.fragment;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.palette.graphics.Palette;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.example.myapplication.R;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class LyricsFragment extends Fragment {
    private LinearLayout rootLayout;
    private TextView tvLyrics;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 获取传递的歌词数据
        Bundle args = getArguments();
        if (args != null) {
            String lyricsUrl = args.getString("lyrics_url");
            String coverUrl = args.getString("cover_url");
            if (coverUrl != null) {
                loadCoverImage(coverUrl);
            }
            if (lyricsUrl != null) {
                loadLyrics(lyricsUrl);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.lyrics, container, false);
        rootLayout = view.findViewById(R.id.lyrics_root);
        tvLyrics = view.findViewById(R.id.tvLyrics);

        return view;
    }

    public void loadCoverImage(String coverUrl) {
        Glide.with(this)
                .asBitmap()
                .load(coverUrl)
                .into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        // 设置背景颜色
                        setBackgroundColor(resource);
                    }
                });
    }

    private void setBackgroundColor(Bitmap bitmap) {
        Palette.from(bitmap).generate(palette -> {
            Palette.Swatch swatch = palette.getDominantSwatch();
            if (swatch != null) {
                rootLayout.setBackgroundColor(swatch.getRgb());
            }
        });
    }

    public void loadLyrics(String lyricsUrl) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(lyricsUrl)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                // 处理请求失败
                Log.e("LyricsFragment", "onFailure: 请求数据失败");
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String lyrics = response.body().string();
                    new Handler(Looper.getMainLooper()).post(() -> {
                        tvLyrics.setText(lyrics);
                    });
                }
            }
        });
    }
}