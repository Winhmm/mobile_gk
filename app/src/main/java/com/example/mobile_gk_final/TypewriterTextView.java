package com.example.mobile_gk_final;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.widget.AppCompatTextView;

/** View hiển thị chữ với hiệu ứng đánh máy. */
public class TypewriterTextView extends AppCompatTextView {

    private static final String CURSOR = "|";
    private static final long START_DELAY_MS = 450;
    private static final long CHAR_DELAY_MS = 170;
    private static final long BLINK_DELAY_MS = 380;
    private static final int BLINK_TIMES = 4;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Matrix shaderMatrix = new Matrix();
    private CharSequence fullText = "";
    private int typedCount;
    private int blinkCount;
    private ObjectAnimator floatAnimator;
    private ValueAnimator shimmerAnimator;

    private final Runnable typeNextChar = new Runnable() {
        @Override
        public void run() {
            if (typedCount < fullText.length()) {
                typedCount++;
                show(true);
                popOnce();
                handler.postDelayed(this, CHAR_DELAY_MS);
            } else {
                blinkCount = 0;
                handler.postDelayed(blinkCursor, BLINK_DELAY_MS);
            }
        }
    };

    private final Runnable blinkCursor = new Runnable() {
        @Override
        public void run() {
            blinkCount++;
            if (blinkCount < BLINK_TIMES) {
                show(blinkCount % 2 == 0);
                handler.postDelayed(this, BLINK_DELAY_MS);
            } else {
                setText(fullText);
                startShimmer();
                startFloating();
            }
        }
    };

    public TypewriterTextView(Context context) {
        super(context);
    }

    public TypewriterTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public TypewriterTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void animateText(CharSequence text) {
        stopEffects();
        fullText = text == null ? "" : text;
        typedCount = 0;
        show(true);

        setAlpha(0f);
        setScaleX(0.8f);
        setScaleY(0.8f);
        animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(150)
                .setDuration(650)
                .setInterpolator(new OvershootInterpolator(1.4f))
                .start();

        handler.postDelayed(typeNextChar, START_DELAY_MS);
    }

    public void stopEffects() {
        handler.removeCallbacksAndMessages(null);
        animate().cancel();
        if (floatAnimator != null) {
            floatAnimator.cancel();
            floatAnimator = null;
        }
        if (shimmerAnimator != null) {
            shimmerAnimator.cancel();
            shimmerAnimator = null;
        }
        getPaint().setShader(null);
        setTranslationY(0f);
        setAlpha(1f);
        setScaleX(1f);
        setScaleY(1f);
        invalidate();
    }

    private void show(boolean cursorVisible) {
        SpannableString display = new SpannableString(fullText.subSequence(0, typedCount) + CURSOR);
        if (!cursorVisible) {
            display.setSpan(new ForegroundColorSpan(Color.TRANSPARENT),
                    typedCount, typedCount + CURSOR.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        setText(display);
    }

    private void popOnce() {
        animate().scaleX(1.06f).scaleY(1.06f).setStartDelay(0).setDuration(70)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> animate().scaleX(1f).scaleY(1f).setDuration(110).start())
                .start();
    }

    private void startFloating() {
        float distance = 8 * getResources().getDisplayMetrics().density;
        floatAnimator = ObjectAnimator.ofFloat(this, View.TRANSLATION_Y, 0f, -distance);
        floatAnimator.setDuration(1800);
        floatAnimator.setRepeatCount(ValueAnimator.INFINITE);
        floatAnimator.setRepeatMode(ValueAnimator.REVERSE);
        floatAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnimator.start();
    }

    private void startShimmer() {
        float width = getPaint().measureText(fullText.toString());
        if (width <= 0) {
            return;
        }
        int base = getCurrentTextColor();
        LinearGradient gradient = new LinearGradient(0, 0, width, 0,
                new int[]{base, 0xFFB0BEC5, base},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP);
        getPaint().setShader(gradient);

        shimmerAnimator = ValueAnimator.ofFloat(-1.5f * width, 1.5f * width);
        shimmerAnimator.setDuration(2400);
        shimmerAnimator.setRepeatCount(ValueAnimator.INFINITE);
        shimmerAnimator.setInterpolator(new LinearInterpolator());
        shimmerAnimator.addUpdateListener(animation -> {
            shaderMatrix.setTranslate((float) animation.getAnimatedValue(), 0);
            gradient.setLocalMatrix(shaderMatrix);
            invalidate();
        });
        shimmerAnimator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopEffects();
        super.onDetachedFromWindow();
    }
}
