package com.shop.service;

import com.shop.config.ApiException;
import com.shop.dto.CartResponse;
import com.shop.entity.CartItem;
import com.shop.entity.Product;
import com.shop.entity.User;
import com.shop.repository.CartItemRepository;
import com.shop.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Giỏ hàng lưu trong BẢNG cart_items (không lưu trong trình duyệt), nên đăng nhập
 * máy khác vẫn thấy giỏ, và server luôn biết chính xác khách định mua gì.
 *
 * Mọi hàm nhận User đã đăng nhập từ Controller (Controller gọi authService.requireUser).
 */
@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public CartResponse getCart(User user) {
        List<CartItem> rows = cartItemRepository.findByUserIdOrderByIdAsc(user.getId());

        List<CartResponse.Item> items = rows.stream().map(row -> {
            Product p = row.getProduct();
            long unitPrice = p.getCurrentPrice();
            return new CartResponse.Item(
                    p.getId(), p.getName(), p.getThumbnail(),
                    unitPrice, p.getPrice(),
                    row.getQuantity(), p.getStock(),
                    unitPrice * row.getQuantity(),
                    problemOf(p, row.getQuantity()));
        }).toList();

        int totalQuantity = items.stream().mapToInt(CartResponse.Item::quantity).sum();
        long totalAmount = items.stream().mapToLong(CartResponse.Item::lineTotal).sum();
        return new CartResponse(items, totalQuantity, totalAmount);
    }

    /** Thêm vào giỏ. Đã có sản phẩm này trong giỏ thì CỘNG thêm số lượng. */
    @Transactional
    public CartResponse addItem(User user, Long productId, int quantity) {
        Product product = productRepository.findByIdAndActiveTrue(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));

        CartItem row = cartItemRepository.findByUserIdAndProductId(user.getId(), productId)
                .orElseGet(() -> {
                    CartItem newRow = new CartItem();
                    newRow.setUser(user);
                    newRow.setProduct(product);
                    newRow.setQuantity(0);
                    return newRow;
                });

        int newQuantity = row.getQuantity() + quantity;
        checkStock(product, newQuantity);
        row.setQuantity(newQuantity);
        cartItemRepository.save(row);
        return getCart(user);
    }

    /** Đổi số lượng của một món đã có trong giỏ. */
    @Transactional
    public CartResponse updateQuantity(User user, Long productId, int quantity) {
        CartItem row = findRow(user, productId);
        checkStock(row.getProduct(), quantity);
        row.setQuantity(quantity);
        cartItemRepository.save(row);
        return getCart(user);
    }

    @Transactional
    public CartResponse removeItem(User user, Long productId) {
        cartItemRepository.delete(findRow(user, productId));
        return getCart(user);
    }

    /* ------------------------------------------------------------------ */

    /** null nếu món này mua được; ngược lại là lý do không mua được (hiện chữ đỏ trong giỏ). */
    private static String problemOf(Product p, int quantity) {
        if (!p.isActive()) return "Sản phẩm đã ngừng bán";
        if (p.getStock() == 0) return "Sản phẩm đã hết hàng";
        if (quantity > p.getStock()) return "Chỉ còn " + p.getStock() + " sản phẩm";
        return null;
    }

    private void checkStock(Product product, int quantity) {
        if (product.getStock() == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sản phẩm đã hết hàng");
        }
        if (quantity > product.getStock()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Chỉ còn " + product.getStock() + " sản phẩm \"" + product.getName() + "\"");
        }
    }

    /** Chỉ tìm trong giỏ của CHÍNH người này: khách A không đụng được giỏ của khách B. */
    private CartItem findRow(User user, Long productId) {
        return cartItemRepository.findByUserIdAndProductId(user.getId(), productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sản phẩm không có trong giỏ"));
    }
}
