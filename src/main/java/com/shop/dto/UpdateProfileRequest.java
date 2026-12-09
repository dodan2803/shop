package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body của PUT /api/users/me: sửa họ tên và số điện thoại. Email không đổi ở đây. */
public record UpdateProfileRequest(

        @NotBlank(message = "Vui lòng nhập họ tên")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @Pattern(regexp = "(0\\d{9})?", message = "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0")
        String phone
) {
    public UpdateProfileRequest {
        fullName = trim(fullName);
        phone = trim(phone);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
