package com.shop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dữ liệu form đăng ký gửi lên POST /api/auth/register.
 * Các chú thích @NotBlank, @Email... được kiểm tra khi Controller có @Valid;
 * sai thì GlobalExceptionHandler trả 400 kèm đúng câu "message" ghi ở đây.
 */
public record RegisterRequest(

        @NotBlank(message = "Vui lòng nhập họ tên")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @NotBlank(message = "Vui lòng nhập email")
        @Email(message = "Email không hợp lệ")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        // BCrypt chỉ dùng 72 byte đầu của mật khẩu, nên giới hạn 72
        @NotBlank(message = "Vui lòng nhập mật khẩu")
        @Size(min = 6, max = 72, message = "Mật khẩu từ 6 đến 72 ký tự")
        String password,

        // Không bắt buộc; nếu có thì phải là 10 số bắt đầu bằng 0
        @Pattern(regexp = "(0\\d{9})?", message = "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0")
        String phone
) {
    /** Chạy ngay khi JSON được đọc thành đối tượng, TRƯỚC khi @Valid kiểm tra: bỏ khoảng trắng thừa hai đầu. */
    public RegisterRequest {
        fullName = trim(fullName);
        email = trim(email);
        phone = trim(phone);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
