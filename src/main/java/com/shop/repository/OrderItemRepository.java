package com.shop.repository;

import com.shop.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Bảng order_items.
 * Kế thừa JpaRepository<OrderItem, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
