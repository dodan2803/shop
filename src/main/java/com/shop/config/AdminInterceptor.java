package com.shop.config;

import com.shop.entity.Role;
import com.shop.entity.User;
import com.shop.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Chạy TRƯỚC mọi Controller có đường dẫn /api/admin/** (đăng ký trong WebConfig).
 * Chưa đăng nhập: 401. Đăng nhập nhưng không phải ADMIN: 403. Đúng ADMIN: cho đi tiếp.
 *
 * Nhờ lớp này, Người 4 và Người 5 viết Controller /api/admin/... không cần tự kiểm tra quyền.
 */
@Component
public class AdminInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    public AdminInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // getSession(false): chỉ lấy session đang có, không tạo session mới cho người lạ
        User user = authService.findCurrentUser(request.getSession(false))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập"));

        if (user.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền dùng chức năng quản trị");
        }
        return true; // true = cho request đi tiếp tới Controller
    }
}
