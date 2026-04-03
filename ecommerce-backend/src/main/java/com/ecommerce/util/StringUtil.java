package com.ecommerce.util;

import java.util.UUID;

public class StringUtil {

    public static String generateOrderCode() {
        return "ORD-" + System.currentTimeMillis() + "-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public static String generateInvoiceCode() {
        return "INV-" + System.currentTimeMillis();
    }

    public static String generateUniqueId() {
        return UUID.randomUUID().toString();
    }

    public static String truncate(String str, int length) {
        if (str == null) return "";
        if (str.length() <= length) return str;
        return str.substring(0, length) + "...";
    }

    public static boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}