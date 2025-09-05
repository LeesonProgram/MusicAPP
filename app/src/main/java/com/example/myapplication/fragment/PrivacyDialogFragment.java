package com.example.myapplication.fragment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.myapplication.R;
import com.example.myapplication.activity.MainActivity;

public class PrivacyDialogFragment extends DialogFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.privacy_dialog, container, false);
        initHyperLinks(view.findViewById(R.id.tv_content));
        initButtons(view);
        return view;
    }

    // 初始化文本超链接
    private void initHyperLinks(TextView textView) {
        String content = "欢迎使用音乐社区，我们将严格遵守相关法律和隐私政策保护您的个人隐私，请您阅读并同意《用户协议》与《隐私政策》。";
        SpannableString spannable = new SpannableString(content);

        // "用户协议"超链接
        int userAgreeStart = content.indexOf("《用户协议》");
        int userAgreeEnd = userAgreeStart + "《用户协议》".length();
        spannable.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.mi.com"));
                startActivity(intent);
            }
        }, userAgreeStart, userAgreeEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // "隐私政策"超链接
        int privacyStart = content.indexOf("《隐私政策》");
        int privacyEnd = privacyStart + "《隐私政策》".length();
        spannable.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.xiaomiev.com/"));
                startActivity(intent);
            }
        }, privacyStart, privacyEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        textView.setText(spannable);
        textView.setMovementMethod(LinkMovementMethod.getInstance()); // 启用点击事件
    }

    // 初始化按钮点击事件
    private void initButtons(View view) {
        // 不同意按钮
        view.findViewById(R.id.btn_disagree).setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().finish(); // 退出App
            }
        });

        // 同意按钮
        view.findViewById(R.id.btn_agree).setOnClickListener(v -> {
            if (getActivity() != null) {
                // 保存首次启动状态
                SharedPreferences sp = getActivity().getSharedPreferences("app_prefs", 0);
                sp.edit().putBoolean("is_first_launch", false).apply();

                // 跳转到首页
                Intent intent = new Intent(getActivity(), MainActivity.class);
                getActivity().startActivity(intent);
                // 设置转场动画
                getActivity().overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                getActivity().finish();
                dismiss();
            }
        });
    }
}
