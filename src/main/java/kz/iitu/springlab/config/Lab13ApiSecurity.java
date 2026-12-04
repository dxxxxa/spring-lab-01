package kz.iitu.springlab.config;

import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class Lab13ApiSecurity {

    @Bean
    @Order(1)
    public SecurityFilterChain lab13ApiChain(
            HttpSecurity http) throws Exception {

        http.securityMatcher(
                "/api/reviews/**",
                "/actuator/caches",
                "/actuator/caches/**",
                "/actuator/metrics/**"
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,
                    "/api/reviews/books/**")
                    .hasAnyRole("USER", "ADMIN")
                .anyRequest().hasRole("ADMIN")
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
