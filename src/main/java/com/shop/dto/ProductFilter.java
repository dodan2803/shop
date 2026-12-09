package com.shop.dto;

import java.util.List;

/**
 * Điều kiện lọc của trang danh sách, lấy từ đường dẫn:
 *   /api/products?category=laptop&brand=1&brand=2&q=asus&page=2
 * Trường nào null (hoặc danh sách rỗng) nghĩa là KHÔNG lọc theo trường đó.
 */
public record ProductFilter(
        String category,      // slug danh mục, ví dụ "laptop"
        List<Long> brandIds,  // có thể chọn nhiều hãng cùng lúc
        String q,             // từ khoá tìm theo tên
        String sort,          // hiện chỉ có newest
        int page              // đếm từ 1
) {
}
