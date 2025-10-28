package com.tallerpro.tallerproapi.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // Ahora solo inyectamos las piezas que necesitamos,
    // que ya fueron creadas en ApplicationConfig
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    /**
     * CADENA DE FILTROS (ACTUALIZADA)
     * Ya no creamos los beans aquí, solo los usamos.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Definimos las rutas públicas
                .authorizeHttpRequests(auth -> auth
                        // Rutas de autenticación
                        .requestMatchers("/api/auth/**").permitAll()

                        // NUEVO: Rutas de Swagger UI (públicas)
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Todas las demás peticiones requieren autenticación
                        .anyRequest().authenticated()
                )

                // Le decimos a Spring que use nuestro proveedor
                .authenticationProvider(authenticationProvider)

                // Le decimos a Spring que use NUESTRO FILTRO
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}