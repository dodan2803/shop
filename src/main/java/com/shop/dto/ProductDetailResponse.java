package com.shop.dto;

import com.shop.entity.Product;
import com.shop.entity.ProductImage;
import com.shop.entity.ProductSpec;

import java.util.List;

/** Trang chi tiết sản phẩm: đủ ảnh, thông số, mô tả. */
public record ProductDetailResponse(
        Long id,
        String name,
        CategoryResponse category,
        BrandResponse brand,
        Long price,
        Long salePrice,
        int stock,          // trang chi tiết cần số tồn để giới hạn ô số lượng
        String description,
        List<String> images,
        List<Spec> specs
) {
    /** Một dòng thông số: { "name": "CPU", "value": "Intel Core i5-12500H" }. */
    public record Spec(String name, String value) {
    }

    public static ProductDetailResponse from(Product p, List<ProductImage> images, List<ProductSpec> specs) {
        List<String> imageUrls = images.stream().map(ProductImage::getUrl).toList();
        if (imageUrls.isEmpty() && p.getThumbnail() != null) {
            imageUrls = List.of(p.getThumbnail()); // chưa có ảnh phụ thì dùng ảnh đại diện
        }
        return new ProductDetailResponse(
                p.getId(),
                p.getName(),
                CategoryResponse.from(p.getCategory()),
                BrandResponse.from(p.getBrand()),
                p.getPrice(),
                p.getSalePrice(),
                p.getStock(),
                p.getDescription(),
                imageUrls,
                specs.stream().map(s -> new Spec(s.getName(), s.getValue())).toList());
    }
}
