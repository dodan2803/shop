package com.shop.dto;

import java.util.List;

/** Cả giỏ hàng. Tiền do SERVER tính từ giá trong CSDL. */
public record CartResponse(
        List<Item> items,
        int totalQuantity,
        long totalAmount
) {
    /**
     * Một dòng trong giỏ.
     *
     * @param problem null nếu ổn; có chữ nếu món này không mua được ("Đã ngừng bán", "Chỉ còn 2 sản phẩm"...)
     */
    public record Item(
            Long productId,
            String name,
            String thumbnail,
            long unitPrice,     // giá hiện tại (giá giảm nếu có)
            long originalPrice, // giá gốc, để gạch ngang nếu đang giảm
            int quantity,
            int stock,
            long lineTotal,     // unitPrice × quantity
            String problem
    ) {
    }
}
