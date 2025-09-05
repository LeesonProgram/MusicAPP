package com.example.myapplication.service;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import com.example.myapplication.data.MusicInfo;

import java.util.List;

public class MusicPlayerService extends Service implements MediaPlayer.OnCompletionListener {
    private MediaPlayer mediaPlayer;
    private List<MusicInfo> musicList;
    private int currentPosition;
    private final IBinder binder = new LocalBinder();//client在此可以拿到MusicPlayerService的实例

    public int getCurrentPosition() {
        return mediaPlayer.getCurrentPosition();
    }

    public int getDuration() {
        return mediaPlayer.getDuration();
    }

    public void seekTo(int position) {
        mediaPlayer.seekTo(position);
    }

    public boolean isPlaying() {
        return mediaPlayer.isPlaying();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setOnCompletionListener(this);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        musicList = intent.getParcelableArrayListExtra("music_list");
        currentPosition = intent.getIntExtra("current_position", 0);

        if (musicList == null || musicList.isEmpty()) {
            stopSelf();
            return START_NOT_STICKY;
        }
        playMusicAsync(currentPosition);
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    private void playMusicAsync(int position) {
        try {
            currentPosition = position;
            mediaPlayer.reset();
            mediaPlayer.setDataSource(musicList.get(position).getMusicUrl());
            Log.d("MusicPlayerService", "playMusicAsync: " + musicList.get(position).getMusicUrl());
            mediaPlayer.prepareAsync();
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playMusic(int position) {
        if (musicList == null || musicList.isEmpty() || position < 0 || position >= musicList.size()) {
            return;
        }
        playMusicAsync(position);
    }

    public void pauseMusic() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    public void resumeMusic() {
        if (!mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        currentPosition = (currentPosition + 1) % musicList.size();
        playMusic(currentPosition);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    public class LocalBinder extends Binder {
        public MusicPlayerService getService() {
            return MusicPlayerService.this;
        }
    }
}