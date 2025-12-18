package com.alcoholstore.service;

import com.alcoholstore.model.Category;
import com.alcoholstore.model.Product;
import com.alcoholstore.repository.CategoryRepository;
import com.alcoholstore.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CatalogService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @PostConstruct
    @Transactional
    public void initTestData() {
        try {
            // Проверяем, есть ли уже товары
            if (productRepository.count() == 0) {
                System.out.println("🎖️ Начинаем заполнение военными товарами...");

                // Создаем категории для военторга
                Category uniform = categoryRepository.findByName("Военная форма")
                        .orElseGet(() -> {
                            Category cat = new Category();
                            cat.setName("Военная форма");
                            cat.setDescription("Полевая и парадная форма разных родов войск");
                            return categoryRepository.save(cat);
                        });

                Category footwear = categoryRepository.findByName("Обувь")
                        .orElseGet(() -> {
                            Category cat = new Category();
                            cat.setName("Обувь");
                            cat.setDescription("Берцы, ботинки, сапоги для военных");
                            return categoryRepository.save(cat);
                        });

                Category equipment = categoryRepository.findByName("Снаряжение")
                        .orElseGet(() -> {
                            Category cat = new Category();
                            cat.setName("Снаряжение");
                            cat.setDescription("Рюкзаки, разгрузки, бронежилеты");
                            return categoryRepository.save(cat);
                        });

                Category accessories = categoryRepository.findByName("Аксессуары")
                        .orElseGet(() -> {
                            Category cat = new Category();
                            cat.setName("Аксессуары");
                            cat.setDescription("Фляги, ножи, часы, кобуры");
                            return categoryRepository.save(cat);
                        });

                Category protection = categoryRepository.findByName("Средства защиты")
                        .orElseGet(() -> {
                            Category cat = new Category();
                            cat.setName("Средства защиты");
                            cat.setDescription("Шлемы, очки, перчатки, средства химзащиты");
                            return categoryRepository.save(cat);
                        });

                // ===== ВОЕННАЯ ФОРМА =====
                createMilitaryProduct("Полевая форма 'Камуфляж'",
                        "Летняя полевая форма камуфляжной расцветки. Износостойкая ткань, удобный покрой.",
                        new BigDecimal("2999.99"),
                        "M", "Камуфляж", "Хлопок 65%, Полиэстер 35%",
                        1200, "Россия", 50, uniform,
                        "/images/products/letopole.jpg");

                createMilitaryProduct("Парадная форма офицерская",
                        "Парадная форма офицерского состава. Качественные материалы, официальный вид.",
                        new BigDecimal("5999.99"),
                        "L", "Черный", "Шерсть 70%, Полиэстер 30%",
                        1800, "Россия", 25, uniform,
                        "/images/products/summerparadoficer.jpg");

                createMilitaryProduct("Зимний комплект формы",
                        "Теплый зимний комплект с утеплителем. Для службы в холодных регионах.",
                        new BigDecimal("4500.00"),
                        "XL", "Серый", "Нейлон с мембраной, синтепон",
                        2500, "Россия", 30, uniform,
                        "/images/products/zimaform.jpg");

                // ===== ОБУВЬ =====
                createMilitaryProduct("Берцы 'Комбат'",
                        "Высокие армейские берцы черные. Усиленная подошва, водоотталкивающая пропитка.",
                        new BigDecimal("4599.99"),
                        "42", "Черный", "Натуральная кожа, резиновая подошва",
                        1200, "Россия", 30, footwear,
                        "/images/products/berccombat.jpg");

                createMilitaryProduct("Ботинки тактические",
                        "Тактические ботинки с защитой мыска. Удобные для длительных переходов.",
                        new BigDecimal("3899.99"),
                        "44", "Коричневый", "Кожа Cordura, полиуретановая подошва",
                        1100, "США", 40, footwear,
                        "/images/products/bottakt.jpg");

                createMilitaryProduct("Сапоги резиновые армейские",
                        "Высокие резиновые сапоги для службы в болотистой местности.",
                        new BigDecimal("2499.99"),
                        "43", "Черный", "Резина EVA, текстильная подкладка",
                        900, "Россия", 55, footwear,
                        "/images/products/sapogarm.jpg");

                // ===== СНАРЯЖЕНИЕ =====
                createMilitaryProduct("Тактический рюкзак 30л",
                        "30-литровый тактический рюкзак MOLLE. Множество карманов, система креплений.",
                        new BigDecimal("3899.99"),
                        "Универсальный", "Черный", "Нейлон 1000D, водоотталкивающая пропитка",
                        800, "Китай", 25, equipment,
                        "/images/products/ruksak30l.jpg");

                createMilitaryProduct("Разгрузочный жилет",
                        "Тактическая разгрузка с подсумками. Распределение веса, быстрый доступ к снаряжению.",
                        new BigDecimal("5499.99"),
                        "L", "OD Green", "Кордура 500D, пластиковые фастексы",
                        2500, "США", 15, equipment,
                        "/images/products/razgruz.jpg");

                createMilitaryProduct("Бронежилет 4 класс",
                        "Бронежилет 4 класса защиты. Керамические плиты, легкий и прочный.",
                        new BigDecimal("15999.99"),
                        "M", "Черный", "Кевлар, керамические плиты, нейлон",
                        4500, "Россия", 10, equipment,
                        "/images/products/bron4k.jpg");

                createMilitaryProduct("Спальный мешок армейский",
                        "Трехсезонный спальный мешок. Компактный, теплый до -15°C.",
                        new BigDecimal("3299.99"),
                        "Один размер", "Камуфляж", "Наполнитель холлофайбер, нейлон",
                        2000, "Китай", 35, equipment,
                        "/images/products/spalnik.jpg");

                // ===== АКСЕССУАРЫ =====
                createMilitaryProduct("Армейская фляга с чехлом",
                        "Алюминиевая фляга 1 литр с войлочным чехлом. Сохраняет температуру напитка.",
                        new BigDecimal("1299.99"),
                        "1л", "Серебристый", "Алюминий, войлок",
                        300, "Россия", 100, accessories,
                        "/images/products/flaga.jpg");

                createMilitaryProduct("Тактический нож 'Вымпел'",
                        "Боевой нож с фиксированным клинком. Нержавеющая сталь, прочная рукоять.",
                        new BigDecimal("2499.99"),
                        "28см", "Черный", "Сталь 440C, микрокарта, нейлоновые ножны",
                        400, "Россия", 35, accessories,
                        "/images/products/vimpel.jpg");

                createMilitaryProduct("Армейские часы с компасом",
                        "Водонепроницаемые часы (10 ATM) с компасом и подсветкой. Ударопрочные.",
                        new BigDecimal("3499.99"),
                        "Стандарт", "Черный", "Нержавеющая сталь, минеральное стекло",
                        150, "Швейцария", 50, accessories,
                        "/images/products/chasikompas.jpg");

                createMilitaryProduct("Кобура тактическая на бедро",
                        "Кобура для пистолета на бедро. Быстрое извлечение, регулируемые ремни.",
                        new BigDecimal("1899.99"),
                        "Универсальная", "Черный", "Полимер, нейлоновые ремни",
                        250, "США", 45, accessories,
                        "/images/products/koburabedro.jpg");

                // ===== СРЕДСТВА ЗАЩИТЫ =====
                createMilitaryProduct("Шлем баллистический PASGT",
                        "Баллистический шлем с креплениями для фонаря и средств связи.",
                        new BigDecimal("12999.99"),
                        "L", "Зеленый", "Кевлар, нейлоновый подшлемник",
                        1500, "Россия", 20, protection,
                        "/images/products/PASGT.jpg");

                createMilitaryProduct("Защитные очки тактические",
                        "Тактические очки с защитой от УФ и ударов. Сменные линзы.",
                        new BigDecimal("1499.99"),
                        "Универсальные", "Прозрачный/Желтый", "Поликарбонат, силикон",
                        100, "США", 60, protection,
                        "/images/products/ochkitakt.jpg");

                createMilitaryProduct("Тактические перчатки с защитой",
                        "Перчатки с защитой костяшек пальцев. Износостойкие, тактильное покрытие.",
                        new BigDecimal("999.99"),
                        "M", "Черный", "Кожа, нейлон, пластиковые вставки",
                        120, "Китай", 75, protection,
                        "/images/products/perchi.jpg");

                createMilitaryProduct("Респиратор фильтрующий",
                        "Фильтрующий респиратор для защиты органов дыхания. Сменные фильтры.",
                        new BigDecimal("2299.99"),
                        "Универсальный", "Белый", "Полипропилен, угольный фильтр",
                        350, "Россия", 40, protection,
                        "/images/products/respirator.jpg");

                System.out.println("✅ Военные товары созданы! Всего: " + productRepository.count() + " позиций");
            } else {
                System.out.println("ℹ️ Товары уже существуют. В наличии: " + productRepository.count() + " позиций");
            }
        } catch (Exception e) {
            System.err.println("❌ Ошибка при создании товаров: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // НОВЫЙ метод для создания военных товаров
    private void createMilitaryProduct(String name, String description, BigDecimal price,
                                       String size, String color, String material,
                                       Integer weightG, String manufacturer,
                                       int inStock, Category category, String imageUrl) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setSize(size);
        product.setColor(color);
        product.setMaterial(material);
        product.setWeightG(weightG);
        product.setManufacturer(manufacturer);
        product.setInStock(inStock);
        product.setCategory(category);
        product.setImageUrl(imageUrl);

        productRepository.save(product);
    }

    // Старый метод для совместимости (если где-то используется)
    private void createProduct(String name, String description, BigDecimal price,
                               double alcoholContent, String countryOfOrigin, int volumeMl,
                               int inStock, Category category, String imageUrl) {
        // Конвертация старых параметров в новые
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);

        // Конвертируем алкогольные параметры в военные
        product.setSize(String.valueOf(volumeMl) + "мл");
        product.setColor("Стандартный");
        product.setMaterial("Специальный");
        product.setWeightG((int)(alcoholContent * 100)); // Примерная конвертация
        product.setManufacturer(countryOfOrigin);

        product.setInStock(inStock);
        product.setCategory(category);
        product.setImageUrl(imageUrl);

        productRepository.save(product);
    }

    // ===== ОСНОВНЫЕ МЕТОДЫ =====
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public List<Product> searchProducts(String query) {
        return productRepository.findByNameContainingIgnoreCase(query);
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }
}