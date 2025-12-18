package com.alcoholstore.repository;

import com.alcoholstore.model.User;
import com.alcoholstore.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Основные методы поиска
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    // Проверка существования
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    // Поиск по роли
    List<User> findByRole(Role role);

    // Поиск по части имени пользователя (регистронезависимый)
    List<User> findByUsernameContainingIgnoreCase(String username);

    // Поиск по части email (регистронезависимый)
    List<User> findByEmailContainingIgnoreCase(String email);

    // Поиск по роли и имени
    List<User> findByRoleAndUsernameContainingIgnoreCase(Role role, String username);

    // Поиск пользователей по диапазону дат создания
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findByCreatedAtBetween(@Param("startDate") java.time.LocalDateTime startDate,
                                      @Param("endDate") java.time.LocalDateTime endDate);

    // Получение пользователей с ролью ADMIN
    @Query("SELECT u FROM User u WHERE u.role = 'ADMIN' ORDER BY u.createdAt DESC")
    List<User> findAllAdmins();

    // Получение пользователей с ролью VISITOR
    @Query("SELECT u FROM User u WHERE u.role = 'VISITOR' ORDER BY u.createdAt DESC")
    List<User> findAllVisitors();

    // Подсчет всех пользователей
    @Query("SELECT COUNT(u) FROM User u")
    Long countAllUsers();

    // Подсчет по роли (общий метод)
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    Long countByRole(@Param("role") Role role);

    // Подсчет посетителей
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'VISITOR'")
    Long countVisitors();

    // Подсчет администраторов
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'ADMIN'")
    Long countAdmins();

    // Поиск по нескольким критериям
    @Query("SELECT u FROM User u WHERE " +
            "(:username IS NULL OR LOWER(u.username) LIKE LOWER(CONCAT('%', :username, '%'))) AND " +
            "(:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:role IS NULL OR u.role = :role)")
    List<User> searchUsers(@Param("username") String username,
                           @Param("email") String email,
                           @Param("role") Role role);

    // Получение последних зарегистрированных пользователей
    @Query("SELECT u FROM User u ORDER BY u.createdAt DESC LIMIT :limit")
    List<User> findRecentUsers(@Param("limit") int limit);

    // Проверка, есть ли администраторы в системе
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.role = 'ADMIN'")
    boolean hasAdmins();

    // Получение уникальных ролей пользователей
    @Query("SELECT DISTINCT u.role FROM User u")
    List<Role> findDistinctRoles();

    // Статистика по дням (сколько пользователей зарегистрировано в каждый день)
    @Query("SELECT DATE(u.createdAt), COUNT(u) FROM User u GROUP BY DATE(u.createdAt) ORDER BY DATE(u.createdAt) DESC")
    List<Object[]> getRegistrationStatistics();

    // Поиск пользователей, зарегистрированных сегодня
    @Query("SELECT u FROM User u WHERE DATE(u.createdAt) = CURRENT_DATE")
    List<User> findTodayRegisteredUsers();

    // Проверка, может ли пользователь быть удален (если не последний администратор)
    @Query("SELECT CASE WHEN (COUNT(u) > 1 AND u.role = 'ADMIN') OR u.role = 'VISITOR' THEN true ELSE false END " +
            "FROM User u WHERE u.id = :userId")
    boolean canUserBeDeleted(@Param("userId") Long userId);

    // Обновление роли пользователя
    @Query("UPDATE User u SET u.role = :role WHERE u.id = :userId")
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.transaction.annotation.Transactional
    int updateUserRole(@Param("userId") Long userId, @Param("role") Role role);

    // Получение пользователей с email, оканчивающимся на определенный домен
    @Query("SELECT u FROM User u WHERE u.email LIKE %:domain")
    List<User> findByEmailDomain(@Param("domain") String domain);

    // Поиск дубликатов по email (для админ-панели)
    @Query("SELECT u.email, COUNT(u) FROM User u GROUP BY u.email HAVING COUNT(u) > 1")
    List<Object[]> findDuplicateEmails();

    // Получение топ самых активных пользователей (по количеству заказов, если будет такая функциональность)
    @Query(value = "SELECT u.* FROM users u " +
            "LEFT JOIN orders o ON u.id = o.user_id " +
            "GROUP BY u.id " +
            "ORDER BY COUNT(o.id) DESC " +
            "LIMIT :limit", nativeQuery = true)
    List<User> findMostActiveUsers(@Param("limit") int limit);
}