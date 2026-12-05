package com.shop.controller;

import com.shop.dto.HomeProductsResponse;
import com.shop.dto.PageResponse;
import com.shop.dto.ProductCardResponse;
import com.shop.dto.ProductDetailResponse;
import com.shop.dto.ProductFilter;
import com.shop.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** API xem sản phẩm, ai cũng gọi được. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * GET /api/products?category=laptop&brand=1&brand=2&minPrice=...&maxPrice=...&q=...&sort=price_asc&page=1
     * required = false: không có tham số thì Spring truyền null. Gửi chữ vào chỗ cần số
     * (minPrice=abc) thì GlobalExceptionHandler trả 400 "Tham số 'minPrice' không hợp lệ".
     */
    @GetMapping
    public PageResponse<ProductCardResponse> search(
            @RequestParam(required = false) String category,
            @RequestParam(name = "brand", required = false) List<Long> brandIds,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "1") int page) {
        return productService.search(new ProductFilter(category, brandIds, minPrice, maxPrice, q, sort, page));
    }

    /** Trang chủ: khối "Đang giảm giá" và "Sản phẩm mới". */
    @GetMapping("/featured")
    public HomeProductsResponse featured() {
        return productService.home();
    }

    /** {id} là phần thay đổi trên đường dẫn: /api/products/5 → id = 5. */
    @GetMapping("/{id}")
    public ProductDetailResponse detail(@PathVariable Long id) {
        return productService.detail(id);
    }
}
