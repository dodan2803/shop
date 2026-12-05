package com.shop.dto;

import java.util.List;

/**
 * Điều kiện lọc của trang danh sách, lấy từ đường dẫn:
 *   /api/products?category=laptop&brand=1&brand=2&minPrice=15000000&maxPrice=25000000&q=asus&sort=price_asc&page=2
 * Trường nào null (hoặc danh sách rỗng) nghĩa là KHÔNG lọc theo trường đó.
 */
public record ProductFilter(
        String category,      // slug danh mục, ví dụ "laptop"
        List<Long> brandIds,  // có thể chọn nhiều hãng cùng lúc
        Long minPrice,        // đồng, so với giá khách thực trả
        Long maxPrice,
        String q,             // từ khoá tìm theo tên
        String sort,          // newest | price_asc | price_desc
        int page              // đếm từ 1
) {
}
