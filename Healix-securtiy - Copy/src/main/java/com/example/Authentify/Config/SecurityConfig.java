package com.example.Authentify.Config;

import com.example.Authentify.Filter.JwtFilter;
import com.example.Authentify.Service.AppUserDetailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
@Slf4j
public class SecurityConfig {

    private final AppUserDetailService appUserDetailService;
    private final JwtFilter jwtFilter;

    @Autowired
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder(){
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security filter chain");

        http.cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    log.debug("Configuring authorization rules");
                    auth
                            // Public endpoints - no authentication required
                            .requestMatchers(
                                    "/healix/v1.0/login",
                                    "/healix/v1.0/register",
                                    "/healix/v1.0/patient/login",
                                    "/healix/v1.0/patient/register",
                                    "/healix/v1.0/doctor/login",
                                    "/healix/v1.0/doctor/register", // Add this if you have doctor registration
                                    "/healix/v1.0/admin/login",
                                    "/healix/v1.0/admin/register",
                                    "/healix/v1.0/reset-otp",
                                    "/healix/v1.0/send-reset-password",
                                    "/healix/v1.0/send-verify-OTP",
                                    "/healix/v1.0/verify-OTP",
                                    "/healix/v1.0/logout",
                                    // Legacy endpoints
                                    "/healix/v1.0/send-reset-otp",
                                    "/healix/v1.0/reset-password",
                                    "/healix/v1.0/reset-OTP",
                                    // Health check or static resources if any
                                    "/actuator/**",
                                    "/error"
                            )
                            .permitAll()

                            // Role-based access - USE hasRole() instead of hasAuthority()
                            // hasRole() automatically adds "ROLE_" prefix
                            .requestMatchers("/healix/v1.0/patient/**").hasRole("PATIENT")
                            .requestMatchers("/healix/v1.0/doctor/**").hasRole("DOCTOR")
                            .requestMatchers("/healix/v1.0/admin/**").hasRole("ADMIN")

                            // Other protected endpoints
                            .requestMatchers("/healix/v1.0/appointments/**").authenticated()
                            .requestMatchers("/healix/v1.0/is-authenticated").authenticated()

                            // All other requests require authentication
                            .anyRequest().authenticated();
                })
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .logout(AbstractHttpConfigurer::disable)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex.authenticationEntryPoint(customAuthenticationEntryPoint));

        log.info("Security filter chain configured successfully");
        return http.build();
    }

    @Bean
    public CorsFilter corsFilter(){
        return new CorsFilter(corsConfigurationSource());
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(){
        log.debug("Configuring CORS");
        CorsConfiguration config = new CorsConfiguration();

        // Allow multiple origins for development
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://localhost:3000",
                "http://127.0.0.1:5173",
                "http://127.0.0.1:3000"
        ));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*")); // Allow all headers
        config.setAllowCredentials(true);
        config.setMaxAge(3600L); // Cache preflight response for 1 hour

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        log.debug("CORS configuration completed");
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(){
        log.debug("Configuring authentication manager");
        DaoAuthenticationProvider dao = new DaoAuthenticationProvider();
        dao.setUserDetailsService(appUserDetailService);
        dao.setPasswordEncoder(bCryptPasswordEncoder());
        return new ProviderManager(dao);
    }
}