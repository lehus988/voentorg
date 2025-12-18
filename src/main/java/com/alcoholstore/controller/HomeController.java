package com.alcoholstore.controller;

import com.alcoholstore.model.CartItem;
import com.alcoholstore.model.Product;
import com.alcoholstore.service.CartService;
import com.alcoholstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private CartService cartService;

    // Перенаправление с корня на index
    @GetMapping("/")
    public String rootRedirect() {
        return "redirect:/index";
    }

    // Главная страница - ИСПРАВЛЕНО: добавлен метод для /index
    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        model.addAttribute("title", "Военторг 'Защитник'");
        model.addAttribute("cartItemsCount", getCartItemsCount(session));
        model.addAttribute("favoritesCount", getFavoritesCount(session));
        return "index";
    }

    // Старый метод home - можно удалить или оставить как дубликат
    @GetMapping("/home")
    public String home(Model model, HttpSession session) {
        return index(model, session);
    }

    // Каталог
    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false) String search,
                          Model model, HttpSession session) {
        List<Product> products;

        if (search != null && !search.trim().isEmpty()) {
            products = catalogService.searchProducts(search.trim());
            model.addAttribute("searchQuery", search.trim());
        } else {
            products = catalogService.getAllProducts();
        }

        // Получаем избранное из сессии
        Set<Long> favorites = getFavorites(session);

        // Помечаем избранные товары
        products.forEach(p -> p.setFavorite(favorites.contains(p.getId())));

        model.addAttribute("products", products);
        model.addAttribute("title", "Каталог военных товаров");
        model.addAttribute("cartItemsCount", getCartItemsCount(session));
        model.addAttribute("favoritesCount", favorites.size());

        // ДОБАВЛЕНО: передаем сам список favorites в модель
        model.addAttribute("favorites", favorites);

        return "catalog";
    }

    // Детали товара
    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model, HttpSession session) {
        Product product = catalogService.getProductById(id);
        if (product == null) {
            return "redirect:/catalog";
        }

        // Проверяем избранное
        Set<Long> favorites = getFavorites(session);
        product.setFavorite(favorites.contains(id));

        model.addAttribute("product", product);
        model.addAttribute("title", product.getName());
        model.addAttribute("cartItemsCount", getCartItemsCount(session));
        model.addAttribute("favoritesCount", favorites.size());

        // Передаем favorites для кнопок
        model.addAttribute("favorites", favorites);

        return "product-detail";
    }

    // Корзина
    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        String sessionId = cartService.getOrCreateSessionId(session);
        List<CartItem> cartItems = cartService.getCartItems(sessionId);
        BigDecimal totalPrice = cartService.getTotalPrice(sessionId);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("title", "Корзина");
        model.addAttribute("cartItemsCount", getCartItemsCount(session));
        model.addAttribute("favoritesCount", getFavoritesCount(session));
        return "cart";
    }

    // Добавить в корзину
    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Long id,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            HttpSession session, HttpServletRequest request) {
        String sessionId = cartService.getOrCreateSessionId(session);
        cartService.addToCart(sessionId, id, quantity);

        // Возвращаемся на предыдущую страницу
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/catalog");
    }

    // Удалить из корзины
    @PostMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable Long id,
                                 HttpSession session, HttpServletRequest request) {
        String sessionId = cartService.getOrCreateSessionId(session);
        cartService.removeFromCart(sessionId, id);

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/cart");
    }

    // Обновить количество
    @PostMapping("/cart/update/{id}")
    public String updateCartQuantity(@PathVariable Long id,
                                     @RequestParam Integer quantity,
                                     HttpSession session) {
        String sessionId = cartService.getOrCreateSessionId(session);
        cartService.updateQuantity(sessionId, id, quantity);
        return "redirect:/cart";
    }

    // Очистить корзину
    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session) {
        String sessionId = cartService.getOrCreateSessionId(session);
        cartService.clearCart(sessionId);
        return "redirect:/cart";
    }

    // ========== ИЗБРАННОЕ (все работает только в рамках сессии) ==========

    // Добавить в избранное
    @PostMapping("/favorites/add/{id}")
    public String addToFavorites(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        Set<Long> favorites = getFavorites(session);
        favorites.add(id);
        session.setAttribute("favorites", favorites);

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/catalog");
    }

    // Удалить из избранного
    @PostMapping("/favorites/remove/{id}")
    public String removeFromFavorites(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        Set<Long> favorites = getFavorites(session);
        if (favorites != null) {
            favorites.remove(id);
            session.setAttribute("favorites", favorites);
        }

        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/catalog");
    }

    // Переключить избранное (добавить/удалить)
    @PostMapping("/favorites/toggle/{id}")
    public String toggleFavorite(@PathVariable Long id,
                                 @RequestParam(required = false) String source,
                                 HttpSession session,
                                 HttpServletRequest request) {
        Set<Long> favorites = getFavorites(session);

        if (favorites.contains(id)) {
            favorites.remove(id);
        } else {
            favorites.add(id);
        }

        session.setAttribute("favorites", favorites);

        // Определяем куда вернуться
        String referer = request.getHeader("Referer");
        if (source != null && source.equals("favorites")) {
            return "redirect:/favorites";
        }
        return "redirect:" + (referer != null ? referer : "/catalog");
    }

    // Страница избранного
    @GetMapping("/favorites")
    public String favoritesPage(Model model, HttpSession session) {
        Set<Long> favorites = getFavorites(session);

        List<Product> allProducts = catalogService.getAllProducts();
        List<Product> favoriteProducts = allProducts.stream()
                .filter(p -> favorites.contains(p.getId()))
                .peek(p -> p.setFavorite(true))
                .collect(Collectors.toList());

        model.addAttribute("products", favoriteProducts);
        model.addAttribute("title", "Избранное");
        model.addAttribute("cartItemsCount", getCartItemsCount(session));
        model.addAttribute("favoritesCount", favorites.size());

        // Передаем favorites для кнопок
        model.addAttribute("favorites", favorites);

        if (favoriteProducts.isEmpty()) {
            model.addAttribute("emptyMessage", "У вас пока нет избранных товаров");
        }

        return "favorites";
    }

    // О нас
    @GetMapping("/about")
    public String about(Model model, HttpSession session) {
        model.addAttribute("title", "О нас");
        model.addAttribute("cartItemsCount", getCartItemsCount(session));
        model.addAttribute("favoritesCount", getFavoritesCount(session));
        return "about";
    }

    // Страница успешного заказа
    @GetMapping("/order-success")
    public String orderSuccess(Model model, HttpSession session) {
        model.addAttribute("title", "Заказ оформлен");
        model.addAttribute("cartItemsCount", getCartItemsCount(session));
        model.addAttribute("favoritesCount", getFavoritesCount(session));
        return "order-success";
    }

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ==========

    private Set<Long> getFavorites(HttpSession session) {
        Set<Long> favorites = (Set<Long>) session.getAttribute("favorites");
        if (favorites == null) {
            favorites = new HashSet<>();
            session.setAttribute("favorites", favorites);
        }
        return favorites;
    }

    private int getFavoritesCount(HttpSession session) {
        return getFavorites(session).size();
    }

    private int getCartItemsCount(HttpSession session) {
        String sessionId = cartService.getOrCreateSessionId(session);
        return cartService.getCartItemsCount(sessionId);
    }
}