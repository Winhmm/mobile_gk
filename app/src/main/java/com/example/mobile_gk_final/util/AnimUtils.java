package com.example.mobile_gk_final.util;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

import com.example.mobile_gk_final.R;

import java.util.function.DoubleFunction;

/** Lớp hỗ trợ hiệu ứng chuyển động cho giao diện. */
public final class AnimUtils {

    private AnimUtils() {
    }

    public static void staggerChildren(ViewGroup group) {
        View[] children = new View[group.getChildCount()];
        for (int i = 0; i < children.length; i++) {
            children[i] = group.getChildAt(i);
        }
        staggerIn(children);
    }

    public static void staggerIn(View... views) {
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            float offset = 24 * v.getResources().getDisplayMetrics().density;
            v.setAlpha(0f);
            v.setTranslationY(offset);
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(60L * i)
                    .setDuration(380)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    public static void pulse(View v) {
        v.animate().cancel();
        v.setScaleX(1f);
        v.setScaleY(1f);
        v.animate().scaleX(1.12f).scaleY(1.12f).setStartDelay(0).setDuration(110)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(160).start())
                .start();
    }

    public static void shake(View v) {
        float d = 10 * v.getResources().getDisplayMetrics().density;
        ObjectAnimator.ofFloat(v, View.TRANSLATION_X, 0f, d, -d, d * 0.6f, -d * 0.6f, d * 0.3f, -d * 0.3f, 0f)
                .setDuration(420)
                .start();
    }

    public static void popIn(View v) {
        v.animate().cancel();
        v.setScaleX(0f);
        v.setScaleY(0f);
        v.animate().scaleX(1f).scaleY(1f).setStartDelay(0).setDuration(280)
                .setInterpolator(new OvershootInterpolator(2.2f))
                .start();
    }

    public static void fadeIn(View v) {
        v.setAlpha(0f);
        v.animate().alpha(1f).setStartDelay(0).setDuration(300).start();
    }

    public static void blink(View v) {
        ObjectAnimator a = ObjectAnimator.ofFloat(v, View.ALPHA, 1f, 0.35f);
        a.setDuration(260);
        a.setRepeatCount(5);
        a.setRepeatMode(ValueAnimator.REVERSE);
        a.start();
    }

    public static void countUp(TextView tv, double target, DoubleFunction<String> format) {
        Object old = tv.getTag(R.id.tag_count_animator);
        if (old instanceof ValueAnimator) {
            ((ValueAnimator) old).cancel();
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(700);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            tv.setText(format.apply(f >= 1f ? target : target * f));
        });
        tv.setTag(R.id.tag_count_animator, animator);
        animator.start();
    }

    public static void setTextAnimated(TextView tv, String text) {
        if (!text.contentEquals(tv.getText())) {
            tv.setText(text);
            pulse(tv);
        }
    }
}
