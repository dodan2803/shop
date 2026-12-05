package com.shop.controller;

import com.shop.dto.BrandResponse;
import com.shop.service.BrandService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** GET /api/brands, hoặc /api/brands?category=laptop để chỉ lấy hãng có hàng trong danh mục. */
@RestController
@RequestMapping("/api/brands")
public class BrandController {

    private final BrandService brandService;

    public BrandController(BrandService brandService) {
        this.brandService = brandService;
    }

    @GetMapping
    public List<BrandResponse> list(@RequestParam(required = false) String category) {
        return brandService.list(category);
    }
}
