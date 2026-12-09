package com.shop.controller;

import com.shop.dto.AddCartItemRequest;
import com.shop.dto.CartResponse;
import com.shop.dto.UpdateCartItemRequest;
import com.shop.service.AuthService;
import com.shop.service.CartService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Giỏ hàng. Mọi API đều cần đăng nhập: requireUser(session) chưa đăng nhập thì trả 401.
 * Người dùng lấy từ SESSION trên server, không bao giờ lấy userId từ trình duyệt gửi lên,
 * nên không ai sửa được giỏ của người khác. Mọi API trả lại cả giỏ mới để trang vẽ lại ngay.
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final AuthService authService;

    public CartController(CartService cartService, AuthService authService) {
        this.cartService = cartService;
        this.authService = authService;
    }

    @GetMapping
    public CartResponse get(HttpSession session) {
        return cartService.getCart(authService.requireUser(session));
    }

    @PostMapping("/items")
    public CartResponse add(@Valid @RequestBody AddCartItemRequest body, HttpSession session) {
        return cartService.addItem(authService.requireUser(session), body.productId(), body.quantity());
    }

    @PutMapping("/items/{productId}")
    public CartResponse update(@PathVariable Long productId,
                               @Valid @RequestBody UpdateCartItemRequest body,
                               HttpSession session) {
        return cartService.updateQuantity(authService.requireUser(session), productId, body.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse remove(@PathVariable Long productId, HttpSession session) {
        return cartService.removeItem(authService.requireUser(session), productId);
    }
}
