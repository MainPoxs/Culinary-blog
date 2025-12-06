package com.example.CulinaryBlog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    //Настройка безопасности
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        /* Разрешить неавторизованный доступ к страницам входа в систему
                        и общедоступным страницам */
                        .requestMatchers("/", "/index", "/login", "/registration",
                                "/recipes/**", "/image/**", "/uploads/**",
                                "/styles/**").permitAll()
                        //Ограничить доступ к /adminpage только для роли АДМИНИСТРАТОРА
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        //Разрешить доступ для ролей ПОЛЬЗОВАТЕЛЯ и АДМИНИСТРАТОРА
                        .requestMatchers("/blogpage").hasAnyRole("USER", "ADMIN")
                        //Все остальные запросы требуют проверки подлинности
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        //Страница входа в систему
                        .loginPage("/login")
                        /*Перенаправление на страницу "userpage" после успешного
                         входа в систему*/
                        .defaultSuccessUrl("/index", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                //Разрешить всем выйти из системы
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")//перенаправить после выхода
                        .invalidateHttpSession(true) //удалить сессию
                        //удалить cookie сессии
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );
        return http.build();
    }
}
