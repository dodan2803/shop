package com.shop.dto;

import com.shop.entity.Brand;

/** Một hãng: { "id": 1, "name": "ASUS" }. */
public record BrandResponse(Long id, String name) {

    public static BrandResponse from(Brand brand) {
        return new BrandResponse(brand.getId(), brand.getName());
    }
}
