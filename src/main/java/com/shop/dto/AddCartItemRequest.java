package com.shop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * POST /api/cart/items: { "productId": 5, "quantity": 1 }.
 * Cố ý KHÔNG có giá: giá luôn lấy từ CSDL, trình duyệt gửi giá lên cũng bị bỏ qua.
 */
public record AddCartItemRequest(

        @NotNull(message = "Thiếu mã sản phẩm")
        Long productId,

        @NotNull(message = "Thiếu số lượng")
        @Min(value = 1, message = "Số lượng phải từ 1 trở lên")
        @Max(value = 99, message = "Mỗi lần thêm tối đa 99 sản phẩm")
        Integer quantity
) {
}
