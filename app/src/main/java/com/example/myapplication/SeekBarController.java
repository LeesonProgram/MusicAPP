package com.example.myapplication;

import android.widget.SeekBar;
import android.widget.TextView;

import com.example.myapplication.service.MusicPlayerService;

import java.util.Timer;
import java.util.TimerTask;

public class SeekBarController {
    private SeekBar seekBar;
    private TextView tvCurrentTime;
    private TextView tvTotalTime;
    private MusicPlayerService musicPlayerService;
    private Timer timer;

    public SeekBarController(SeekBar seekBar, TextView tvCurrentTime, TextView tvTotalTime, MusicPlayerService musicPlayerService) {
        this.seekBar = seekBar;
        this.tvCurrentTime = tvCurrentTime;
        this.tvTotalTime = tvTotalTime;
        this.musicPlayerService = musicPlayerService;

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    musicPlayerService.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // 开始拖动进度条时停止更新
                stopUpdating();
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // 停止拖动进度条时开始更新
                startUpdating();
            }
        });
    }

    public void startUpdating() {
        stopUpdating();
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (musicPlayerService != null && musicPlayerService.isPlaying()) {
                    final int currentPosition = musicPlayerService.getCurrentPosition();
                    final int totalDuration = musicPlayerService.getDuration();
                    seekBar.setMax(totalDuration);
                    seekBar.setProgress(currentPosition);

                    tvCurrentTime.post(new Runnable() {
                        @Override
                        public void run() {
                            tvCurrentTime.setText(formatTime(currentPosition));
                        }
                    });

                    tvTotalTime.post(new Runnable() {
                        @Override
                        public void run() {
                            tvTotalTime.setText(formatTime(totalDuration));
                        }
                    });
                }
            }
        }, 0, 1000);
    }

    public void stopUpdating() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    public void updateMusicInfo() {
        if (musicPlayerService != null) {
            int totalDuration = musicPlayerService.getDuration();
            seekBar.setMax(totalDuration);
            tvTotalTime.setText(formatTime(totalDuration));
        }
    }

    private String formatTime(int timeInMillis) {
        int seconds = timeInMillis / 1000;
        int minutes = seconds / 60;
        seconds %= 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}