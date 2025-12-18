package com.alcoholstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;

    // Spring автоматически найдет наш CustomUserDetailsService
    public SecurityConfig(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Публичные страницы
                        .requestMatchers("/", "/index", "/login-choice", "/register",
                                "/admin-login", "/visitor-login", "/perform-login",
                                "/logout", "/css/**", "/js/**", "/images/**").permitAll()

                        // Админские страницы
                        .requestMatchers("/admin/**", "/dashboard").hasRole("ADMIN")

                        // Страницы магазина (только для VISITOR)
                        .requestMatchers("/catalog", "/product/**", "/cart",
                                "/favorites", "/order-success", "/about").hasRole("VISITOR")

                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login-choice")
                        .loginProcessingUrl("/perform-login")
                        .successHandler(customSuccessHandler())
                        .failureUrl("/login-choice?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login-choice?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler customSuccessHandler() {
        return (request, response, authentication) -> {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean isVisitor = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_VISITOR"));

            System.out.println("=== УСПЕШНАЯ АВТОРИЗАЦИЯ ===");
            System.out.println("Пользователь: " + authentication.getName());
            System.out.println("Роли: " + authentication.getAuthorities());

            if (isAdmin) {
                System.out.println("Перенаправление на /admin/dashboard");
                response.sendRedirect("/admin/dashboard");
            } else if (isVisitor) {
                System.out.println("Перенаправление на /index");
                response.sendRedirect("/index");
            } else {
                System.out.println("Перенаправление на /login-choice");
                response.sendRedirect("/login-choice");
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}