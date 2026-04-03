package com.ecommerce.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class MediaUrlUtil {

    public static final String PLACEHOLDER_PRODUCT = "/img/placeholder-product.svg";

    private MediaUrlUtil() {
    }

    public static String productImageOrDefault(String imageUrl) {
        String n = normalizeImageUrl(imageUrl);
        if (n == null || n.isBlank()) {
            return PLACEHOLDER_PRODUCT;
        }
        return n;
    }

    /**
     * Chuan hoa URL anh trong DB: bo khoang trang, duong Windows, them {@code /} neu thieu.
     */
    public static String normalizeImageUrl(String url) {
        if (url == null) {
            return null;
        }
        String s = url.trim().replace('\\', '/');
        if (s.isEmpty()) {
            return null;
        }
        if (s.startsWith("http://") || s.startsWith("https://") || s.startsWith("//")) {
            return s;
        }
        if (s.startsWith("/")) {
            return s;
        }
        if (s.startsWith("uploads/")) {
            return "/" + s;
        }
        if (!s.contains("/")) {
            return "/uploads/" + s;
        }
        return "/" + s;
    }

    /**
     * Khi avatar_url trong DB null: tra ve avatar SVG theo username (khong can cap nhat DB).
     */
    public static String avatarOrDefault(String avatarUrl, String username) {
        String stored = normalizeImageUrl(avatarUrl);
        if (stored != null && !stored.isBlank()) {
            return stored;
        }
        String seed = (username != null && !username.isBlank()) ? username : "user";
        return "https://api.dicebear.com/7.x/thumbs/svg?seed="
                + URLEncoder.encode(seed, StandardCharsets.UTF_8);
    }
}
