package com.example.myapplication;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class MusicCoverView extends View {
    private Bitmap mBitmap;//Bitmap 加载图像，在 ImageView 等 UI 组件上显示。
    private Paint mPaint;
    private Matrix mMatrix;
    private float mRotation = 0;
    private long mLastUpdateTime = 0;
    private static final float ROTATION_SPEED = 60f;

    public MusicCoverView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setFilterBitmap(true);
        mPaint.setDither(true);

        mMatrix = new Matrix();

        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    // 添加公共方法，用于设置要显示的 Bitmap 对象
    public void setCoverBitmap(Bitmap bitmap) {
        this.mBitmap = bitmap;
        invalidate(); // 通知视图重绘
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (mBitmap == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        if (mLastUpdateTime != 0) {
            float deltaTime = (currentTime - mLastUpdateTime) / 1000f;
            mRotation += ROTATION_SPEED * deltaTime;
            mRotation %= 360;
        }
        mLastUpdateTime = currentTime;

        int width = getWidth();
        int height = getHeight();
        float radius = Math.min(width, height) / 2f;

        // 创建圆形裁剪路径
        Path path = new Path();
        path.addCircle(width / 2f, height / 2f, radius, Path.Direction.CW);

        // 设置路径的抗锯齿标志
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            canvas.setDrawFilter(new android.graphics.PaintFlagsDrawFilter(0, Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG));
        }

        // 应用圆形裁剪
        canvas.clipPath(path);

        // 设置变换矩阵
        mMatrix.reset();
        mMatrix.postTranslate(-mBitmap.getWidth() / 2f, -mBitmap.getHeight() / 2f); // 移至原点
        mMatrix.postRotate(mRotation); // 旋转
        mMatrix.postTranslate(width / 2f, height / 2f); // 移回中心

        // 绘制旋转后的图片
        canvas.drawBitmap(mBitmap, mMatrix, mPaint);

        // 请求重绘
        invalidate();
    }
}