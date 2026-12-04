package com.shop.dto;

import com.shop.entity.Category;

/**
 * Một danh mục trả về cho giao diện: { "id": 1, "name": "Laptop", "slug": "laptop" }.
 *
 * Vì sao không trả thẳng Entity Category ra JSON?
 * Entity là hình dạng của BẢNG, DTO là hình dạng của API. Tách ra thì sau này
 * thêm cột vào bảng (ví dụ cột nội bộ chỉ admin được thấy) cũng không vô tình lộ ra ngoài,
 * và giao diện không bị hỏng khi bảng đổi.
 */
public record CategoryResponse(Long id, String name, String slug) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getSlug());
    }
}
