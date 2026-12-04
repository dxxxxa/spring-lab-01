
package kz.iitu.springlab.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            UserDetailsService userDetailsService,
            PersistentTokenRepository tokenRepository)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/index.html", "/login",
                    "/css/**", "/js/**", "/error"
                ).permitAll()

                .requestMatchers("/admin", "/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.GET,
                    "/books/new",
                    "/books/*/edit"
                ).hasRole("ADMIN")

                .requestMatchers(HttpMethod.GET, "/books/**")
                    .hasAnyRole("USER", "ADMIN")

                .requestMatchers("/books/**")
                    .hasRole("ADMIN")

                .anyRequest().denyAll()
            )

            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", false)
                .permitAll()
            )

            .rememberMe(remember -> remember
                .tokenRepository(tokenRepository)
                .userDetailsService(userDetailsService)
                .tokenValiditySeconds(604800)
                .key("lab10-remember-me-demo-key")
            )

            .logout(logout -> logout
                .logoutSuccessUrl("/?logout")
            );

        return http.build();
    }

    @Bean
    PersistentTokenRepository persistentTokenRepository(
            DataSource dataSource) {

        JdbcTokenRepositoryImpl repository =
                new JdbcTokenRepositoryImpl();

        repository.setDataSource(dataSource);
        return repository;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
