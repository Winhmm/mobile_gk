package com.example.mobile_gk_final.util;

import android.content.Intent;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mobile_gk_final.MainActivity;
import com.example.mobile_gk_final.R;
import com.google.android.material.appbar.MaterialToolbar;

/** Lớp hỗ trợ giao diện: Toolbar, quay về Home, chừa khoảng thanh hệ thống. */
public final class ScreenHelper {

    private ScreenHelper() {
    }

    public static void setupScreen(AppCompatActivity activity, String title, boolean showBack) {
        WindowCompat.enableEdgeToEdge(activity.getWindow());

        MaterialToolbar toolbar = activity.findViewById(R.id.toolbar);
        activity.setSupportActionBar(toolbar);
        ActionBar actionBar = activity.getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle(title);
            actionBar.setDisplayHomeAsUpEnabled(showBack);
        }
        if (showBack) {
            toolbar.setNavigationOnClickListener(
                    v -> activity.getOnBackPressedDispatcher().onBackPressed());
        }

        if (!(activity instanceof MainActivity)) {
            toolbar.setOnClickListener(v -> goHome(activity));
        }

        View root = activity.findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    public static void goHome(AppCompatActivity activity) {
        Intent home = new Intent(activity, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(home);
        activity.finish();
    }
}
