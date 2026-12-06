package com.example.helloworld.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Gestor de autenticación para el login mediante JWT
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    // Recuperar los roles almacenados en el token JWT
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter rolesConverter =
                new JwtGrantedAuthoritiesConverter();

        rolesConverter.setAuthoritiesClaimName("roles");
        rolesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(rolesConverter);

        return converter;
    }

    // Configuración de seguridad de la API REST
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Aplicar esta configuración únicamente a la API REST
                .securityMatcher("/api/**")

                // Desactivar CSRF únicamente para la API REST
                .csrf(csrf -> csrf.disable())

                // Autenticación sin sesiones mediante JWT
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // Endpoint público de autenticación
                        .requestMatchers(HttpMethod.POST,
                                "/api/auth/login"
                        ).permitAll()

                        // API REST pública: consulta de libros.
                        .requestMatchers(HttpMethod.GET,
                                "/api/libros",
                                "/api/libros/{id}"
                        ).permitAll()

                        // API REST protegida: usuarios y préstamos
                        .requestMatchers(HttpMethod.GET,
                                "/api/usuarios",
                                "/api/prestamos",
                                "/api/prestamos/{id}"
                        ).hasRole("ADMIN")

                        // Bloquear el resto de rutas de la API
                        .anyRequest().denyAll()
                )

                // Validación de tokens JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }

    // Configuración de seguridad de la aplicación web
    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        // Rutas públicas
                        .requestMatchers(
                                "/login",
                                "/registro",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        // Documentación de Swagger y OpenAPI
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Administración: solo ADMIN
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        // Zona de usuario: USER y ADMIN
                        .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")

                        // Bloquear el resto de rutas
                        .anyRequest().denyAll()
                )

                // Formulario de inicio de sesión
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/user/inicio", true)
                        .failureUrl("/login?error")
                        .permitAll()
                )

                // Cierre de sesión
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }
}