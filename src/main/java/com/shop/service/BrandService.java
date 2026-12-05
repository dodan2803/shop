package com.shop.service;

import com.shop.config.ApiException;
import com.shop.dto.BrandResponse;
import com.shop.entity.Brand;
import com.shop.entity.Category;
import com.shop.repository.BrandRepository;
import com.shop.repository.CategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BrandService {

    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;

    public BrandService(BrandRepository brandRepository, CategoryRepository categoryRepository) {
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
    }

    /** Không truyền danh mục: mọi hãng. Có danh mục: chỉ hãng đang có hàng trong danh mục đó. */
    public List<BrandResponse> list(String categorySlug) {
        List<Brand> brands;
        if (categorySlug == null || categorySlug.isBlank()) {
            brands = brandRepository.findAllByOrderByNameAsc();
        } else {
            Category category = categoryRepository.findBySlug(categorySlug)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy danh mục"));
            brands = brandRepository.findBrandsInCategory(category.getId());
        }
        return brands.stream().map(BrandResponse::from).toList();
    }
}
