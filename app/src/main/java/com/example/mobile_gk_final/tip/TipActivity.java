package com.example.mobile_gk_final.tip;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mobile_gk_final.R;
import com.example.mobile_gk_final.util.FormatUtils;
import com.example.mobile_gk_final.util.AnimUtils;
import com.example.mobile_gk_final.util.FeatureNavigator;
import com.example.mobile_gk_final.util.ScreenHelper;
import com.google.android.material.textfield.TextInputLayout;

import java.util.function.DoublePredicate;

/** Controller TipCalculator: nhận thay đổi dữ liệu, gọi Model và cập nhật kết quả. */
public class TipActivity extends AppCompatActivity {

    private static final String NO_RESULT = "—";

    private final TipCalculator calculator = new TipCalculator();

    private TextInputLayout tilBill, tilDiscount, tilTip, tilPeople;
    private EditText edtBill, edtDiscount, edtTip, edtPeople;
    private TextView tvDiscountAmount, tvAfterDiscount, tvTipAmount, tvTotal, tvPerPerson, tvTipError;

    private boolean isUpdatingInputs = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tip);
        ScreenHelper.setupScreen(this, getString(R.string.app_name), false);
        FeatureNavigator.setupFeatureTabs(this, FeatureNavigator.Feature.TIP);

        bindViews();
        fillInputsFromModel();

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!isUpdatingInputs) {
                    updateResults();
                }
            }
        };
        edtBill.addTextChangedListener(watcher);
        edtDiscount.addTextChangedListener(watcher);
        edtTip.addTextChangedListener(watcher);
        edtPeople.addTextChangedListener(watcher);

        findViewById(R.id.btnReset).setOnClickListener(v -> resetAll());

        updateResults();
        AnimUtils.staggerChildren((ViewGroup) findViewById(R.id.content));
    }

    private void bindViews() {
        tilBill = findViewById(R.id.tilBill);
        tilDiscount = findViewById(R.id.tilDiscount);
        tilTip = findViewById(R.id.tilTip);
        tilPeople = findViewById(R.id.tilPeople);
        edtBill = findViewById(R.id.edtBill);
        edtDiscount = findViewById(R.id.edtDiscount);
        edtTip = findViewById(R.id.edtTip);
        edtPeople = findViewById(R.id.edtPeople);
        tvDiscountAmount = findViewById(R.id.tvDiscountAmount);
        tvAfterDiscount = findViewById(R.id.tvAfterDiscount);
        tvTipAmount = findViewById(R.id.tvTipAmount);
        tvTotal = findViewById(R.id.tvTotal);
        tvPerPerson = findViewById(R.id.tvPerPerson);
        tvTipError = findViewById(R.id.tvTipError);
    }

    private void fillInputsFromModel() {
        isUpdatingInputs = true;
        edtBill.setText(FormatUtils.formatInput(calculator.getBillAmount()));
        edtDiscount.setText(FormatUtils.formatInput(calculator.getDiscountPercent()));
        edtTip.setText(FormatUtils.formatInput(calculator.getTipPercent()));
        edtPeople.setText(String.valueOf(calculator.getNumberOfPeople()));
        isUpdatingInputs = false;
    }

    /** Đọc, kiểm tra dữ liệu và hiển thị kết quả hoặc lỗi. */
    private void updateResults() {
        Double bill = readNumber(edtBill, tilBill,
                "Nhập tiền hóa đơn", "Tiền hóa đơn phải là số ≥ 0",
                TipCalculator::isValidBill);
        Double discount = readNumber(edtDiscount, tilDiscount,
                "Nhập tỷ lệ giảm giá", "Giảm giá phải từ 0 đến 100",
                TipCalculator::isValidPercent);
        Double tip = readNumber(edtTip, tilTip,
                "Nhập tỷ lệ tip", "Tip phải từ 0 đến 100",
                TipCalculator::isValidPercent);
        Double people = readNumber(edtPeople, tilPeople,
                "Nhập số người", "Số người phải là số nguyên từ 1 đến 20",
                TipCalculator::isValidPeople);

        if (bill == null || discount == null || tip == null || people == null) {
            showNoResult();
            return;
        }

        calculator.setBillAmount(bill);
        calculator.setDiscountPercent(discount);
        calculator.setTipPercent(tip);
        calculator.setNumberOfPeople(people.intValue());

        tvTipError.setVisibility(View.GONE);
        AnimUtils.setTextAnimated(tvDiscountAmount, FormatUtils.formatMoney(calculator.calculateDiscount()));
        AnimUtils.setTextAnimated(tvAfterDiscount, FormatUtils.formatMoney(calculator.calculateAfterDiscount()));
        AnimUtils.setTextAnimated(tvTipAmount, FormatUtils.formatMoney(calculator.calculateTip()));
        AnimUtils.setTextAnimated(tvTotal, FormatUtils.formatMoney(calculator.calculateTotal()));
        AnimUtils.setTextAnimated(tvPerPerson, FormatUtils.formatMoney(calculator.calculatePerPerson()));
    }

    private Double readNumber(EditText input, TextInputLayout layout,
                              String emptyMessage, String rangeMessage,
                              DoublePredicate isValid) {
        String text = input.getText() == null ? "" : input.getText().toString();
        if (text.trim().isEmpty()) {
            layout.setError(emptyMessage);
            return null;
        }
        double value;
        try {
            value = FormatUtils.parseNumber(text);
        } catch (NumberFormatException e) {
            layout.setError("Giá trị không hợp lệ");
            return null;
        }
        if (!isValid.test(value)) {
            layout.setError(rangeMessage);
            return null;
        }
        layout.setError(null);
        return value;
    }

    private void showNoResult() {
        if (tvTipError.getVisibility() != View.VISIBLE) {
            tvTipError.setVisibility(View.VISIBLE);
            AnimUtils.fadeIn(tvTipError);
            AnimUtils.shake(tvTipError);
        }
        tvDiscountAmount.setText(NO_RESULT);
        tvAfterDiscount.setText(NO_RESULT);
        tvTipAmount.setText(NO_RESULT);
        tvTotal.setText(NO_RESULT);
        tvPerPerson.setText(NO_RESULT);
    }

    /** Đặt lại: B = 0, d = 0, t = 10, k = 1. */
    private void resetAll() {
        calculator.reset();
        fillInputsFromModel();
        updateResults();
        AnimUtils.staggerIn(tvDiscountAmount, tvAfterDiscount, tvTipAmount, tvTotal, tvPerPerson);
    }
}
