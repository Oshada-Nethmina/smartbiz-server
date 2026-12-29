package com.smartbiz.smartbiz_backend.config;

import com.smartbiz.smartbiz_backend.enums.UserRole;
import com.smartbiz.smartbiz_backend.security.CustomUserDetailsService;
import com.smartbiz.smartbiz_backend.security.JwtAuthFilter;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ADMIN = UserRole.ADMIN.name();
    private static final String OWNER = UserRole.OWNER.name();

    private final JwtAuthFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    // Frontend addresses allowed to call the API, separated by commas
    @Value("${app.cors.allowed-origins:http://localhost:5173}")
    private List<String> allowedOrigins;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Missing or expired token -> 401, so the frontend can send the user back to login
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(auth -> auth
                                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                .requestMatchers("/api/v1/auth/**", "/v1/auth/**").permitAll()

                                // Everyone logged in can view plans
                                .requestMatchers(HttpMethod.GET, "/api/v1/subscription-plans/**")
                                .hasAnyRole(OWNER, ADMIN)

                                // Only admins can modify plans
                                .requestMatchers(HttpMethod.POST, "/api/v1/subscription-plans/**")
                                .hasRole(ADMIN)

                                .requestMatchers(HttpMethod.PUT, "/api/v1/subscription-plans/**")
                                .hasRole(ADMIN)

                                .requestMatchers(HttpMethod.PATCH, "/api/v1/subscription-plans/**")
                                .hasRole(ADMIN)

                                .requestMatchers(HttpMethod.DELETE, "/api/v1/subscription-plans/**")
                                .hasRole(ADMIN)

                                .requestMatchers("/api/v1/subscriptions/getAll", "/api/v1/subscriptions/statistics")
                                .hasRole(ADMIN)

                                .requestMatchers("/api/v1/subscriptions/**")
                                .hasAnyRole(OWNER, ADMIN)

                                // Admin-only listings
                                .requestMatchers("/api/v1/users/getAll")
                                .hasRole(ADMIN)

                                // Users
                                .requestMatchers("/api/v1/users/**")
                                .hasAnyRole(OWNER, ADMIN)

                                .requestMatchers("/api/v1/admin/**").hasRole(ADMIN)
                                .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public DaoAuthenticationProvider authProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
