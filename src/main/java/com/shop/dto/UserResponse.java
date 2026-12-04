package com.shop.dto;

import com.shop.entity.User;

/**
 * Thông tin người dùng trả về cho giao diện.
 * Cố ý KHÔNG có passwordHash: đó là lý do không trả thẳng Entity User ra JSON.
 */
public record UserResponse(Long id, String fullName, String email, String phone, String role) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name());
    }
}
