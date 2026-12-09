package com.shop.config;

import com.shop.dto.MessageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Bắt mọi lỗi ném ra từ Controller / Service / Interceptor và đổi thành JSON
 * { "message": "..." } kèm mã HTTP, đúng quy ước "lỗi trả { message }" của nhóm.
 * Nhờ lớp này, Controller không cần viết try/catch.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Lỗi nghiệp vụ do chính code của nhóm ném ra. */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<MessageResponse> handleApi(ApiException ex) {
        return build(ex.getStatus(), ex.getMessage());
    }

    /**
     * Dữ liệu không qua được @Valid (@NotBlank, @Email...): trả câu báo lỗi của MỘT trường.
     * Spring trả các lỗi theo thứ tự bất kỳ, nên ta tự chọn lỗi của trường khai báo TRƯỚC
     * trong record (thường cũng là ô nằm trên cùng form): form trống thì báo "nhập tên" trước "chọn hãng".
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<MessageResponse> handleValidation(MethodArgumentNotValidException ex) {
        Class<?> type = ex.getParameter().getParameterType();
        List<String> fieldOrder = type.isRecord()
                ? Arrays.stream(type.getRecordComponents()).map(RecordComponent::getName).toList()
                : List.of();

        FieldError first = ex.getBindingResult().getFieldErrors().stream()
                .min(Comparator.comparingInt(error -> {
                    String field = error.getField().split("[.\\[]")[0];   // "specs[0].value" → "specs"
                    int index = fieldOrder.indexOf(field);
                    return index < 0 ? Integer.MAX_VALUE : index;
                }))
                .orElse(null);
        String message = first != null ? first.getDefaultMessage() : "Dữ liệu không hợp lệ";
        return build(HttpStatus.BAD_REQUEST, message);
    }

    /** Body không phải JSON hợp lệ, ví dụ thiếu dấu ngoặc hoặc gửi chữ vào chỗ cần số. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<MessageResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "Dữ liệu gửi lên không đúng định dạng JSON");
    }

    /** Tham số trên đường dẫn sai kiểu, ví dụ /api/products/abc trong khi id phải là số. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<MessageResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(HttpStatus.BAD_REQUEST, "Tham số '" + ex.getName() + "' không hợp lệ");
    }

    /** Mọi lỗi còn lại. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageResponse> handleOther(Exception ex) {
        // Các lỗi chuẩn của Spring (đường dẫn không tồn tại 404, sai phương thức 405...)
        // đã tự mang mã HTTP đúng: giữ nguyên mã đó.
        if (ex instanceof ErrorResponse errorResponse) {
            HttpStatusCode status = errorResponse.getStatusCode();
            return build(status, defaultMessage(status));
        }
        // Lỗi không lường trước: ghi đầy đủ vào log để tìm lỗi, nhưng không lộ chi tiết ra ngoài
        log.error("Lỗi không xử lý được", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Lỗi máy chủ, vui lòng thử lại sau");
    }

    private ResponseEntity<MessageResponse> build(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(new MessageResponse(message));
    }

    private String defaultMessage(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> "Yêu cầu không hợp lệ";
            case 404 -> "Không tìm thấy";
            case 405 -> "Phương thức không được hỗ trợ";
            case 409 -> "Dữ liệu bị trùng hoặc đang được sử dụng";
            case 415 -> "Kiểu dữ liệu gửi lên không được hỗ trợ";
            default -> "Có lỗi xảy ra";
        };
    }
}
