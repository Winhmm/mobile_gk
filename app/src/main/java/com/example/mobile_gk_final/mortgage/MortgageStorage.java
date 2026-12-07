package com.example.mobile_gk_final.mortgage;

import android.content.Context;
import android.content.SharedPreferences;

/** Lớp hỗ trợ lưu và khôi phục khoản vay bằng SharedPreferences. */
public class MortgageStorage {

    private static final String PREFS_NAME = "mortgage_prefs";
    private static final String KEY_AMOUNT = "amount";
    private static final String KEY_RATE = "rate";
    private static final String KEY_YEARS = "years";

    private final SharedPreferences prefs;

    public MortgageStorage(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Lưu bộ dữ liệu hợp lệ gần nhất. */
    public void save(Mortgage mortgage) {
        prefs.edit()
                .putString(KEY_AMOUNT, String.valueOf(mortgage.getAmount()))
                .putString(KEY_RATE, String.valueOf(mortgage.getRate()))
                .putInt(KEY_YEARS, mortgage.getYears())
                .apply();
    }

    /** Đọc dữ liệu đã lưu; chưa có thì dùng giá trị mặc định. */
    public Mortgage load() {
        if (!prefs.contains(KEY_AMOUNT)) {
            return new Mortgage();
        }
        try {
            double amount = Double.parseDouble(prefs.getString(KEY_AMOUNT, ""));
            double rate = Double.parseDouble(prefs.getString(KEY_RATE, ""));
            int years = prefs.getInt(KEY_YEARS, Mortgage.DEFAULT_YEARS);
            return new Mortgage(amount, rate, years);
        } catch (IllegalArgumentException e) {
            return new Mortgage();
        }
    }
}
