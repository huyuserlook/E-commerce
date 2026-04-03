package com.ecommerce.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtil {

    private static final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    public static String formatVND(BigDecimal amount) {
        if (amount == null) return "0₫";
        return String.format("%,d₫", amount.longValue());
    }

    public static String formatVND(Double amount) {
        if (amount == null) return "0₫";
        return String.format("%,.0f₫", amount);
    }

    public static String formatVND(Long amount) {
        if (amount == null) return "0₫";
        return String.format("%,d₫", amount);
    }

    public static BigDecimal parseVND(String vndStr) {
        if (vndStr == null || vndStr.isEmpty()) return BigDecimal.ZERO;
        String cleaned = vndStr.replaceAll("[^0-9]", "");
        return new BigDecimal(cleaned);
    }
}