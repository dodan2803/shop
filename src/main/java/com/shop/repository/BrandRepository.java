package com.shop.repository;

import com.shop.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Bảng brands.
 * Kế thừa JpaRepository<Brand, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface BrandRepository extends JpaRepository<Brand, Long> {
}
