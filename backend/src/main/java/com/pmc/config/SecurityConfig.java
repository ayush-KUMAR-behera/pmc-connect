
package com.pmc.config;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import tools.jackson.databind.ObjectMapper;
import org.springframework.security.config.http.SessionCreationPolicy;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            ObjectMapper objectMapper) throws Exception {

    	http
        .csrf(AbstractHttpConfigurer::disable)

        .sessionManagement(session -> session
            .sessionCreationPolicy(
                SessionCreationPolicy.STATELESS))

.authorizeHttpRequests(auth -> auth
    // Anyone can register
    .requestMatchers(
        org.springframework.http.HttpMethod.POST,
        "/api/v1/auth/register"
    ).permitAll()

    // Only admins can approve or reject teachers
    .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")

    // Only teachers can create class reports
    .requestMatchers(
        HttpMethod.POST,
        "/api/v1/class-reports"
    ).hasRole("TEACHER")
    .requestMatchers(
            HttpMethod.GET,
            "/api/v1/class-reports/my-reports"
    ).hasRole("TEACHER")
 // Only admins can view/search class reports
    .requestMatchers(
        HttpMethod.GET,
        "/api/v1/class-reports"
    ).hasRole("ADMIN")
 // Only teachers can update class reports
    .requestMatchers(
            HttpMethod.PATCH,
            "/api/v1/class-reports/*"
    ).hasRole("TEACHER")
 // Teacher personal workspace
    .requestMatchers("/api/v1/teachers/**")
    .hasRole("TEACHER")
    // All other endpoints require authentication
    .anyRequest().authenticated()
)



          .httpBasic(Customizer.withDefaults())
            .formLogin(AbstractHttpConfigurer::disable)
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, exception) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                    objectMapper.writeValue(response.getOutputStream(), Map.of(
                        "timestamp", LocalDateTime.now().toString(),
                        "status", 401,
                        "error", "Unauthorized",
                        "message", "Authentication required or credentials are invalid",
                        "path", request.getRequestURI()
                    ));
                })
                .accessDeniedHandler((request, response, exception) -> {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);

                    objectMapper.writeValue(response.getOutputStream(), Map.of(
                        "timestamp", LocalDateTime.now().toString(),
                        "status", 403,
                        "error", "Forbidden",
                        "message", "You do not have permission to access this resource",
                        "path", request.getRequestURI()
                    ));
                })
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
