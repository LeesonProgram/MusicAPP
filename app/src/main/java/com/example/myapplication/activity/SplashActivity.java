package com.example.myapplication.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.example.myapplication.R;
import com.example.myapplication.fragment.PrivacyDialogFragment;

public class SplashActivity extends AppCompatActivity {

    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        checkFirstLaunch();
    }

    // 检查是否首次启动
    private void checkFirstLaunch() {
        boolean isFirstLaunch = sp.getBoolean("is_first_launch", true);
        if (isFirstLaunch) {
            // 首次启动，显示隐私弹窗
            FragmentManager fragmentManager = getSupportFragmentManager();
            PrivacyDialogFragment dialog = new PrivacyDialogFragment();
            dialog.show(fragmentManager, "PrivacyDialog");
        } else {
            // 非首次启动，直接跳首页
            jumpToMain();
        }
    }

    // 跳转到首页
    private void jumpToMain() {
        // 调试用：添加延迟，观察是否经过闪屏页
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        }, 1000); // 延迟1秒，便于观察
    }
}
