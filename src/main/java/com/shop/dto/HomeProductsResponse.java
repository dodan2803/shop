package com.shop.dto;

import java.util.List;

/** Hai khối sản phẩm trên trang chủ, lấy trong MỘT lần gọi GET /api/products/featured. */
public record HomeProductsResponse(
        List<ProductCardResponse> onSale,   // đang giảm giá, giảm nhiều (theo %) đứng trước
        List<ProductCardResponse> newest    // mới về
) {
}
