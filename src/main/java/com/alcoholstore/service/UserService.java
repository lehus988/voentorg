package com.alcoholstore.service;

import com.alcoholstore.model.User;
import com.alcoholstore.model.Role;
import com.alcoholstore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Регистрация пользователя (и посетителя, и администратора)
    public User registerUser(String username, String email, String password, Role role) {
        // Проверка уникальности имени пользователя
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Имя пользователя '" + username + "' уже занято");
        }

        // Проверка уникальности email
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email '" + email + "' уже используется");
        }

        // Создание нового пользователя
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password)); // ВАЖНО: шифруем пароль!
        user.setRole(role);

        User savedUser = userRepository.save(user);

        // Логирование для отладки
        System.out.println("✅ Зарегистрирован пользователь: " + username +
                " (роль: " + role + ", пароль зашифрован: " +
                savedUser.getPassword().substring(0, 30) + "...)");

        return savedUser;
    }

    // Регистрация посетителя (удобный метод)
    public User registerVisitor(String username, String email, String password) {
        return registerUser(username, email, password, Role.VISITOR);
    }

    // Регистрация администратора (удобный метод)
    public User registerAdmin(String username, String email, String password) {
        return registerUser(username, email, password, Role.ADMIN);
    }

    // Проверка существования пользователя
    public boolean userExists(String username) {
        return userRepository.existsByUsername(username);
    }

    // Проверка пароля (для администратора из формы)
    public boolean checkAdminPassword(String inputPassword, String storedPasswordHash) {
        return passwordEncoder.matches(inputPassword, storedPasswordHash);
    }

    // Получение пользователя по имени
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден: " + username));
    }

    // Получение всех пользователей
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Получение пользователей по роли
    public List<User> getUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }

    // Количество всех пользователей
    public long getTotalUsers() {
        return userRepository.count();
    }

    // Количество посетителей
    public long getVisitorCount() {
        return userRepository.findByRole(Role.VISITOR).size();
    }

    // Количество администраторов
    public long getAdminCount() {
        return userRepository.findByRole(Role.ADMIN).size();
    }

    // Обновление пароля пользователя
    public User updatePassword(String username, String newPassword) {
        User user = getUserByUsername(username);
        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    // Удаление пользователя
    public void deleteUser(String username) {
        User user = getUserByUsername(username);
        userRepository.delete(user);
    }

    // Поиск пользователей по email
    public List<User> searchUsersByEmail(String email) {
        return userRepository.findByEmailContainingIgnoreCase(email);
    }

    // Проверка пароля для входа (используется Spring Security)
    public boolean verifyPassword(String username, String rawPassword) {
        User user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return false;
        }

        boolean matches = passwordEncoder.matches(rawPassword, user.getPassword());

        // Логирование для отладки
        if (!matches) {
            System.out.println("❌ Неверный пароль для пользователя: " + username);
            System.out.println("   Введенный пароль: " + rawPassword);
            System.out.println("   Хэш в БД: " + user.getPassword());
            System.out.println("   Совпадение: " + matches);
        }

        return matches;
    }

    // Создание тестовых пользователей (для инициализации)
    public void createTestUsers() {
        // Тестовый администратор
        if (!userRepository.existsByUsername("admin")) {
            registerAdmin("admin", "admin@mail.com", "AdminSecurePass123!");
            System.out.println("✅ Создан тестовый администратор: admin / AdminSecurePass123!");
        }

        // Тестовый посетитель 1
        if (!userRepository.existsByUsername("user")) {
            registerVisitor("user", "user@mail.com", "user123");
            System.out.println("✅ Создан тестовый посетитель: user / user123");
        }

        // Тестовый посетитель 2
        if (!userRepository.existsByUsername("test")) {
            registerVisitor("test", "test@mail.com", "test123");
            System.out.println("✅ Создан тестовый посетитель: test / test123");
        }

        System.out.println("📊 Инициализация завершена. Всего пользователей: " + getTotalUsers());
    }

    // Получение статистики
    public String getStatistics() {
        long total = getTotalUsers();
        long visitors = getVisitorCount();
        long admins = getAdminCount();

        return String.format("Всего: %d, Посетителей: %d, Администраторов: %d",
                total, visitors, admins);
    }

    // Проверка роли пользователя
    public boolean hasRole(String username, Role role) {
        User user = userRepository.findByUsername(username).orElse(null);
        return user != null && user.getRole() == role;
    }
}