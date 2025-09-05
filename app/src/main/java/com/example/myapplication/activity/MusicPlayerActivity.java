package com.example.myapplication.activity;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.example.myapplication.fragment.MusicListDialogFragment;
import com.example.myapplication.fragment.LyricsFragment;
import com.example.myapplication.fragment.MusicCoverFragment;
import com.example.myapplication.adapter.MusicPagerAdapter;
import com.example.myapplication.service.MusicPlayerService;
import com.example.myapplication.R;
import com.example.myapplication.SeekBarController;
import com.example.myapplication.data.MusicInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MusicPlayerActivity extends AppCompatActivity implements MusicCoverFragment.OnColorReceivedListener {
    private ImageView shutdownImageView;
    private ImageView likeButton;
    private ImageView orderPlayImageView;
    private ImageView playImageView;
    private ImageView lastSongImageView;
    private ImageView nextSongImageView;
    private ImageView playlistImageView; // 新增
    private SeekBar seekBar;
    private TextView tvCurrentTime;
    private TextView tvTotalTime;
    private TextView songMusicName;
    private TextView songAuthor;

    private boolean isLiked = false;
    private int playMode = 0; // 0: 顺序播放, 1: 单曲循环, 2: 随机播放
    private boolean isPlaying = false;

    private List<MusicInfo> musicList = new ArrayList<>();
    private int currentPosition;

    private MusicPlayerService musicPlayerService;
    private boolean isServiceBound;
    private SeekBarController seekBarController;

    private ViewPager viewPager;
    private MusicPagerAdapter adapter;
    private GestureDetector gestureDetector;

    public void setCurrentPosition(int position) {
        this.currentPosition = position;
    }

    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicPlayerService.LocalBinder binder = (MusicPlayerService.LocalBinder) service;
            musicPlayerService = binder.getService();
            isServiceBound = true;

            playMusic(currentPosition);
            isPlaying = true;
            playImageView.setImageResource(R.drawable.play); // 更新播放图标

            seekBarController = new SeekBarController(seekBar, tvCurrentTime, tvTotalTime, musicPlayerService);
            seekBarController.startUpdating();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isServiceBound = false;
            if (seekBarController != null) {
                seekBarController.stopUpdating();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_play);

        initViews();

        Intent intent = getIntent();
        if (intent != null) {
            try {
                musicList = intent.getParcelableArrayListExtra("music_list");
                currentPosition = intent.getIntExtra("current_position", 0);
                // 校验currentPosition有效性
                if (musicList != null && (currentPosition < 0 || currentPosition >= musicList.size())) {
                    currentPosition = 0; // 索引越界时重置为0
                }
            } catch (Exception e) {
                e.printStackTrace();
                musicList = new ArrayList<>(); // 类型转换失败时初始化空列表
            }
        } else {
            musicList = new ArrayList<>(); // 无Intent时初始化空列表
        }

        setupViewPager();
        setClickListeners();

        // 使用匿名内部类初始化GestureDetector
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 5;
            private static final int SWIPE_VELOCITY_THRESHOLD = 5;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                try {
                    float diffY = e2.getY() - e1.getY();

                    // 仅检测垂直下滑
                    if (diffY > SWIPE_THRESHOLD && velocityY > SWIPE_VELOCITY_THRESHOLD) {
                        finish(); // 关闭Activity
                        overridePendingTransition(0, R.anim.slide_out_down);
                        return true;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return false;
            }
        });

        // 更新UI组件
        if (musicList != null && !musicList.isEmpty() && currentPosition >= 0 && currentPosition < musicList.size()) {
            MusicInfo currentMusic = musicList.get(currentPosition);
            songMusicName.setText(currentMusic.getMusicName());
            songAuthor.setText(currentMusic.getAuthor());

            // 新增：读取本地收藏状态并更新按钮
            isLiked = getLikeState(currentMusic);
            likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);
        } else {
            // 处理musicList为空或索引越界的情况
            songMusicName.setText("未知歌曲");
            songAuthor.setText("未知作者");
            likeButton.setImageResource(R.drawable.like_1);
        }

        // 传递数据到Service（使用Parcelable，更适合Android跨组件传递）
        Intent serviceIntent = new Intent(this, MusicPlayerService.class);
        // 传递音乐列表（因MusicInfo实现了Parcelable，直接用putParcelableArrayListExtra）
        serviceIntent.putParcelableArrayListExtra("music_list", (ArrayList<MusicInfo>) musicList);
        // 传递当前播放位置
        serviceIntent.putExtra("current_position", currentPosition);
        startService(serviceIntent);
        bindService(serviceIntent, serviceConnection, 0);
    }

    // 重写Activity的触摸事件处理
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return gestureDetector.onTouchEvent(event);
    }

    private void setupViewPager() {
        viewPager = findViewById(R.id.play_view_pager);
        // 确保ViewPager不为空
        if (viewPager == null) {
            return;
        }

        adapter = new MusicPagerAdapter(getSupportFragmentManager());

        // 添加封面Fragment
        MusicCoverFragment musicCoverFragment = new MusicCoverFragment();
        if (musicList != null && !musicList.isEmpty() && currentPosition >= 0 && currentPosition < musicList.size()) {
            String coverUrl = musicList.get(currentPosition).getCoverUrl();
            Bundle args = new Bundle();
            args.putString("cover_url", coverUrl);
            musicCoverFragment.setArguments(args);
        }
        // 设置监听器
        musicCoverFragment.setOnColorReceivedListener(this);
        adapter.addFragment(musicCoverFragment);

        // 处理歌词Fragment：避免musicList为空或索引越界
        LyricsFragment lyricsFragment = new LyricsFragment();
        if (musicList != null && !musicList.isEmpty() && currentPosition >= 0 && currentPosition < musicList.size()) {
            // 若需要传递歌词数据，可通过Bundle实现
            String lyrics = musicList.get(currentPosition).getLyricUrl();
            String coverUrl = musicList.get(currentPosition).getCoverUrl();
            Bundle args = new Bundle();
            args.putString("lyrics_url", lyrics); // 传递歌词URL
            args.putString("cover_url", coverUrl);
            lyricsFragment.setArguments(args);
        }
        adapter.addFragment(lyricsFragment);

        viewPager.setAdapter(adapter);
    }

    private void initViews() {
        shutdownImageView = findViewById(R.id.iv_shutdown);
        likeButton = findViewById(R.id.like_button);
        orderPlayImageView = findViewById(R.id.ivOrderPlay);
        playImageView = findViewById(R.id.ivPlay);
        lastSongImageView = findViewById(R.id.ivLastSong);
        nextSongImageView = findViewById(R.id.ivNextSong);
        playlistImageView = findViewById(R.id.ivPlaylist);
        seekBar = findViewById(R.id.seekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        songMusicName = findViewById(R.id.song_musicName);
        songAuthor = findViewById(R.id.song_author);
    }

    private void setClickListeners() {
        shutdownImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        likeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isLiked = !isLiked;
                // 切换图标资源
                likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);

                // 新增：保存状态到本地（需确保当前歌曲存在）
                if (musicList != null && !musicList.isEmpty() && currentPosition >= 0 && currentPosition < musicList.size()) {
                    MusicInfo currentMusic = musicList.get(currentPosition);
                    saveLikeState(currentMusic, isLiked);
                }

                // 初始化动画
                ObjectAnimator scaleXAnim, scaleYAnim, rotateYAnim;
                AnimatorSet animatorSet = new AnimatorSet();

                if (isLiked) {
                    // 点击收藏：放大到1.2倍再回到1.0倍，同时沿Y轴旋转360度（1000ms）
                    scaleXAnim = ObjectAnimator.ofFloat(likeButton, "scaleX", 1.0f, 1.2f, 1.0f);
                    scaleYAnim = ObjectAnimator.ofFloat(likeButton, "scaleY", 1.0f, 1.2f, 1.0f);
                    rotateYAnim = ObjectAnimator.ofFloat(likeButton, "rotationY", 0f, 360f);
                    // 组合动画（同时执行）
                    animatorSet.playTogether(scaleXAnim, scaleYAnim, rotateYAnim);
                } else {
                    // 取消收藏：缩小到0.8倍再回到1.0倍（1000ms）
                    scaleXAnim = ObjectAnimator.ofFloat(likeButton, "scaleX", 1.0f, 0.8f, 1.0f);
                    scaleYAnim = ObjectAnimator.ofFloat(likeButton, "scaleY", 1.0f, 0.8f, 1.0f);
                    // 组合动画（同时执行）
                    animatorSet.playTogether(scaleXAnim, scaleYAnim);
                }

                // 设置动画持续时间1000ms
                animatorSet.setDuration(1000);
                // 启动动画
                animatorSet.start();
            }
        });

        orderPlayImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playMode = (playMode + 1) % 3;
                switch (playMode) {
                    case 0:
                        orderPlayImageView.setImageResource(R.drawable.order_play);
                        break;
                    case 1:
                        orderPlayImageView.setImageResource(R.drawable.single_play);
                        break;
                    case 2:
                        orderPlayImageView.setImageResource(R.drawable.random_play);
                        break;
                }
            }
        });

        playImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isPlaying) {
                    pauseMusic();
                    isPlaying = false;
                    playImageView.setImageResource(R.drawable.pause);
                    if (seekBarController != null) {
                        seekBarController.stopUpdating();
                    }
                } else {
                    resumeMusic();
                    isPlaying = true;
                    playImageView.setImageResource(R.drawable.play);
                    if (seekBarController != null) {
                        seekBarController.startUpdating();
                    }
                }
            }
        });

        lastSongImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (playMode) {
                    case 0: // 顺序播放
                        currentPosition = (currentPosition - 1 + musicList.size()) % musicList.size();
                        break;
                    case 1: // 单曲循环
                        break;
                    case 2: // 随机播放
                        currentPosition = getRandomPosition();
                        break;
                }
                playMusic(currentPosition);
                isPlaying = true;
                playImageView.setImageResource(R.drawable.play);
                updateMusicInfo();
                updateFragments();
                if (seekBarController != null) {
                    seekBarController.updateMusicInfo();
                    seekBarController.startUpdating();
                }
            }
        });

        nextSongImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (playMode) {
                    case 0: // 顺序播放
                        currentPosition = (currentPosition + 1) % musicList.size();
                        break;
                    case 1: // 单曲循环
                        break;
                    case 2: // 随机播放
                        currentPosition = getRandomPosition();
                        break;
                }
                playMusic(currentPosition);
                isPlaying = true;
                playImageView.setImageResource(R.drawable.play);
                updateMusicInfo();
                updateFragments();
                if (seekBarController != null) {
                    seekBarController.updateMusicInfo();
                    seekBarController.startUpdating();
                }
            }
        });

        playlistImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MusicListDialogFragment dialog = new MusicListDialogFragment();
                dialog.setMusicList(musicList); // 传递音乐列表数据
                dialog.show(getSupportFragmentManager(), "music_list_dialog");
            }
        });
    }

    public void playMusic(int position) {
        if (isServiceBound) {
            musicPlayerService.playMusic(position);
        }
    }

    private void pauseMusic() {
        if (isServiceBound) {
            musicPlayerService.pauseMusic();
        }
    }

    private void resumeMusic() {
        if (isServiceBound) {
            musicPlayerService.resumeMusic();
        }
    }

    public void updateMusicInfo() {
        if (musicList != null && !musicList.isEmpty() && currentPosition >= 0 && currentPosition < musicList.size()) {
            MusicInfo currentMusic = musicList.get(currentPosition);
            songMusicName.setText(currentMusic.getMusicName());
            songAuthor.setText(currentMusic.getAuthor());
            // 新增：更新当前歌曲的收藏状态
            isLiked = getLikeState(currentMusic);
            likeButton.setImageResource(isLiked ? R.drawable.like_2 : R.drawable.like_1);
        }
    }

    public void updateFragments() {
        if (musicList != null && !musicList.isEmpty() && currentPosition >= 0 && currentPosition < musicList.size()) {
            MusicInfo currentMusic = musicList.get(currentPosition);

            // 更新封面Fragment
            MusicCoverFragment musicCoverFragment = (MusicCoverFragment) adapter.getItem(0);
            Bundle args = new Bundle();
            args.putString("cover_url", currentMusic.getCoverUrl());
            musicCoverFragment.setArguments(args);
            musicCoverFragment.loadCoverImage(currentMusic.getCoverUrl());

            // 更新歌词Fragment
            LyricsFragment lyricsFragment = (LyricsFragment) adapter.getItem(1);
            args = new Bundle();
            args.putString("lyrics_url", currentMusic.getLyricUrl());
            args.putString("cover_url", currentMusic.getCoverUrl());
            lyricsFragment.setArguments(args);
            lyricsFragment.loadLyrics(currentMusic.getLyricUrl());
            lyricsFragment.loadCoverImage(currentMusic.getCoverUrl());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isServiceBound) {
            unbindService(serviceConnection);
            isServiceBound = false;
        }
        if (seekBarController != null) {
            seekBarController.stopUpdating();
        }
    }

    @Override
    public void onColorReceived(int color) {
        // 设置整个Activity的背景颜色
        findViewById(R.id.activity_music_play_root).setBackgroundColor(color);
    }

    private int getRandomPosition() {
        Random random = new Random();
        return random.nextInt(musicList.size());
    }

    private SharedPreferences getLikePrefs() {
        return getSharedPreferences("MusicLikes", MODE_PRIVATE);
    }

    // 保存歌曲的收藏状态
    private void saveLikeState(MusicInfo music, boolean isLiked) {
        // 用歌曲名+作者作为唯一键（避免不同歌曲冲突）
        String key = generateLikeKey(music);
        getLikePrefs().edit().putBoolean(key, isLiked).apply();
    }

    // 读取歌曲的收藏状态（默认未收藏）
    private boolean getLikeState(MusicInfo music) {
        String key = generateLikeKey(music);
        return getLikePrefs().getBoolean(key, false);
    }

    // 生成唯一键（歌曲名+作者，确保唯一性）
    private String generateLikeKey(MusicInfo music) {
        return "like_" + music.getMusicName() + "_" + music.getAuthor();
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public int getPlayMode() {
        return playMode;
    }

    public void setPlayMode(int mode) {
        this.playMode = mode;
        // 同步更新播放模式按钮图标（如果需要）
        orderPlayImageView.setImageResource(mode == 0 ? R.drawable.order_play : mode == 1 ? R.drawable.single_play : R.drawable.random_play);
    }
}