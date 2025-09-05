package com.example.myapplication.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.myapplication.OkhttpSingleton;
import com.example.myapplication.fragment.MusicListDialogFragment;
import com.example.myapplication.R;
import com.example.myapplication.adapter.HomeAdapter;
import com.example.myapplication.data.HomePageInfo;
import com.example.myapplication.data.MusicInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class HomeFragment extends Fragment {
    private HomeAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView homeRecyclerView;
    private int currentPage = 1;
    private final int pageSize = 5;
    private boolean isLoading = false;
    private final List<HomePageInfo> homePageInfoList = new ArrayList<>(); // 存储所有模块数据
//    private OkHttpClient client = new OkHttpClient();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        // 初始化视图
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        homeRecyclerView = view.findViewById(R.id.homeRecyclerView);
        homeRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        // 初始化主适配器
        adapter = new HomeAdapter(homePageInfoList);
        homeRecyclerView.setAdapter(adapter);

        // 下拉刷新
        swipeRefresh.setOnRefreshListener(this::refreshData);
        // 上拉加载更多
        homeRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager == null) return;
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                // 上拉到底部且不在加载中时触发加载更多
                if (!isLoading && dy > 0 && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount) {
                    loadMoreData();
                }
            }
        });

        // 初始加载数据
        loadData();

        // 添加PlaybackBarFragment到容器
        PlaybackBarFragment playbackBarFragment = new PlaybackBarFragment();
        FragmentManager fragmentManager = getChildFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.playbackBarContainer, playbackBarFragment);
        fragmentTransaction.commit();

        return view;
    }

    // 下拉刷新（重置页码，清空旧数据）
    private void refreshData() {
        currentPage = 1;
        homePageInfoList.clear();
        loadData();
    }

    // 上拉加载更多（递增页码）
    private void loadMoreData() {
        currentPage++;
        loadData();
    }

    private void loadData() {
        if (isLoading) return;
        isLoading = true;
        swipeRefresh.setRefreshing(true); // 显示刷新动画
        String url = "https://hotfix-service-prod.g.mi.com/music/homePage?current=" + currentPage + "&size=" + pageSize;
        Request request = new Request.Builder().url(url).build();
        OkHttpClient client = OkhttpSingleton.getInstance().getClient();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                getActivity().runOnUiThread(() -> {
                    swipeRefresh.setRefreshing(false);
                    isLoading = false;
                    Toast.makeText(getActivity(), "网络请求失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    try {
                        // 解析JSON数据
                        List<HomePageInfo> newModules = parseJsonToModules(jsonData);

                        // 主线程更新数据
                        getActivity().runOnUiThread(() -> {
                            homePageInfoList.addAll(newModules); // 追加新模块
                            Log.d("MusicInfo", "onResponse: " + homePageInfoList.get(0).getMusicInfoList().get(0).getCoverUrl());
                            adapter.notifyDataSetChanged(); // 通知适配器更新
                            swipeRefresh.setRefreshing(false);
                            isLoading = false;


                        });
                    } catch (JSONException e) {
                        getActivity().runOnUiThread(() -> {
                            Toast.makeText(getActivity(), "数据解析失败", Toast.LENGTH_SHORT).show();
                            swipeRefresh.setRefreshing(false);
                            isLoading = false;
                        });
                    }
                } else {
                    getActivity().runOnUiThread(() -> {
                        swipeRefresh.setRefreshing(false);
                        isLoading = false;
                        Toast.makeText(getActivity(), "请求失败: " + response.code(), Toast.LENGTH_SHORT).show();
                    });
                }
            }
        });
    }

    // 将JSON解析为HomePageInfo列表（按style分类模块）
    private List<HomePageInfo> parseJsonToModules(String jsonData) throws JSONException {
        List<HomePageInfo> modules = new ArrayList<>();
        JSONObject root = new JSONObject(jsonData);
        JSONObject data = root.getJSONObject("data");
        JSONArray records = data.getJSONArray("records");

        for (int i = 0; i < records.length(); i++) {
            JSONObject record = records.getJSONObject(i);
            int style = record.getInt("style");
            int moduleConfigId = record.getInt("moduleConfigId");
            String moduleName = record.getString("moduleName"); // 接口返回的模块名（可忽略，用本地写死的）

            // 解析音乐列表
            List<MusicInfo> musicList = new ArrayList<>();
            JSONArray musicArray = record.getJSONArray("musicInfoList");
            for (int j = 0; j < musicArray.length(); j++) {
                JSONObject musicObj = musicArray.getJSONObject(j);
                MusicInfo music = new MusicInfo(musicObj.getLong("id"), musicObj.getString("musicName"), musicObj.getString("author"), musicObj.getString("coverUrl"), musicObj.getString("musicUrl"), musicObj.getString("lyricUrl"));
                // 输出 coverUrl 进行检查
                Log.d("MusicInfo", "coverUrl: " + music.getCoverUrl());
                musicList.add(music);
            }

            // 创建模块对象并添加到列表
            modules.add(new HomePageInfo(moduleConfigId, moduleName, style, musicList));
        }
        return modules;
    }

    // 页面销毁时停止Banner轮播
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (adapter != null) {
            adapter.stopBannerLoop(); // 自定义方法，停止所有Banner的自动轮播
        }
    }
}