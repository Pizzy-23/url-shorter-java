package com.pizzy.url_shorter.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod; // Importação para HttpMethod
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfiguration {

    private final JwtAuthFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/auth/**",                   // Login e Registro
                    "/h2-console/**",             // H2 Console (somente em DEV!)
                    "/swagger-ui.html",           // Página principal do Swagger UI
                    "/swagger-ui/**",             // Recursos estáticos do Swagger UI
                    "/v3/api-docs/**",            // Especificação OpenAPI (JSON)
                    "/v3/api-docs",               // Especificação base
                    "/webjars/swagger-ui/**",     // Recursos Swagger via WebJars
                    "/v3/api-docs.yaml",          // Possível arquivo YAML
                    "/url-shorter/test"           // Endpoint de teste público
                ).permitAll()
                .requestMatchers(HttpMethod.GET, "/url-shorter/{shortUrl}/**")
                .permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS) 
            )
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            ;
        http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));

        return http.build();
    }
}