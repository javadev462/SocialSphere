package com.socialsphere.auth.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt cost factor: 12 (higher cost = slower hashing).
        // Higher value means BCrypt takes more time to hash the password.
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        // Define which frontend origin can access the backend.
        CorsConfiguration configuration = new CorsConfiguration();

        // Allow requests from the local React development server.
        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        // Allow required HTTP methods.
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        // Allow required request headers, including JWT Authorization.
        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        // Credentials are not required for our current Bearer-token setup.
        configuration.setAllowCredentials(false);

        // Apply this CORS configuration to all backend endpoints.
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                // Enable CORS using the configuration defined above.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Disable CSRF for this stateless REST API.
                .csrf(csrf -> csrf.disable())

                // Do not create HTTP sessions; authentication uses JWT.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Public registration and login endpoints.
                .authorizeHttpRequests(auth -> auth
                        // OPTIONS request browser CORS preflight ke liye hoti hai.
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**")
                        .permitAll()
                        .requestMatchers(
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/users"
                        ).permitAll()
                        .anyRequest().authenticated()
                )

                // Execute JWT filter before username/password authentication.
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}