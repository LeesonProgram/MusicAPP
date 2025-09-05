package com.example.myapplication;

import okhttp3.OkHttpClient;

public class OkhttpSingleton {
    private static OkhttpSingleton instance;
    private final OkHttpClient client;

    private OkhttpSingleton() {
        client = new OkHttpClient();
    }

    public static OkhttpSingleton getInstance() {
        // 双重检查锁定，确保线程安全的单例模式
        if (instance == null) {
            synchronized (OkhttpSingleton.class) {
                if (instance == null) {
                    instance = new OkhttpSingleton();
                }
            }
        }
        return instance;
    }

    public OkHttpClient getClient() {
        return client;
    }
}
