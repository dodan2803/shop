package com.shop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/** Bảng products. Ảnh và thông số nằm ở ProductImage, ProductSpec. */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    /*
     * Nhiều sản phẩm thuộc một danh mục. Cột category_id trong bảng trở thành
     * cả một đối tượng Category trong Java: product.getCategory().getName().
     * EAGER: đọc sản phẩm là đọc luôn danh mục trong cùng lần truy vấn, nên ở
     * Controller/Service gọi getCategory() lúc nào cũng được. Nếu để LAZY, gọi
     * getCategory() sau khi đã đọc xong có thể gặp LazyInitializationException.
     */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    /** Giá gốc, đơn vị đồng. Long chứ không dùng double để không bị sai số làm tròn. */
    @Column(nullable = false)
    private Long price;

    /** Giá giảm; null nghĩa là không giảm. */
    @Column(name = "sale_price")
    private Long salePrice;

    @Column(nullable = false)
    private int stock = 0;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 255)
    private String thumbnail;

    /** false = đã ẩn: khách không thấy, nhưng dữ liệu vẫn còn để bán lại sau. */
    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Product() {
    }

    /** Giá khách thực trả: giá giảm nếu có, không thì giá gốc. */
    public Long getCurrentPrice() {
        return salePrice != null ? salePrice : price;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Brand getBrand() { return brand; }
    public void setBrand(Brand brand) { this.brand = brand; }

    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }

    public Long getSalePrice() { return salePrice; }
    public void setSalePrice(Long salePrice) { this.salePrice = salePrice; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getThumbnail() { return thumbnail; }
    public void setThumbnail(String thumbnail) { this.thumbnail = thumbnail; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
