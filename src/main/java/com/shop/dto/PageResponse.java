package com.shop.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Một trang kết quả, dùng cho mọi danh sách có phân trang:
 * { "items": [...], "page": 1, "totalPages": 4, "totalItems": 41 }
 *
 * page đếm từ 1 cho dễ hiểu với người dùng (Spring đếm từ 0, đổi ở đây).
 * Không trả thẳng đối tượng Page của Spring vì JSON của nó rất dài và có thể đổi theo phiên bản.
 */
public record PageResponse<T>(List<T> items, int page, int totalPages, long totalItems) {

    /** Đổi Page<Entity> thành PageResponse<DTO>, mapper là hàm đổi từng phần tử (ví dụ ProductCardResponse::from). */
    public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber() + 1,
                page.getTotalPages(),
                page.getTotalElements());
    }
}
