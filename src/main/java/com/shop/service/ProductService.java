package com.shop.service;

import com.shop.config.ApiException;
import com.shop.dto.HomeProductsResponse;
import com.shop.dto.PageResponse;
import com.shop.dto.ProductCardResponse;
import com.shop.dto.ProductDetailResponse;
import com.shop.dto.ProductFilter;
import com.shop.entity.Category;
import com.shop.entity.Product;
import com.shop.repository.CategoryRepository;
import com.shop.repository.ProductImageRepository;
import com.shop.repository.ProductRepository;
import com.shop.repository.ProductSpecRepository;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** Các chức năng XEM sản phẩm của khách: danh sách + lọc + tìm, trang chủ, chi tiết. */
@Service
public class ProductService {

    public static final int PAGE_SIZE = 12;
    private static final int HOME_SECTION_SIZE = 8;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductImageRepository imageRepository;
    private final ProductSpecRepository specRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          ProductImageRepository imageRepository,
                          ProductSpecRepository specRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.imageRepository = imageRepository;
        this.specRepository = specRepository;
    }

    /* ------------------------------------------------------------------ danh sách */

    /**
     * Danh sách có lọc, tìm, sắp xếp, phân trang.
     *
     * Vì sao không viết sẵn một câu truy vấn? Có 6 điều kiện lọc, mỗi cái có thể có hoặc không,
     * tức 2^6 = 64 kiểu kết hợp. Thay vào đó ta dùng Specification: một hàm nhận "bảng" (root)
     * và trả về điều kiện WHERE. Trong hàm, có tham số nào thì thêm điều kiện đó vào danh sách,
     * cuối cùng nối tất cả bằng AND. Spring chạy hàm này để sinh ra câu SQL.
     */
    public PageResponse<ProductCardResponse> search(ProductFilter filter) {
        if (filter.page() < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Số trang phải từ 1 trở lên");
        }
        if (filter.minPrice() != null && filter.maxPrice() != null && filter.minPrice() > filter.maxPrice()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Giá thấp nhất không được lớn hơn giá cao nhất");
        }
        String sort = filter.sort() == null ? "newest" : filter.sort();
        if (!List.of("newest", "price_asc", "price_desc").contains(sort)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cách sắp xếp không hợp lệ");
        }

        // Đổi slug ("laptop") thành id. Slug sai thì báo 404 thay vì trả danh sách rỗng khó hiểu.
        Long categoryId = null;
        if (hasText(filter.category())) {
            Category category = categoryRepository.findBySlug(filter.category())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục"));
            categoryId = category.getId();
        }
        final Long catId = categoryId; // biến dùng trong lambda phải là final

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> conditions = new ArrayList<>();

            // Giá khách thực trả = giá giảm nếu có, không thì giá gốc. SQL: COALESCE(sale_price, price)
            Expression<Long> currentPrice = cb.coalesce(root.get("salePrice"), root.get("price"));

            conditions.add(cb.isTrue(root.get("active")));             // luôn luôn: chỉ hàng đang bán

            if (catId != null) {
                conditions.add(cb.equal(root.get("category").get("id"), catId));
            }
            if (filter.brandIds() != null && !filter.brandIds().isEmpty()) {
                conditions.add(root.get("brand").get("id").in(filter.brandIds()));  // brand_id IN (1, 2)
            }
            if (filter.minPrice() != null) {
                conditions.add(cb.greaterThanOrEqualTo(currentPrice, filter.minPrice()));
            }
            if (filter.maxPrice() != null) {
                conditions.add(cb.lessThanOrEqualTo(currentPrice, filter.maxPrice()));
            }
            if (hasText(filter.q())) {
                // "asus 4060" → tên phải chứa "asus" VÀ chứa "4060" (không cần đứng liền nhau).
                // Bảng dùng collation không phân biệt hoa/thường và dấu, nên "man hinh" vẫn khớp "Màn hình".
                for (String word : filter.q().trim().split("\\s+")) {
                    conditions.add(cb.like(root.get("name"), "%" + escapeLike(word) + "%", '\\'));
                }
            }

            // Sắp xếp. Spring chạy hàm này 2 lần: một lần lấy dữ liệu, một lần ĐẾM tổng số dòng
            // (để biết có bao nhiêu trang). Câu đếm trả về Long và không cần ORDER BY.
            if (query.getResultType() != Long.class) {
                switch (sort) {
                    case "price_asc" -> query.orderBy(cb.asc(currentPrice), cb.desc(root.get("id")));
                    case "price_desc" -> query.orderBy(cb.desc(currentPrice), cb.desc(root.get("id")));
                    default -> query.orderBy(cb.desc(root.get("createdAt")), cb.desc(root.get("id")));
                }
            }

            return cb.and(conditions.toArray(new Predicate[0]));
        };

        // PageRequest.of(số trang đếm từ 0, số dòng mỗi trang) → SQL: LIMIT 12 OFFSET ...
        Page<Product> page = productRepository.findAll(spec, PageRequest.of(filter.page() - 1, PAGE_SIZE));
        return PageResponse.from(page, ProductCardResponse::from);
    }

    /* ------------------------------------------------------------------ trang chủ */

    public HomeProductsResponse home() {
        Limit limit = Limit.of(HOME_SECTION_SIZE);
        return new HomeProductsResponse(
                productRepository.findOnSale(limit).stream().map(ProductCardResponse::from).toList(),
                productRepository.findByActiveTrueOrderByCreatedAtDescIdDesc(limit).stream()
                        .map(ProductCardResponse::from).toList());
    }

    /* ------------------------------------------------------------------ chi tiết */

    public ProductDetailResponse detail(Long id) {
        Product product = productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
        return ProductDetailResponse.from(
                product,
                imageRepository.findByProductIdOrderBySortOrderAsc(id),
                specRepository.findByProductIdOrderBySortOrderAsc(id));
    }

    /* ------------------------------------------------------------------ tiện ích */

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    /** Trong LIKE, % và _ là ký tự đặc biệt. Người dùng gõ "100%" thì phải tìm đúng chữ "100%". */
    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
