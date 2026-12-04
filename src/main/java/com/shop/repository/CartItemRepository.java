package com.shop.repository;

import com.shop.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Bảng cart_items.
 * Truy vấn giỏ hàng do người làm chức năng giỏ hàng thêm vào đây.
 * Kế thừa JpaRepository<CartItem, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
