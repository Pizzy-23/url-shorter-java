package com.pizzy.url_shorter.config;

import com.pizzy.url_shorter.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username; // Nome de usuário do token

        // Se o cabeçalho de autenticação não existe ou não começa com "Bearer ", continua a cadeia de filtros
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extrai o token JWT (removendo "Bearer ")
        jwt = authHeader.substring(7);
        // Extrai o nome de usuário do token
        username = jwtService.extractUsername(jwt);

        // Se o nome de usuário não for nulo e não houver autenticação no contexto de segurança
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Carrega os detalhes do usuário
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            // Valida o token com os detalhes do usuário
            if (jwtService.isTokenValid(jwt, userDetails)) {
                // Cria um objeto de autenticação
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // Senha não é necessária, pois já autenticamos via token
                        userDetails.getAuthorities() // Autoridades (roles) do usuário
                );
                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request) // Detalhes da requisição web
                );
                // Define o objeto de autenticação no contexto de segurança
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // Continua a cadeia de filtros
        filterChain.doFilter(request, response);
    }
}
