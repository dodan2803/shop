package com.shop.repository;

import com.shop.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Bảng products.
 * Truy vấn lọc / tìm / sắp xếp sản phẩm do người làm trang danh sách sản phẩm thêm vào đây.
 * Kế thừa JpaRepository<Product, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
