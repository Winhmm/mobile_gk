package com.example.mobile_gk_final;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobile_gk_final.caro.CaroActivity;
import com.example.mobile_gk_final.mortgage.MortgageActivity;
import com.example.mobile_gk_final.tip.TipActivity;
import com.example.mobile_gk_final.util.FeatureNavigator;
import com.example.mobile_gk_final.util.ScreenHelper;

/** Controller trang Home: Options Menu và thanh 3 chức năng mở phân hệ bằng Intent. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ScreenHelper.setupScreen(this, getString(R.string.app_name), false);

        findViewById(R.id.btnTip).setOnClickListener(v -> openTip());
        findViewById(R.id.btnCaro).setOnClickListener(v -> openCaro());
        findViewById(R.id.btnMortgage).setOnClickListener(v -> openMortgage());
        FeatureNavigator.clipTabsToRoundedCorners(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        playEntranceAnimation();
        TypewriterTextView tvHello = findViewById(R.id.tvHello);
        tvHello.animateText("Hello");
    }

    @Override
    protected void onPause() {
        super.onPause();
        TypewriterTextView tvHello = findViewById(R.id.tvHello);
        tvHello.stopEffects();
    }

    private void playEntranceAnimation() {
        slideIn(findViewById(R.id.toolbar), 0);
        slideIn(findViewById(R.id.featureTabs), 120);
        slideIn(findViewById(R.id.btnTip), 220);
        slideIn(findViewById(R.id.btnCaro), 290);
        slideIn(findViewById(R.id.btnMortgage), 360);
    }

    private void slideIn(View view, long delay) {
        float offset = 16 * getResources().getDisplayMetrics().density;
        view.setAlpha(0f);
        view.setTranslationY(-offset);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delay)
                .setDuration(450)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /** Nạp Options Menu từ res/menu/menu_main.xml lên Toolbar. */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /** Xử lý chọn Options Menu: mở đúng Activity của phân hệ bằng Intent. */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_tip) {
            openTip();
            return true;
        } else if (id == R.id.menu_caro) {
            openCaro();
            return true;
        } else if (id == R.id.menu_mortgage) {
            openMortgage();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openTip() {
        startActivity(new Intent(this, TipActivity.class));
    }

    private void openCaro() {
        startActivity(new Intent(this, CaroActivity.class));
    }

    private void openMortgage() {
        startActivity(new Intent(this, MortgageActivity.class));
    }
}
