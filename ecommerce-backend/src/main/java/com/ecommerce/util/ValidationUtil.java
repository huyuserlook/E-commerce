package com.ecommerce.util;

import com.ecommerce.exception.ValidationException;
import java.util.regex.Pattern;

public class ValidationUtil {

    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@(.+)$";

    private static final String PHONE_PATTERN =
            "^[0-9]{10,11}$";

    private static final String USERNAME_PATTERN =
            "^[a-zA-Z0-9._-]{3,20}$";

    public static void validateEmail(String email) {
        if (email == null || !Pattern.matches(EMAIL_PATTERN, email)) {
            throw new ValidationException("Email không hợp lệ");
        }
    }

    public static void validatePhone(String phone) {
        if (phone != null && !Pattern.matches(PHONE_PATTERN, phone)) {
            throw new ValidationException("Số điện thoại không hợp lệ (10-11 chữ số)");
        }
    }

    public static void validateUsername(String username) {
        if (username == null || !Pattern.matches(USERNAME_PATTERN, username)) {
            throw new ValidationException("Username không hợp lệ (3-20 ký tự)");
        }
    }

    public static void validatePassword(String password) {
        if (password == null || password.length() < 6) {
            throw new ValidationException("Mật khẩu phải có ít nhất 6 ký tự");
        }
    }

    public static void validateNotNull(Object obj, String fieldName) {
        if (obj == null) {
            throw new ValidationException(fieldName + " không được để trống");
        }
    }

    public static void validateNotEmpty(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            throw new ValidationException(fieldName + " không được để trống");
        }
    }
}