package com.insurance.insuranceapp.config;

import com.insurance.insuranceapp.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Spring Security Configuration for Insurance Ease Portal.
 * Enforces secure password hashing via BCrypt and restricts access
 * to non-authenticated users across defined secure routes.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * BCryptPasswordEncoder bean for strong, secure password hashing.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Filter that checks the HTTP session for authenticated user state
     * and sets Spring Security's SecurityContext accordingly.
     */
    @Bean
    public OncePerRequestFilter sessionAuthenticationFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain filterChain) throws ServletException, IOException {
                HttpSession session = request.getSession(false);
                if (session != null && session.getAttribute(AuthService.SESSION_USER_ID) != null) {
                    if (SecurityContextHolder.getContext().getAuthentication() == null) {
                        String email = (String) session.getAttribute(AuthService.SESSION_USER_EMAIL);
                        if (email != null) {
                            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                            );
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        }
                    }
                }
                filterChain.doFilter(request, response);
            }
        };
    }

    /**
     * Security filter chain defining public and protected routes,
     * session management, security headers, and authentication entry point.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // RESTful APIs with session/token authentication
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .maximumSessions(2)
            )
            .headers(headers -> headers
                .contentTypeOptions(contentType -> {})
                .frameOptions(frame -> frame.sameOrigin())
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
            )
            .authorizeHttpRequests(auth -> auth
                // 1. Static web assets & resources (Public)
                .requestMatchers(
                    "/",
                    "/*.css",
                    "/*.js",
                    "/*.ico",
                    "/*.png",
                    "/*.jpg",
                    "/*.jpeg",
                    "/*.svg",
                    "/*.webp",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/error"
                ).permitAll()

                // 2. Public Authentication Pages & Flow
                .requestMatchers(
                    "/login.html",
                    "/signup.html",
                    "/verify-email.html",
                    "/forgot-password.html",
                    "/reset-password.html"
                ).permitAll()

                // 3. Public Authentication & Registration Endpoints
                .requestMatchers(
                    "/api/auth/signup",
                    "/api/auth/login",
                    "/api/auth/verify-email",
                    "/api/auth/resend-verification",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password",
                    "/users/signup",
                    "/users/register",
                    "/users/login"
                ).permitAll()

                // 4. Defined Secure Portal Pages (Authenticated only)
                .requestMatchers(
                    "/dashboard.html",
                    "/change-password.html"
                ).authenticated()

                // 5. Defined Secure API Endpoints (Authenticated only)
                .requestMatchers(
                    "/api/auth/me",
                    "/api/auth/logout",
                    "/api/auth/change-password",
                    "/api/auth/profile",
                    "/users/logout",
                    "/policies/**",
                    "/claims/**"
                ).authenticated()

                // 6. Restrict any other unlisted routes
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    String uri = request.getRequestURI();
                    String accept = request.getHeader("Accept");
                    boolean isApi = uri.startsWith("/api/") || uri.startsWith("/policies")
                                 || uri.startsWith("/claims") || uri.startsWith("/users")
                                 || (accept != null && accept.contains(MediaType.APPLICATION_JSON_VALUE));

                    if (isApi) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        response.getWriter().write("{\"success\":false,\"message\":\"Unauthorized: Please log in to access this resource.\"}");
                    } else {
                        response.sendRedirect("/login.html");
                    }
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter().write("{\"success\":false,\"message\":\"Forbidden: Access denied.\"}");
                })
            )
            .addFilterBefore(sessionAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
