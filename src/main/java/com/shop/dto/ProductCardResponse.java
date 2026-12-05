package com.shop.dto;

import com.shop.entity.Product;

/**
 * Một sản phẩm dạng THẺ (trang chủ, danh sách, tìm kiếm): chỉ những gì thẻ cần hiện.
 * Không có mô tả, ảnh phụ, thông số: các thứ đó chỉ trang chi tiết mới cần,
 * gửi kèm 12 thẻ một lần thì JSON nặng mà không để làm gì.
 */
public record ProductCardResponse(
        Long id,
        String name,
        String thumbnail,
        String brandName,
        Long price,       // giá gốc
        Long salePrice,   // giá giảm, null = không giảm
        boolean inStock   // chỉ cho biết còn/hết, không lộ số tồn kho thật
) {
    public static ProductCardResponse from(Product p) {
        return new ProductCardResponse(
                p.getId(),
                p.getName(),
                p.getThumbnail(),
                p.getBrand().getName(),
                p.getPrice(),
                p.getSalePrice(),
                p.getStock() > 0);
    }
}
