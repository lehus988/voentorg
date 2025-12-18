package com.alcoholstore.config;

import com.alcoholstore.model.User;
import com.alcoholstore.model.Role;
import com.alcoholstore.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Создаем тестового администратора (если нет)
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@mail.com");
            admin.setPassword(passwordEncoder.encode("AdminSecurePass123!"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("✅ Создан тестовый администратор:");
            System.out.println("   Логин: admin");
            System.out.println("   Пароль: AdminSecurePass123!");
            System.out.println("   Зашифрованный пароль: " + admin.getPassword());
        }

        // Создаем тестового посетителя (если нет)
        if (!userRepository.existsByUsername("user")) {
            User visitor = new User();
            visitor.setUsername("user");
            visitor.setEmail("user@mail.com");
            visitor.setPassword(passwordEncoder.encode("user123"));
            visitor.setRole(Role.VISITOR);
            userRepository.save(visitor);
            System.out.println("✅ Создан тестовый посетитель:");
            System.out.println("   Логин: user");
            System.out.println("   Пароль: user123");
            System.out.println("   Зашифрованный пароль: " + visitor.getPassword());
        }

        // Еще один тестовый пользователь
        if (!userRepository.existsByUsername("test")) {
            User testUser = new User();
            testUser.setUsername("test");
            testUser.setEmail("test@mail.com");
            testUser.setPassword(passwordEncoder.encode("test123"));
            testUser.setRole(Role.VISITOR);
            userRepository.save(testUser);
            System.out.println("✅ Создан тестовый пользователь:");
            System.out.println("   Логин: test");
            System.out.println("   Пароль: test123");
        }

        System.out.println("📊 Всего пользователей в БД: " + userRepository.count());

        // Проверяем пароли
        System.out.println("\n🔑 Тестирование паролей:");
        testPassword("AdminSecurePass123!");
        testPassword("user123");
        testPassword("test123");
    }

    private void testPassword(String rawPassword) {
        String encoded = passwordEncoder.encode(rawPassword);
        boolean matches = passwordEncoder.matches(rawPassword, encoded);
        System.out.println("   Пароль: " + rawPassword +
                " -> Зашифрованный: " + encoded.substring(0, 30) + "..." +
                " -> Совпадает: " + matches);
    }
}