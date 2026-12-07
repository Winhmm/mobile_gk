package com.example.mobile_gk_final.mortgage;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mobile_gk_final.R;
import com.example.mobile_gk_final.util.FormatUtils;
import com.example.mobile_gk_final.util.AnimUtils;
import com.example.mobile_gk_final.util.FeatureNavigator;
import com.example.mobile_gk_final.util.ScreenHelper;

/** Controller màn hình kết quả Mortgage: khôi phục, tính, lưu dữ liệu và mở màn hình nhập. */
public class MortgageActivity extends AppCompatActivity {

    private MortgageStorage storage;
    private Mortgage mortgage;

    private TextView tvAmount, tvRate, tvYears, tvMonthly, tvTotalPayment, tvTotalInterest;

    private final ActivityResultLauncher<Intent> inputLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    applyInput(result.getData());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage);
        ScreenHelper.setupScreen(this, getString(R.string.app_name), false);
        FeatureNavigator.setupFeatureTabs(this, FeatureNavigator.Feature.MORTGAGE);

        tvAmount = findViewById(R.id.tvAmount);
        tvRate = findViewById(R.id.tvRate);
        tvYears = findViewById(R.id.tvYears);
        tvMonthly = findViewById(R.id.tvMonthly);
        tvTotalPayment = findViewById(R.id.tvTotalPayment);
        tvTotalInterest = findViewById(R.id.tvTotalInterest);

        storage = new MortgageStorage(this);
        mortgage = storage.load();
        showResult();
        AnimUtils.staggerChildren((ViewGroup) findViewById(R.id.content));

        findViewById(R.id.btnEdit).setOnClickListener(v -> openInputScreen());
    }

    private void openInputScreen() {
        Intent intent = new Intent(this, MortgageInputActivity.class);
        intent.putExtra(MortgageInputActivity.EXTRA_AMOUNT, mortgage.getAmount());
        intent.putExtra(MortgageInputActivity.EXTRA_RATE, mortgage.getRate());
        intent.putExtra(MortgageInputActivity.EXTRA_YEARS, mortgage.getYears());
        inputLauncher.launch(intent);
    }

    /** Cập nhật Model từ dữ liệu đã xác nhận, lưu lại và hiển thị. */
    private void applyInput(Intent data) {
        double amount = data.getDoubleExtra(MortgageInputActivity.EXTRA_AMOUNT, mortgage.getAmount());
        double rate = data.getDoubleExtra(MortgageInputActivity.EXTRA_RATE, mortgage.getRate());
        int years = data.getIntExtra(MortgageInputActivity.EXTRA_YEARS, mortgage.getYears());
        try {
            mortgage = new Mortgage(amount, rate, years);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, "Dữ liệu không hợp lệ, chưa lưu", Toast.LENGTH_SHORT).show();
            return;
        }
        storage.save(mortgage);
        showResult();
        Toast.makeText(this, "Đã lưu khoản vay", Toast.LENGTH_SHORT).show();
    }

    private void showResult() {
        tvRate.setText(FormatUtils.formatPercent(mortgage.getRate()) + "/năm");
        tvYears.setText(mortgage.getYears() + " năm");
        AnimUtils.countUp(tvAmount, mortgage.getAmount(), FormatUtils::formatMoney);
        AnimUtils.countUp(tvMonthly, mortgage.monthlyPayment(), FormatUtils::formatMoney);
        AnimUtils.countUp(tvTotalPayment, mortgage.totalPayment(), FormatUtils::formatMoney);
        AnimUtils.countUp(tvTotalInterest, mortgage.totalInterest(), FormatUtils::formatMoney);
        AnimUtils.pulse(tvMonthly);
    }
}
