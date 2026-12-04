package com.shop.dto;

/**
 * JSON chỉ có một câu thông báo: { "message": "..." }.
 * Dùng cho mọi lỗi (theo quy ước của nhóm) và cho các thông báo ngắn như "Đã đăng xuất".
 */
public record MessageResponse(String message) {
}
