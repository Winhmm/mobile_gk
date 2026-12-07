package com.example.mobile_gk_final.util;

import java.math.BigDecimal;
import java.util.Locale;

/** Lớp hỗ trợ định dạng số khi hiển thị. */
public final class FormatUtils {

    private FormatUtils() {
    }

    public static String formatMoney(double value) {
        if (value == 0) {
            value = 0;
        }
        return String.format(Locale.US, "%,.2f", value);
    }

    public static String formatPercent(double value) {
        return String.format(Locale.US, "%.2f %%", value);
    }

    public static String formatInput(double value) {
        if (value == 0) {
            return "0";
        }
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }

    public static double parseNumber(String text) {
        String s = text == null ? "" : text.trim().replace(',', '.');
        if (s.isEmpty()) {
            throw new NumberFormatException("empty");
        }
        return Double.parseDouble(s);
    }
}
