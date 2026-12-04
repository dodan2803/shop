package com.shop.dto;

import jakarta.validation.constraints.NotBlank;

/** Dữ liệu form đăng nhập gửi lên POST /api/auth/login. */
public record LoginRequest(

        @NotBlank(message = "Vui lòng nhập email")
        String email,

        @NotBlank(message = "Vui lòng nhập mật khẩu")
        String password
) {
    /** Bỏ khoảng trắng thừa ở email (người dùng hay lỡ dán thừa dấu cách). Mật khẩu giữ nguyên. */
    public LoginRequest {
        email = email == null ? null : email.trim();
    }
}
