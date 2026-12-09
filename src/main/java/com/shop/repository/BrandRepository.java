package com.shop.repository;

import com.shop.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Bảng brands.
 * Kế thừa JpaRepository<Brand, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface BrandRepository extends JpaRepository<Brand, Long> {

    List<Brand> findAllByOrderByNameAsc();

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    /**
     * Các hãng có ít nhất một sản phẩm ĐANG BÁN trong danh mục này.
     * Dùng cho cột lọc: trang Laptop không hiện Intel, Kingston...
     */
    @Query("""
            SELECT DISTINCT b FROM Product p JOIN p.brand b
            WHERE p.active = true AND p.category.id = :categoryId
            ORDER BY b.name
            """)
    List<Brand> findBrandsInCategory(Long categoryId);
}
