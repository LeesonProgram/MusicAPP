package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.example.myapplication.data.HomePageInfo;
import com.example.myapplication.R;

import java.util.List;

public class HomeAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final List<HomePageInfo> modules;
    private static final int TYPE_BANNER = 1;
    private static final int TYPE_HORIZONTAL = 2;
    private static final int TYPE_SINGLE_COLUMN = 3;
    private static final int TYPE_TWO_COLUMN = 4;

    public HomeAdapter(List<HomePageInfo> modules) {
        this.modules = modules;
    }

    @Override
    public int getItemViewType(int position) {
        return modules.get(position).getStyle();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case TYPE_BANNER:
                return new BannerViewHolder(inflater.inflate(R.layout.item1, parent, false));
            case TYPE_HORIZONTAL:
                return new HorizontalViewHolder(inflater.inflate(R.layout.item2, parent, false));
            case TYPE_SINGLE_COLUMN:
                return new SingleColumnViewHolder(inflater.inflate(R.layout.item3, parent, false));
            case TYPE_TWO_COLUMN:
                return new TwoColumnViewHolder(inflater.inflate(R.layout.item4, parent, false));
            default:
                throw new IllegalArgumentException("未知模块类型");
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        HomePageInfo module = modules.get(position);
        if (holder instanceof BannerViewHolder) {
            ((BannerViewHolder) holder).bind(module);
        } else if (holder instanceof HorizontalViewHolder) {
            ((HorizontalViewHolder) holder).bind(module);
        } else if (holder instanceof SingleColumnViewHolder) {
            ((SingleColumnViewHolder) holder).bind(module);
        } else if (holder instanceof TwoColumnViewHolder) {
            ((TwoColumnViewHolder) holder).bind(module);
        }
    }

    @Override
    public int getItemCount() {
        return modules.size();
    }

    public static class BannerViewHolder extends RecyclerView.ViewHolder {
        private ViewPager viewPager;
        private BannerAdapter bannerAdapter;

        public BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            viewPager = itemView.findViewById(R.id.view_pager_banner);
        }

        public void bind(HomePageInfo module) {
            // 初始化Banner适配器（传入音乐列表、ViewPager、指示器容器）
            bannerAdapter = new BannerAdapter(
                    module.getMusicInfoList(),
                    viewPager,
                    itemView.findViewById(R.id.indicator_container)
            );
            viewPager.setAdapter(bannerAdapter);
            // 初始位置设置为中间，实现无限循环视觉效果
            if (module.getMusicInfoList().size() > 1) {
                viewPager.setCurrentItem(Integer.MAX_VALUE / 2);
            }
        }
    }

    public static class HorizontalViewHolder extends RecyclerView.ViewHolder {
        private RecyclerView rvHorizontal;

        public HorizontalViewHolder(@NonNull View itemView) {
            super(itemView);
            rvHorizontal = itemView.findViewById(R.id.rv_horizontal);
            rvHorizontal.setLayoutManager(new LinearLayoutManager(
                    itemView.getContext(), LinearLayoutManager.HORIZONTAL, false
            ));
        }

        public void bind(HomePageInfo module) {
            // 绑定横向适配器
            HorizontalAdapter adapter = new HorizontalAdapter(module.getMusicInfoList());
            rvHorizontal.setAdapter(adapter);
        }
    }

    // 3. 一行一列模块
    public static class SingleColumnViewHolder extends RecyclerView.ViewHolder {
        public SingleColumnViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        public void bind(HomePageInfo module) {
            // 调用工具类绑定数据（本地标题写死为“每日推荐”）
            SingleColumnAdapter.bind(itemView, module);
        }
    }

    // 4. 一行两列模块
    public static class TwoColumnViewHolder extends RecyclerView.ViewHolder {
        public TwoColumnViewHolder(@NonNull View itemView) {
            super(itemView);
        }

        public void bind(HomePageInfo module) {
            TwoColumnAdapter.bind(itemView, module);
        }
    }

    public void stopBannerLoop() {
        // 遍历所有BannerViewHolder，停止轮播
    }
}