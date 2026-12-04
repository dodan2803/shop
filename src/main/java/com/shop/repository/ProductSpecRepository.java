package com.shop.repository;

import com.shop.entity.ProductSpec;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Bảng product_specs.
 * Kế thừa JpaRepository<ProductSpec, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface ProductSpecRepository extends JpaRepository<ProductSpec, Long> {
    /** Thông số của một sản phẩm, theo đúng thứ tự hiển thị. */
    List<ProductSpec> findByProductIdOrderBySortOrderAsc(Long productId);
}
