package com.librorabookstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/css/**", "/js/**", "/images/**", "/static/**").permitAll()
                        .requestMatchers("/auth/login", "/auth/register", "/books", "/feedback/submit", "/promotions/active").permitAll()
                        .requestMatchers("/api/**", "/payments/api/**", "/test/**").permitAll()
                        .requestMatchers("/admin/**", "/admins", "/customers", "/admin/orders", "/admin/feedback", "/promotions").hasAnyRole("ADMIN", "SUPER_ADMIN", "MANAGER")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")       // your custom login URL
                        .loginProcessingUrl("/auth/login") // where the form POSTs to (Spring handles this by default)
                        .defaultSuccessUrl("/auth/dashboard", true) // redirect after successful login
                        .failureUrl("/auth/login?error=true") // redirect on failure
                        .permitAll()
                )
                .httpBasic(httpBasic -> httpBasic.disable()) // Disable HTTP Basic for REST APIs
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout=true")
                        .permitAll()
                )
                .csrf(csrf -> csrf.disable()) // ⚠️ Only disable CSRF if you have a good reason (e.g., testing). Re-enable in production if using sessions.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }
}
