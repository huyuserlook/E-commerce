package com.ecommerce.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DatabaseCompatibilityInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Bean
    ApplicationRunner ensureDatabaseCompatibility() {
        return args -> {
            applyCompatibilityPatch(
                    "ALTER TABLE product_statistics " +
                            "MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), " +
                            "MODIFY updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
            );

            applyCompatibilityPatch(
                    "ALTER TABLE invoices " +
                            "MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), " +
                            "MODIFY updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)"
            );
        };
    }

    private void applyCompatibilityPatch(String sql) {
        try {
            jdbcTemplate.execute(sql);
            log.info("Applied database compatibility patch: {}", sql);
        } catch (Exception ex) {
            log.debug("Skipped database compatibility patch: {}", ex.getMessage());
        }
    }
}
