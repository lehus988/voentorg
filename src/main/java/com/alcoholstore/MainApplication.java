package com.alcoholstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MainApplication {

    @Autowired
    private Environment env;

    public static void main(String[] args) {
        SpringApplication.run(MainApplication.class, args);
    }

    @Bean
    public CommandLineRunner checkProperties() {
        return args -> {
            System.out.println("🔍 Проверка настроек...");

            // Проверяем, загружены ли свойства
            String dbUrl = env.getProperty("spring.datasource.url");
            String dbUser = env.getProperty("spring.datasource.username");

            System.out.println("URL БД: " + (dbUrl != null ? dbUrl : "НЕ НАЙДЕН"));
            System.out.println("Пользователь: " + (dbUser != null ? dbUser : "НЕ НАЙДЕН"));

            if (dbUrl == null) {
                System.err.println("❌ Файл application.properties не загружен!");
                System.err.println("Проверьте путь: src/main/resources/application.properties");
            } else {
                System.out.println("✅ Настройки загружены успешно!");
            }
        };
    }
}