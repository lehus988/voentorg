package com.alcoholstore.controller;

import com.alcoholstore.model.Order;
import com.alcoholstore.service.CartService;
import com.alcoholstore.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    // Страница оформления заказа
    @GetMapping("/checkout")
    public String checkoutPage(Model model, HttpSession session) {
        String sessionId = cartService.getOrCreateSessionId(session);
        BigDecimal totalPrice = cartService.getTotalPrice(sessionId);

        if (totalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return "redirect:/cart";
        }

        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("title", "Оформление заказа");
        model.addAttribute("cartItemsCount", cartService.getCartItemsCount(sessionId));
        return "checkout";
    }

    // Обработка оформления заказа
    @PostMapping("/place")
    public String placeOrder(@RequestParam String customerName,
                             @RequestParam String customerEmail,
                             @RequestParam(required = false) String customerPhone,
                             @RequestParam String deliveryAddress,
                             @RequestParam(required = false) String notes,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        try {
            String sessionId = cartService.getOrCreateSessionId(session);

            Order order = orderService.createOrderFromCart(
                    sessionId, customerName, customerEmail,
                    customerPhone, deliveryAddress, notes
            );

            redirectAttributes.addFlashAttribute("success",
                    "Заказ успешно оформлен! Номер заказа: " + order.getOrderNumber());
            return "redirect:/order/success/" + order.getId();

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/order/checkout";
        }
    }

    // Страница успешного оформления
    @GetMapping("/success/{orderId}")
    public String orderSuccess(@PathVariable Long orderId, Model model, HttpSession session) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            return "redirect:/";
        }

        String sessionId = cartService.getOrCreateSessionId(session);

        model.addAttribute("order", order);
        model.addAttribute("title", "Заказ оформлен");
        model.addAttribute("cartItemsCount", cartService.getCartItemsCount(sessionId));
        return "order-success";
    }

    // Страница списка заказов (для администратора)
    @GetMapping("/list")
    public String orderList(Model model, HttpSession session) {
        String sessionId = cartService.getOrCreateSessionId(session);

        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("title", "Список заказов");
        model.addAttribute("cartItemsCount", cartService.getCartItemsCount(sessionId));
        return "order-list";
    }

    // Страница деталей заказа
    @GetMapping("/details/{orderId}")
    public String orderDetails(@PathVariable Long orderId, Model model, HttpSession session) {
        String sessionId = cartService.getOrCreateSessionId(session);
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            return "redirect:/order/list";
        }

        model.addAttribute("order", order);
        model.addAttribute("title", "Детали заказа #" + order.getOrderNumber());
        model.addAttribute("cartItemsCount", cartService.getCartItemsCount(sessionId));
        return "order-details";
    }

    // Обновление статуса заказа
    @PostMapping("/update-status/{orderId}")
    public String updateOrderStatus(@PathVariable Long orderId,
                                    @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(orderId, status);
            redirectAttributes.addFlashAttribute("success", "Статус заказа обновлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/details/" + orderId;
    }

    // Отмена заказа
    @PostMapping("/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(orderId);
            redirectAttributes.addFlashAttribute("success", "Заказ отменен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/list";
    }
}