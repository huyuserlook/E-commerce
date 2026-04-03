package com.ecommerce.config;

import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Neu trong MySQL mat khau luu dang plain text (vd: 123456), Spring Security BCrypt se khong dang nhap duoc.
 * Lan chay dau tien se ma hoa lai bang BCrypt, giu nguyen chuoi mat khau nguoi dung nhap (vd: van la 123456).
 */
@Component
@Order(100)
@RequiredArgsConstructor
@Slf4j
public class PlainTextPasswordUpgradeRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int upgraded = 0;
        for (User user : userRepository.findAll()) {
            String pwd = user.getPassword();
            if (pwd == null || pwd.isBlank()) {
                continue;
            }
            if (looksLikeBcrypt(pwd)) {
                continue;
            }
            user.setPassword(passwordEncoder.encode(pwd));
            userRepository.save(user);
            upgraded++;
            log.warn("Da chuyen mat khau user '{}' tu plain text sang BCrypt (dang nhap bang mat khau cu).",
                    user.getUsername());
        }
        if (upgraded > 0) {
            log.info("Tong {} tai khoan: mat khau da duoc ma hoa BCrypt.", upgraded);
        }
    }

    private static boolean looksLikeBcrypt(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
