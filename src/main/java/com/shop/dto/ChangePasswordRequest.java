package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body của PUT /api/users/me/password. Mật khẩu không trim: khoảng trắng có thể là một phần của mật khẩu. */
public record ChangePasswordRequest(

        @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại")
        String oldPassword,

        // BCrypt chỉ dùng 72 byte đầu, nên giới hạn 72 như lúc đăng ký
        @NotBlank(message = "Vui lòng nhập mật khẩu mới")
        @Size(min = 6, max = 72, message = "Mật khẩu mới từ 6 đến 72 ký tự")
        String newPassword
) {
}
