package com.alcoholstore.service;

import com.alcoholstore.model.CartItem;
import com.alcoholstore.model.Product;
import com.alcoholstore.repository.CartItemRepository;
import com.alcoholstore.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    // Получить или создать sessionId
    public String getOrCreateSessionId(HttpSession session) {
        String sessionId = (String) session.getAttribute("cartSessionId");
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = UUID.randomUUID().toString();
            session.setAttribute("cartSessionId", sessionId);
        }
        return sessionId;
    }

    // Добавить товар в корзину
    @Transactional
    public void addToCart(String sessionId, Long productId, Integer quantity) {
        // Проверяем, есть ли уже такой товар в корзине
        CartItem existingItem = cartItemRepository.findBySessionIdAndProductId(sessionId, productId);

        if (existingItem != null) {
            // Если уже есть - увеличиваем количество
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemRepository.save(existingItem);
        } else {
            // Если нет - создаем новую запись
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Товар не найден: " + productId));

            CartItem newItem = new CartItem(sessionId, product, quantity);
            cartItemRepository.save(newItem);
        }
    }

    // Получить все товары в корзине
    public List<CartItem> getCartItems(String sessionId) {
        return cartItemRepository.findBySessionId(sessionId);
    }

    // Удалить товар из корзины
    @Transactional
    public void removeFromCart(String sessionId, Long productId) {
        cartItemRepository.deleteBySessionIdAndProductId(sessionId, productId);
    }

    // Обновить количество товара
    @Transactional
    public void updateQuantity(String sessionId, Long productId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findBySessionIdAndProductId(sessionId, productId);
        if (cartItem != null) {
            if (quantity <= 0) {
                cartItemRepository.deleteBySessionIdAndProductId(sessionId, productId);
            } else {
                cartItem.setQuantity(quantity);
                cartItemRepository.save(cartItem);
            }
        }
    }

    // Очистить корзину
    @Transactional
    public void clearCart(String sessionId) {
        cartItemRepository.deleteBySessionId(sessionId);
    }

    // Получить общую сумму корзины
    public BigDecimal getTotalPrice(String sessionId) {
        BigDecimal total = cartItemRepository.getTotalPriceBySessionId(sessionId);
        return total != null ? total : BigDecimal.ZERO;
    }

    // Получить количество товаров в корзине
    public int getCartItemsCount(String sessionId) {
        Integer count = cartItemRepository.countBySessionId(sessionId);
        return count != null ? count : 0;
    }
}