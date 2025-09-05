package com.example.myapplication.adapter;

import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.bumptech.glide.Glide;
import com.example.myapplication.data.MusicInfo;
import com.example.myapplication.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class BannerAdapter extends PagerAdapter {
    private final List<MusicInfo> banners;
    private final LinearLayout indicatorContainer;
    private final ViewPager viewPager;
    private Timer autoTimer;
    private List<View> indicators;

    public BannerAdapter(List<MusicInfo> banners, ViewPager viewPager, LinearLayout indicatorContainer) {
        this.banners = banners;
        this.viewPager = viewPager;
        this.indicatorContainer = indicatorContainer;
        initIndicators();
        startAutoLoop();
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                updateIndicators(position % banners.size());
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });
    }

    // 初始化指示器
    private void initIndicators() {
        indicators = new ArrayList<>();
        indicatorContainer.removeAllViews();
        for (int i = 0; i < banners.size(); i++) {
            View indicator = new View(indicatorContainer.getContext());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dpToPx(20), // 指示器宽度
                    dpToPx(3)   // 指示器高度
            );
            params.setMargins(dpToPx(3), 0, dpToPx(3), 0);
            indicator.setLayoutParams(params);
            indicator.setBackgroundResource(R.drawable.indicator_normal);
            indicatorContainer.addView(indicator);
            indicators.add(indicator);
        }
        updateIndicators(0);
    }

    // 更新指示器状态
    private void updateIndicators(int position) {
        for (int i = 0; i < indicators.size(); i++) {
            if (i == position) {
                indicators.get(i).setBackgroundResource(R.drawable.indicator_selected);
            } else {
                indicators.get(i).setBackgroundResource(R.drawable.indicator_normal);
            }
        }
    }

    // dp转px
    private int dpToPx(int dp) {
        float density = indicatorContainer.getContext().getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    // 启动自动轮播（3秒切换一次）
    private void startAutoLoop() {
        if (banners.size() <= 1) return; // 单张不轮播
        autoTimer = new Timer();
        autoTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                new Handler(Looper.getMainLooper()).post(() -> {
                    int current = viewPager.getCurrentItem();
                    viewPager.setCurrentItem(current + 1);
                });
            }
        }, 3000, 3000);
    }

    // 停止轮播（页面销毁时调用）
    public void stopAutoLoop() {
        if (autoTimer != null) {
            autoTimer.cancel();
            autoTimer = null;
        }
    }

    @Override
    public int getCount() {
        return banners.size() > 1 ? Integer.MAX_VALUE : banners.size(); // 无限循环
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        int realPos = position % banners.size();
        // 加载banner布局（item.xml复用歌曲项布局）
        View itemView = LayoutInflater.from(container.getContext())
                .inflate(R.layout.item, container, false);
        ImageView cover = itemView.findViewById(R.id.iv_cover);
        // 加载封面图
        Glide.with(container).load(banners.get(realPos).getCoverUrl()).into(cover);
        // banner点击事件（显示歌曲名）
        itemView.setOnClickListener(v -> {
            String songName = banners.get(realPos).getMusicName();
            //            MusicAdapter.showToast(container.getContext(), songName);
            MusicAdapter.showToast(container.getContext(), banners, realPos);
        });
        itemView.findViewById(R.id.iv_add).setOnClickListener(v -> {
            MusicInfo music = banners.get(realPos);
            MusicAdapter.showAddToast(container.getContext(), music);
        });
        container.addView(itemView);
        return itemView;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }
}