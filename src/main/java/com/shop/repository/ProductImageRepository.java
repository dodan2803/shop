package com.shop.repository;

import com.shop.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * Bảng product_images.
 * Kế thừa JpaRepository<ProductImage, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    /** Ảnh của một sản phẩm, ảnh có sort_order nhỏ đứng trước. */
    List<ProductImage> findByProductIdOrderBySortOrderAsc(Long productId);

    /** Xoá hết của một sản phẩm (trước khi lưu lại danh sách mới từ form admin). Một câu DELETE duy nhất. */
    @Modifying
    @Query("DELETE FROM ProductImage x WHERE x.product.id = :productId")
    void deleteByProductId(Long productId);
}
