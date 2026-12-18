package com.pharmacaconnect.config;

import java.util.List;
import com.pharmacaconnect.security.SessionAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {
    private final SessionAuthenticationFilter sessionAuthenticationFilter;

    public SecurityConfig(SessionAuthenticationFilter sessionAuthenticationFilter) {
        this.sessionAuthenticationFilter = sessionAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/v1/health").permitAll()
                .requestMatchers(
                    "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml",
                    "/swagger-ui/**", "/swagger-ui.html"
                ).permitAll()
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMINISTRATOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/listings/mine").hasRole("WHOLESALER")
                .requestMatchers(HttpMethod.GET, "/api/v1/listings", "/api/v1/listings/*").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/listings").hasRole("WHOLESALER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/listings/**").hasRole("WHOLESALER")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/listings/**").hasRole("WHOLESALER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/listings/**").hasRole("WHOLESALER")
                .requestMatchers(HttpMethod.POST, "/api/v1/orders").hasRole("PHARMACY_OWNER")
                .requestMatchers(HttpMethod.GET, "/api/v1/orders/mine").hasAnyRole("PHARMACY_OWNER", "WHOLESALER")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/status").hasRole("WHOLESALER")
                .requestMatchers(HttpMethod.PATCH, "/api/v1/orders/*/cancel").hasRole("PHARMACY_OWNER")
                .requestMatchers(HttpMethod.GET, "/api/v1/users/me").permitAll()
                .requestMatchers("/api/v1/users/**").authenticated()
                .anyRequest().denyAll()
            )
            .addFilterBefore(sessionAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of(
            "http://localhost:5173",
            "http://127.0.0.1:5173"
        ));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Origin", "Content-Type", "Accept", "Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}
