package com.example.mobile_gk_final.mortgage;

import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobile_gk_final.R;
import com.example.mobile_gk_final.util.FormatUtils;
import com.example.mobile_gk_final.util.AnimUtils;
import com.example.mobile_gk_final.util.FeatureNavigator;
import com.example.mobile_gk_final.util.ScreenHelper;
import com.google.android.material.textfield.TextInputLayout;

/** Controller màn hình nhập khoản vay: kiểm tra dữ liệu bằng Model và trả kết quả. */
public class MortgageInputActivity extends AppCompatActivity {

    public static final String EXTRA_AMOUNT = "extra_amount";
    public static final String EXTRA_RATE = "extra_rate";
    public static final String EXTRA_YEARS = "extra_years";

    private TextInputLayout tilAmount, tilRate, tilYears;
    private EditText edtAmount, edtRate, edtYears;
    private RadioGroup rgTerm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage_input);
        ScreenHelper.setupScreen(this, getString(R.string.app_name), true);
        FeatureNavigator.setupFeatureTabs(this, FeatureNavigator.Feature.MORTGAGE);

        tilAmount = findViewById(R.id.tilAmount);
        tilRate = findViewById(R.id.tilRate);
        tilYears = findViewById(R.id.tilYears);
        edtAmount = findViewById(R.id.edtAmount);
        edtRate = findViewById(R.id.edtRate);
        edtYears = findViewById(R.id.edtYears);
        rgTerm = findViewById(R.id.rgTerm);

        if (savedInstanceState == null) {
            fillInputs(getIntent());
        }
        updateYearsInputState();
        rgTerm.setOnCheckedChangeListener((group, checkedId) -> updateYearsInputState());

        findViewById(R.id.btnSave).setOnClickListener(v -> onSaveClick());
        AnimUtils.staggerChildren((ViewGroup) findViewById(R.id.content));
    }

    private void fillInputs(Intent intent) {
        double amount = intent.getDoubleExtra(EXTRA_AMOUNT, Mortgage.DEFAULT_AMOUNT);
        double rate = intent.getDoubleExtra(EXTRA_RATE, Mortgage.DEFAULT_RATE);
        int years = intent.getIntExtra(EXTRA_YEARS, Mortgage.DEFAULT_YEARS);

        edtAmount.setText(FormatUtils.formatInput(amount));
        edtRate.setText(FormatUtils.formatInput(rate));

        if (years == 10) {
            rgTerm.check(R.id.rb10);
        } else if (years == 15) {
            rgTerm.check(R.id.rb15);
        } else if (years == 30) {
            rgTerm.check(R.id.rb30);
        } else {
            rgTerm.check(R.id.rbOther);
            edtYears.setText(String.valueOf(years));
        }
    }

    private void updateYearsInputState() {
        boolean other = rgTerm.getCheckedRadioButtonId() == R.id.rbOther;
        if (other && !tilYears.isEnabled()) {
            AnimUtils.pulse(tilYears);
        }
        tilYears.setEnabled(other);
        if (!other) {
            tilYears.setError(null);
        }
    }

    /** Nút Lưu/Tính: hợp lệ thì trả dữ liệu về, sai thì báo lỗi và ở lại. */
    private void onSaveClick() {
        Double amount = readNumber(edtAmount, tilAmount, "Nhập số tiền vay");
        if (amount != null && !Mortgage.isValidAmount(amount)) {
            tilAmount.setError("Tiền vay phải lớn hơn 0");
            amount = null;
        }

        Double rate = readNumber(edtRate, tilRate, "Nhập lãi suất năm");
        if (rate != null && !Mortgage.isValidRate(rate)) {
            tilRate.setError("Lãi suất phải từ 0 đến 100 (%/năm)");
            rate = null;
        }

        Integer years = readYears();

        if (amount == null || rate == null || years == null) {
            shakeIfError(tilAmount);
            shakeIfError(tilRate);
            shakeIfError(tilYears);
            Toast.makeText(this, "Dữ liệu chưa hợp lệ, vui lòng kiểm tra lại", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent result = new Intent();
        result.putExtra(EXTRA_AMOUNT, amount.doubleValue());
        result.putExtra(EXTRA_RATE, rate.doubleValue());
        result.putExtra(EXTRA_YEARS, years.intValue());
        setResult(RESULT_OK, result);
        finish();
    }

    private void shakeIfError(TextInputLayout layout) {
        if (layout.getError() != null) {
            AnimUtils.shake(layout);
        }
    }

    private Integer readYears() {
        int checkedId = rgTerm.getCheckedRadioButtonId();
        if (checkedId == R.id.rb10) {
            return 10;
        } else if (checkedId == R.id.rb15) {
            return 15;
        } else if (checkedId == R.id.rb30) {
            return 30;
        } else if (checkedId == R.id.rbOther) {
            Double value = readNumber(edtYears, tilYears, "Nhập số năm");
            if (value == null) {
                return null;
            }
            if (!Mortgage.isValidYears(value)) {
                tilYears.setError("Số năm phải là số nguyên từ 1 đến 50");
                return null;
            }
            return value.intValue();
        }
        Toast.makeText(this, "Chọn kỳ hạn vay", Toast.LENGTH_SHORT).show();
        return null;
    }

    private Double readNumber(EditText input, TextInputLayout layout, String emptyMessage) {
        String text = input.getText() == null ? "" : input.getText().toString();
        if (text.trim().isEmpty()) {
            layout.setError(emptyMessage);
            return null;
        }
        try {
            double value = FormatUtils.parseNumber(text);
            layout.setError(null);
            return value;
        } catch (NumberFormatException e) {
            layout.setError("Giá trị không hợp lệ");
            return null;
        }
    }
}
