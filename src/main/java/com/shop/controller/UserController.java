package com.shop.controller;

import com.shop.dto.ChangePasswordRequest;
import com.shop.dto.MessageResponse;
import com.shop.dto.UpdateProfileRequest;
import com.shop.dto.UserResponse;
import com.shop.entity.User;
import com.shop.service.AuthService;
import com.shop.service.UserProfileService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Thông tin cá nhân của người đang đăng nhập (/api/users/me). Chưa đăng nhập: 401. */
@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final AuthService authService;
    private final UserProfileService profileService;

    public UserController(AuthService authService, UserProfileService profileService) {
        this.authService = authService;
        this.profileService = profileService;
    }

    @GetMapping
    public UserResponse me(HttpSession session) {
        return UserResponse.from(authService.requireUser(session));
    }

    @PutMapping
    public UserResponse update(@Valid @RequestBody UpdateProfileRequest body, HttpSession session) {
        User user = authService.requireUser(session);
        return profileService.updateProfile(user, body);
    }

    @PutMapping("/password")
    public MessageResponse changePassword(@Valid @RequestBody ChangePasswordRequest body, HttpSession session) {
        User user = authService.requireUser(session);
        profileService.changePassword(user, body);
        return new MessageResponse("Đã đổi mật khẩu");
    }
}
