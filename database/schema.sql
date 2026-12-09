-- =====================================================================
-- schema.sql: tạo lại TOÀN BỘ database shop_db (7 bảng).
-- Chạy file này sẽ XOÁ shop_db cũ trên máy bạn, rồi tạo mới từ đầu.
-- Chạy xong thì chạy tiếp seed.sql để có dữ liệu mẫu.
--
-- Quy ước: bảng và cột snake_case; tiền lưu BIGINT, đơn vị đồng.
-- =====================================================================

DROP DATABASE IF EXISTS shop_db;

-- utf8mb4: lưu được tiếng Việt và emoji.
-- utf8mb4_0900_ai_ci: so sánh không phân biệt hoa/thường và dấu,
-- nên tìm "man hinh" vẫn ra "Màn hình".
CREATE DATABASE shop_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE shop_db;

-- Báo cho MySQL biết file này viết bằng UTF-8, để tiếng Việt không bị lỗi font
-- khi chạy bằng dòng lệnh `mysql` (Workbench vốn đã dùng UTF-8).
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. users: khách hàng
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,          -- chỉ lưu bản BCrypt (60 ký tự), không lưu mật khẩu gốc
    phone         VARCHAR(20)  NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
);

-- ---------------------------------------------------------------------
-- 2. categories: Laptop, PC, Màn hình, CPU, VGA, RAM...
-- ---------------------------------------------------------------------
CREATE TABLE categories (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,                   -- tên không dấu dùng trên đường dẫn: man-hinh
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name),
    UNIQUE KEY uk_categories_slug (slug)
);

-- ---------------------------------------------------------------------
-- 3. brands: ASUS, MSI, Intel...
-- ---------------------------------------------------------------------
CREATE TABLE brands (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_brands_name (name)
);

-- ---------------------------------------------------------------------
-- 4. products
-- ---------------------------------------------------------------------
CREATE TABLE products (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(255) NOT NULL,
    category_id BIGINT       NOT NULL,
    brand_id    BIGINT       NOT NULL,
    price       BIGINT       NOT NULL,            -- giá gốc, đồng
    sale_price  BIGINT       NULL,                -- giá giảm; NULL = không giảm
    stock       INT          NOT NULL DEFAULT 0,  -- tồn kho
    description TEXT         NULL,
    thumbnail   VARCHAR(255) NULL,                -- ảnh đại diện trên thẻ sản phẩm
    active      BIT(1)       NOT NULL DEFAULT b'1',   -- 0 = đã ẩn (thay cho xoá hẳn)
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_products_price (price),
    KEY idx_products_created_at (created_at),
    -- RESTRICT: không cho xoá danh mục / hãng khi còn sản phẩm thuộc nó
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT,
    CONSTRAINT fk_products_brand    FOREIGN KEY (brand_id)    REFERENCES brands (id)     ON DELETE RESTRICT,
    CONSTRAINT ck_products_price CHECK (price > 0),
    CONSTRAINT ck_products_sale  CHECK (sale_price IS NULL OR (sale_price > 0 AND sale_price < price)),
    CONSTRAINT ck_products_stock CHECK (stock >= 0)
);

-- ---------------------------------------------------------------------
-- 5. product_images: nhiều ảnh cho một sản phẩm
-- ---------------------------------------------------------------------
CREATE TABLE product_images (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    product_id BIGINT       NOT NULL,
    url        VARCHAR(255) NOT NULL,
    sort_order INT          NOT NULL DEFAULT 0,   -- ảnh nào hiện trước
    PRIMARY KEY (id),
    -- CASCADE: xoá sản phẩm thì ảnh của nó đi theo
    CONSTRAINT fk_product_images_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 6. product_specs: thông số dạng tên – giá trị ("CPU" – "i5-12400F")
-- ---------------------------------------------------------------------
CREATE TABLE product_specs (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    product_id BIGINT       NOT NULL,
    name       VARCHAR(100) NOT NULL,
    value      VARCHAR(255) NOT NULL,
    sort_order INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_product_specs_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- 7. cart_items: giỏ hàng lưu trong CSDL, theo từng người dùng
-- ---------------------------------------------------------------------
CREATE TABLE cart_items (
    id         BIGINT NOT NULL AUTO_INCREMENT,
    user_id    BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT    NOT NULL,
    PRIMARY KEY (id),
    -- mỗi cặp user–sản phẩm chỉ một dòng: thêm lại cùng sản phẩm thì tăng quantity
    UNIQUE KEY uk_cart_items_user_product (user_id, product_id),
    CONSTRAINT fk_cart_items_user    FOREIGN KEY (user_id)    REFERENCES users (id)    ON DELETE CASCADE,
    CONSTRAINT fk_cart_items_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT ck_cart_items_quantity CHECK (quantity > 0)
);
