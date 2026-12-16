package com.rajvastra.ecommerce.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final RoleBasedLoginSuccessHandler successHandler;

    public SecurityConfig(RoleBasedLoginSuccessHandler successHandler) {
        this.successHandler = successHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/shop/**", "/product/**", "/login", "/register", "/forgot-password", "/reset-password", "/403", "/swagger-ui/**", "/v3/api-docs/**", "/api-docs/**", "/css/**", "/js/**", "/images/**", "/uploads/**", "/actuator/health", "/api/v1/products", "/api/v1/products/*").permitAll()
                .requestMatchers("/admin/**", "/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/vendor/**", "/api/v1/vendors/**").hasRole("VENDOR")
                .requestMatchers("/customer/**", "/api/v1/customers/**", "/api/v1/addresses/**", "/api/v1/cart/**", "/api/v1/wishlist/**").hasRole("CUSTOMER")
                .requestMatchers("/api/v1/orders/**").authenticated()
                .requestMatchers("/api/v1/**").authenticated()
                .anyRequest().permitAll())
            .exceptionHandling(errors -> errors.accessDeniedPage("/403"))
            .formLogin(login -> login.loginPage("/login").successHandler(successHandler).permitAll())
            .httpBasic(basic -> {})
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/?logout=true").permitAll());
        return http.build();
    }

    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}