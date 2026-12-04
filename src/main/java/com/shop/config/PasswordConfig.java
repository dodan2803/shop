package com.shop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Tạo một bộ mã hoá BCrypt dùng chung cho cả project.
 * Lớp nào cần (AuthService, đổi mật khẩu của Người 3...) chỉ việc nhận PasswordEncoder qua constructor.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
