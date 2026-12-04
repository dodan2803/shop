package com.shop.repository;

import com.shop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Bảng users.
 * Kế thừa JpaRepository<User, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface UserRepository extends JpaRepository<User, Long> {
    /** Tìm theo email để đăng nhập. Optional: có thể không tìm thấy. */
    Optional<User> findByEmail(String email);

    /** Đăng ký: kiểm tra email đã có người dùng chưa. */
    boolean existsByEmail(String email);
}
