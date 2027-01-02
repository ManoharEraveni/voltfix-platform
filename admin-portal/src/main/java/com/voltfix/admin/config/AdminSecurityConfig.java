package com.voltfix.admin.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class AdminSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler roleRedirectHandler() {
        return (request, response, authentication) -> {
            var authorities = authentication.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .toList();
            if (authorities.contains("ROLE_ADMIN")) {
                response.sendRedirect("/#/dashboard");
            } else if (authorities.contains("ROLE_HUB_MANAGER")) {
                response.sendRedirect("/#/hub");
            } else if (authorities.contains("ROLE_PETROL_BUNK_MEMBER")) {
                response.sendRedirect("/#/petrol-jobs");
            } else {
                response.sendRedirect("/#/mechanic");
            }
        };
    }

    @Bean
    public SecurityFilterChain adminSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/index.html", "/assets/**", "/css/**", "/js/**", "/api/v1/csrf", "/api/v1/session",
                                "/api/v1/auth/password/forgot", "/api/v1/auth/password/reset").permitAll()
                        .requestMatchers("/api/v1/admin/mechanics", "/api/v1/admin/mechanics/**").denyAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/hub/**").hasAnyRole("HUB_MANAGER", "ADMIN")
                        .requestMatchers("/api/v1/mechanic/**").hasAnyRole("MECHANIC", "ADMIN")
                        .requestMatchers("/api/v1/petrol/**").hasAnyRole("PETROL_BUNK_MEMBER", "ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/hub/**").hasAnyRole("HUB_MANAGER", "ADMIN")
                        .requestMatchers("/mechanic/**").hasAnyRole("MECHANIC", "HUB_MANAGER", "ADMIN")
                        .requestMatchers("/booking/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(roleRedirectHandler())
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                );

        return http.build();
    }
}
