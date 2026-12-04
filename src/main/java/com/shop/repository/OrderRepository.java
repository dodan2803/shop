package com.shop.repository;

import com.shop.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Bảng orders.
 * Truy vấn đơn hàng và doanh thu do người làm các chức năng đó thêm vào đây.
 * Kế thừa JpaRepository<Order, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface OrderRepository extends JpaRepository<Order, Long> {
}
