package com.shop.controller;

import com.shop.dto.LoginRequest;
import com.shop.dto.MessageResponse;
import com.shop.dto.RegisterRequest;
import com.shop.dto.UserResponse;
import com.shop.entity.User;
import com.shop.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API đăng nhập. Controller chỉ nhận request, gọi AuthService, trả JSON;
 * mọi kiểm tra nằm trong AuthService.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Đăng ký xong thì đăng nhập luôn. Trả 201 Created kèm thông tin người dùng. */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest body,
                                                 HttpServletRequest request) {
        User user = authService.register(body);
        startSession(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(user));
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        User user = authService.login(body);
        startSession(request, user);
        return UserResponse.from(user);
    }

    @PostMapping("/logout")
    public MessageResponse logout(HttpSession session) {
        authService.requireUser(session);
        session.invalidate(); // xoá session trên server: cookie cũ trong trình duyệt không còn tác dụng
        return new MessageResponse("Đã đăng xuất");
    }

    /** Giao diện gọi API này để biết ai đang đăng nhập. Chưa đăng nhập: 401. */
    @GetMapping("/me")
    public UserResponse me(HttpSession session) {
        return UserResponse.from(authService.requireUser(session));
    }

    private void startSession(HttpServletRequest request, User user) {
        request.getSession();     // tạo session nếu chưa có
        request.changeSessionId(); // đổi mã session sau khi đăng nhập: chống tấn công "session fixation"
        request.getSession().setAttribute(AuthService.SESSION_USER_ID, user.getId());
    }
}
