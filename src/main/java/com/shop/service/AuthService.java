package com.shop.service;

import com.shop.config.ApiException;
import com.shop.dto.LoginRequest;
import com.shop.dto.RegisterRequest;
import com.shop.entity.User;
import com.shop.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;

/**
 * Đăng ký, đăng nhập và "ai đang đăng nhập".
 *
 * Cách lưu đăng nhập: sau khi đăng nhập đúng, server ghi id người dùng vào HttpSession.
 * Trình duyệt giữ cookie JSESSIONID và tự gửi kèm mọi request sau, nên server
 * nhìn session là biết ai đang gọi. Trình duyệt không bao giờ giữ id hay vai trò.
 *
 * CẢ NHÓM DÙNG: API nào cần đăng nhập thì gọi requireUser(session) ở đầu hàm.
 */
@Service
public class AuthService {

    /** Tên thuộc tính trong session chứa id người đang đăng nhập. */
    public static final String SESSION_USER_ID = "userId";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Spring tự truyền UserRepository và PasswordEncoder vào (dependency injection)
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email này đã được đăng ký");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password())); // chỉ lưu bản mã hoá
        user.setPhone(blankToNull(request.phone()));
        // Không đọc role từ request: người tự đăng ký luôn là CUSTOMER (giá trị mặc định trong User)

        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // Hai người bấm đăng ký cùng một email gần như cùng lúc: cột email UNIQUE trong MySQL chặn lại
            throw new ApiException(HttpStatus.CONFLICT, "Email này đã được đăng ký");
        }
    }

    public User login(LoginRequest request) {
        // Sai email hay sai mật khẩu đều báo CÙNG một câu, để người ngoài không dò được email nào có tài khoản
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng"));

        if (user.isLocked()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Tài khoản của bạn đã bị khoá");
        }
        return user;
    }

    /**
     * Người đang đăng nhập, đọc lại từ CSDL ở mỗi lần gọi.
     * Rỗng nếu chưa đăng nhập, hoặc tài khoản vừa bị admin khoá (khoá là có hiệu lực ngay).
     */
    public Optional<User> findCurrentUser(HttpSession session) {
        if (session == null || !(session.getAttribute(SESSION_USER_ID) instanceof Long userId)) {
            return Optional.empty();
        }
        return userRepository.findById(userId).filter(user -> !user.isLocked());
    }

    /** Như findCurrentUser nhưng bắt buộc phải có: chưa đăng nhập thì trả lỗi 401. */
    public User requireUser(HttpSession session) {
        return findCurrentUser(session)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập"));
    }

    /** " An@Example.com " và "an@example.com" phải được coi là cùng một email. */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
