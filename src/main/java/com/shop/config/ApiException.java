package com.shop.config;

import org.springframework.http.HttpStatus;

/**
 * Lỗi nghiệp vụ mà Service ném ra khi gặp tình huống không hợp lệ.
 * GlobalExceptionHandler bắt lỗi này và trả về { "message": ... } với đúng mã HTTP.
 *
 * Ví dụ trong Service:
 *   throw new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm");
 *   throw new ApiException(HttpStatus.BAD_REQUEST, "Số lượng vượt quá tồn kho");
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
