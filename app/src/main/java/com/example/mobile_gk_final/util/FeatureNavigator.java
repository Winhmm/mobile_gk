package com.example.mobile_gk_final.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import com.example.mobile_gk_final.MainActivity;
import com.example.mobile_gk_final.R;
import com.example.mobile_gk_final.caro.CaroActivity;
import com.example.mobile_gk_final.mortgage.MortgageActivity;
import com.example.mobile_gk_final.tip.TipActivity;

/** Lớp hỗ trợ điều hướng giữa các phân hệ qua thanh 3 chức năng. */
public final class FeatureNavigator {

    public enum Feature { TIP, CARO, MORTGAGE }

    private FeatureNavigator() {
    }

    public static Intent intentFor(Context context, Feature feature) {
        switch (feature) {
            case TIP:
                return new Intent(context, TipActivity.class);
            case CARO:
                return new Intent(context, CaroActivity.class);
            default:
                return new Intent(context, MortgageActivity.class);
        }
    }

    public static void setupFeatureTabs(Activity activity, Feature current) {
        clipTabsToRoundedCorners(activity);
        bindTab(activity, R.id.btnTip, Feature.TIP, current);
        bindTab(activity, R.id.btnCaro, Feature.CARO, current);
        bindTab(activity, R.id.btnMortgage, Feature.MORTGAGE, current);
    }

    public static void clipTabsToRoundedCorners(Activity activity) {
        View bar = activity.findViewById(R.id.featureTabs);
        if (bar != null) {
            bar.setClipToOutline(true);
        }
    }

    private static void bindTab(Activity activity, int tabId, Feature feature, Feature current) {
        View tab = activity.findViewById(tabId);
        boolean isCurrent = feature == current;
        markSelected(tab, isCurrent);
        tab.setOnClickListener(v -> {
            if (!isCurrent) {
                switchTo(activity, feature);
            }
        });
    }

    public static void markSelected(View tab, boolean selected) {
        tab.setSelected(selected);
        if (tab instanceof TextView) {
            ((TextView) tab).setTypeface(null,
                    selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
    }

    public static void switchTo(Activity from, Feature target) {
        Intent main = new Intent(from, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        from.startActivities(new Intent[]{main, intentFor(from, target)});
    }

}
