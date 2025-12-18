package com.alcoholstore.service;

import com.alcoholstore.model.*;
import com.alcoholstore.repository.OrderRepository;
import com.alcoholstore.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductRepository productRepository;

    // Создать заказ из корзины
    @Transactional
    public Order createOrderFromCart(String sessionId, String customerName,
                                     String customerEmail, String customerPhone,
                                     String deliveryAddress, String notes) {

        // Получаем товары из корзины
        List<CartItem> cartItems = cartService.getCartItems(sessionId);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Корзина пуста");
        }

        // Рассчитываем общую сумму
        BigDecimal totalAmount = cartService.getTotalPrice(sessionId);

        // Создаем заказ
        Order order = new Order(customerName, customerEmail, deliveryAddress, totalAmount);
        order.setCustomerPhone(customerPhone);
        order.setNotes(notes);

        // Добавляем товары в заказ и обновляем остатки
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            // Проверяем наличие на складе
            if (product.getInStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Недостаточно товара на складе: " + product.getName());
            }

            // Создаем элемент заказа
            OrderItem orderItem = new OrderItem(order, product, cartItem.getQuantity());
            order.getOrderItems().add(orderItem);

            // Обновляем остатки на складе
            product.setInStock(product.getInStock() - cartItem.getQuantity());
            productRepository.save(product);
        }

        // Сохраняем заказ
        Order savedOrder = orderRepository.save(order);

        // Очищаем корзину
        cartService.clearCart(sessionId);

        return savedOrder;
    }

    // Получить все заказы
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Получить заказ по ID
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    // Получить заказы по email
    public List<Order> getOrdersByEmail(String email) {
        return orderRepository.findByCustomerEmailOrderByCreatedAtDesc(email);
    }

    // Обновить статус заказа
    @Transactional
    public void updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Заказ не найден"));
        order.setStatus(status);
        orderRepository.save(order);
    }

    // Отменить заказ (возврат товаров на склад)
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Заказ не найден"));

        // Возвращаем товары на склад
        for (OrderItem orderItem : order.getOrderItems()) {
            Product product = orderItem.getProduct();
            product.setInStock(product.getInStock() + orderItem.getQuantity());
            productRepository.save(product);
        }

        // Обновляем статус
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }
}