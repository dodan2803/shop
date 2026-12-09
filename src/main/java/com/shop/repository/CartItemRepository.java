package com.shop.repository;

import com.shop.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Bảng cart_items.
 * Kế thừa JpaRepository<CartItem, Long> là có sẵn findAll, findById, save, delete, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /** Giỏ của một người, món bỏ vào trước đứng trước. */
    List<CartItem> findByUserIdOrderByIdAsc(Long userId);

    /** Dòng giỏ của đúng sản phẩm này (để tăng số lượng thay vì thêm dòng mới). */
    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);
}
