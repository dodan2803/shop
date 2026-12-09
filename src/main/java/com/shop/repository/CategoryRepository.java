package com.shop.repository;

import com.shop.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Bảng categories.
 * Kế thừa JpaRepository<Category, Long> là có sẵn findAll, findById, save, deleteById, count...
 * Spring tự viết phần thân các hàm dựa vào TÊN hàm (findBy..., existsBy..., OrderBy...).
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
    /** Trang danh sách mở theo đường dẫn /category.html?slug=laptop. */
    Optional<Category> findBySlug(String slug);

    /* Kiểm tra trùng khi thêm (existsBy...) và khi sửa (...AndIdNot: trùng với danh mục KHÁC). */
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);
}
