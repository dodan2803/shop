package com.shop.repository;

import com.shop.entity.Product;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Bảng products.
 * Kế thừa JpaRepository<Product, Long> là có sẵn findAll, findById, save, deleteById, count...
 *
 * JpaSpecificationExecutor: thêm hàm findAll(Specification, Pageable) để trang danh sách
 * ghép điều kiện lọc lúc chạy (có tham số nào thì thêm điều kiện đó). Xem ProductService.search().
 */
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /** Trang chi tiết: chỉ tìm sản phẩm đang bán, sản phẩm đã ẩn coi như không có. */
    Optional<Product> findByIdAndActiveTrue(Long id);

    /** Trang chủ, khối "Sản phẩm mới": mới thêm đứng trước. Limit.of(8) = lấy 8 cái. */
    List<Product> findByActiveTrueOrderByCreatedAtDescIdDesc(Limit limit);

    /**
     * Trang chủ, khối "Đang giảm giá": giảm nhiều nhất (theo %) đứng trước.
     * Tên hàm không diễn tả được phép chia nên viết câu JPQL bằng tay.
     * JPQL giống SQL nhưng dùng tên lớp/thuộc tính Java (Product, salePrice) thay vì tên bảng/cột.
     */
    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true AND p.salePrice IS NOT NULL
            ORDER BY (p.price - p.salePrice) * 1.0 / p.price DESC, p.id DESC
            """)
    List<Product> findOnSale(Limit limit);

    /** Số sản phẩm (kể cả đã ẩn) thuộc danh mục / hãng: > 0 thì không cho xoá danh mục / hãng đó. */
    long countByCategoryId(Long categoryId);

    long countByBrandId(Long brandId);
}
