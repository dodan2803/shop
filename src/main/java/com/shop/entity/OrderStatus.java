package com.shop.entity;

/**
 * Trạng thái đơn hàng, ứng với cột orders.status.
 * Luồng hợp lệ: PENDING -> SHIPPING -> DELIVERED; chỉ PENDING mới được CANCELLED.
 */
public enum OrderStatus {
    PENDING,     // chờ xác nhận
    SHIPPING,    // đang giao
    DELIVERED,   // đã giao (chỉ đơn này mới tính doanh thu)
    CANCELLED    // đã huỷ
}
