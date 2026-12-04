package com.shop.service;

import com.shop.dto.CategoryResponse;
import com.shop.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * CHỨC NĂNG MẪU. Mọi API mới trong project làm theo đúng khuôn này:
 *   Repository (đọc bảng) → Service (xử lý, đổi Entity thành DTO) → Controller (nhận request, trả JSON).
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /** Toàn bộ danh mục theo thứ tự id, để menu trên header luôn xếp giống nhau. */
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll(Sort.by("id")).stream()
                .map(CategoryResponse::from)
                .toList();
    }
}
