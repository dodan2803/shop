package com.shop.service;

import com.shop.config.ApiException;
import com.shop.dto.ChangePasswordRequest;
import com.shop.dto.UpdateProfileRequest;
import com.shop.dto.UserResponse;
import com.shop.entity.User;
import com.shop.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Thông tin cá nhân và đổi mật khẩu của chính người đang đăng nhập. */
@Service
public class UserProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserProfileService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse updateProfile(User current, UpdateProfileRequest request) {
        // Đọc lại đúng bản ghi trong giao dịch này trước khi sửa
        User user = userRepository.findById(current.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));
        user.setFullName(request.fullName());
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone());
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void changePassword(User current, ChangePasswordRequest request) {
        User user = userRepository.findById(current.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));

        // Phải biết mật khẩu cũ mới được đổi: phòng trường hợp ai đó dùng máy đang mở sẵn đăng nhập
        if (!passwordEncoder.matches(request.oldPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mật khẩu hiện tại không đúng");
        }
        if (request.oldPassword().equals(request.newPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mật khẩu mới phải khác mật khẩu hiện tại");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword())); // chỉ lưu bản mã hoá
        userRepository.save(user);
    }
}
