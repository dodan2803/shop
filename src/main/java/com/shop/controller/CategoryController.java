package com.shop.controller;

import com.shop.dto.CategoryResponse;
import com.shop.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * GET /api/categories: ai cũng gọi được (header dùng để vẽ menu danh mục).
 * Controller mỏng: không kiểm tra gì, không đụng Repository, chỉ chuyển việc cho Service.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return categoryService.findAll();
    }
}
