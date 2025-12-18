package com.alcoholstore.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    // === ИЗМЕНЕНО: Вместо алкогольных полей - поля для военных товаров ===

    @Column(name = "size")
    private String size; // Размер: S, M, L, XL, 42, 44, 46 и т.д.

    @Column(name = "color")
    private String color; // Цвет

    @Column(name = "material")
    private String material; // Материал

    @Column(name = "weight_g")
    private Integer weightG; // Вес в граммах

    @Column(name = "manufacturer")
    private String manufacturer; // Производитель

    @Column(name = "in_stock")
    private Integer inStock = 0;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_category"))
    private Category category;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Transient
    private boolean favorite = false;

    // Конструктор по умолчанию (БЕЗ ПАРАМЕТРОВ) - ОБЯЗАТЕЛЬНО для JPA
    public Product() {
    }

    // Конструктор с параметрами для военных товаров
    public Product(String name, String description, BigDecimal price,
                   String size, String color, String material,
                   Integer weightG, String manufacturer) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.size = size;
        this.color = color;
        this.material = material;
        this.weightG = weightG;
        this.manufacturer = manufacturer;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ========== ГЕТТЕРЫ И СЕТТЕРЫ ==========

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    // === Новые геттеры и сеттеры для военных товаров ===

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public Integer getWeightG() {
        return weightG;
    }

    public void setWeightG(Integer weightG) {
        this.weightG = weightG;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public Integer getInStock() {
        return inStock;
    }

    public void setInStock(Integer inStock) {
        this.inStock = inStock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    // === УДАЛЕНО: Старые методы для алкоголя ===
    // public String getCountryOfOrigin() { ... }
    // public void setCountryOfOrigin(String countryOfOrigin) { ... }
    // public Double getAlcoholContent() { ... }
    // public void setAlcoholContent(Double alcoholContent) { ... }
    // public Integer getVolumeMl() { ... }
    // public void setVolumeMl(Integer volumeMl) { ... }

    // Дополнительные полезные методы
    public String getFormattedPrice() {
        return price != null ? price + " руб." : "Цена не указана";
    }

    public String getFormattedWeight() {
        if (weightG == null) return "Вес не указан";
        if (weightG >= 1000) {
            return (weightG / 1000.0) + " кг";
        }
        return weightG + " г";
    }

    public boolean isAvailable() {
        return inStock != null && inStock > 0;
    }

    // Метод для совместимости со старым кодом (если где-то используется)
    public void setCountry(String country) {
        // Игнорируем, т.к. поле удалено
        // Можно сохранять в manufacturer или игнорировать
        if (manufacturer == null) {
            manufacturer = country;
        }
    }

    // Для совместимости с CatalogService (пока не обновили)
    public void setAlcoholContent(Double alcoholContent) {
        // Игнорируем или конвертируем в weightG для примерного веса
        if (alcoholContent != null && weightG == null) {
            this.weightG = alcoholContent.intValue() * 100;
        }
    }

    public void setCountryOfOrigin(String countryOfOrigin) {
        // Сохраняем как manufacturer
        this.manufacturer = countryOfOrigin;
    }

    public void setVolumeMl(Integer volumeMl) {
        // Конвертируем в weightG для примерного веса
        if (volumeMl != null && weightG == null) {
            this.weightG = volumeMl * 3; // Примерный коэффициент
        }
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", size='" + size + '\'' +
                ", inStock=" + inStock +
                '}';
    }
}