package com.pizzy.url_shorter.controller;

import com.pizzy.url_shorter.model.Url;
import com.pizzy.url_shorter.model.User;
import com.pizzy.url_shorter.service.UrlService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/url-shorter") // Base para o controlador para agrupar as rotas relativas à URL
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @Value("${urlshortener.base-url:http://localhost:8080/url-shorter/}")
    private String baseUrl; // Base completa para o link encurtado

    // Rota de redirecionamento - Pública (não requer autenticação)
    @GetMapping("/{shortUrl}")
    public void redirect(@PathVariable String shortUrl, HttpServletResponse response) throws IOException {
        urlService.getUrlByShortUrlAndIncrementClicks(shortUrl)
                .ifPresentOrElse(url -> {
                    try {
                        response.sendRedirect(url.getOriginalUrl()); // Redireciona
                    } catch (IOException e) {
                        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Erro ao redirecionar para URL", e);
                    }
                }, () -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "URL encurtada não encontrada.");
                });
    }

    // --- Rotas Protegidas (exigem JWT válido) ---

    // Encurtar URL - Exige autenticação e ROLE_USER
    @PostMapping("/shorten")
    @PreAuthorize("hasRole('USER')") // Apenas usuários com o papel 'USER' podem usar esta rota
    @SecurityRequirement(name = "bearerAuth") 
    public ResponseEntity<Map<String, String>> shortenUrl(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal User currentUser // O Spring Security injeta o User logado
    ) {
        String originalUrl = request.get("url");
        if (originalUrl == null || originalUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL não pode estar vazia.");
        }
        try { new URI(originalUrl); } catch (URISyntaxException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato de URL inválido.", e);
        }

        Url shortened = urlService.shortenUrl(originalUrl, currentUser);
        String fullShortUrl = baseUrl + shortened.getShortUrl();

        Map<String, String> response = new HashMap<>();
        response.put("shortUrlToken", shortened.getShortUrl());
        response.put("fullShortUrl", fullShortUrl);
        response.put("originalUrl", originalUrl);
        response.put("clickCount", String.valueOf(shortened.getClickCount())); // Inclui o contador de cliques
        response.put("createdAt", shortened.getCreatedAt().toString());
        response.put("expiresAt", shortened.getExpiresAt().toString());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Listar todas as URLs do usuário logado (com detalhes e clickCount)
    @GetMapping("/my-urls")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "bearerAuth") 
    public ResponseEntity<List<Map<String, String>>> getMyUrls(@AuthenticationPrincipal User currentUser) {
        List<Url> userUrls = urlService.getUrlsByUser(currentUser);
        List<Map<String, String>> response = userUrls.stream()
                .map(url -> {
                    Map<String, String> urlMap = new HashMap<>();
                    urlMap.put("id", url.getId().toString()); // ID do registro no DB
                    urlMap.put("shortUrlToken", url.getShortUrl());
                    urlMap.put("fullShortUrl", baseUrl + url.getShortUrl());
                    urlMap.put("originalUrl", url.getOriginalUrl());
                    urlMap.put("clickCount", String.valueOf(url.getClickCount())); // Retorna o contador de cliques
                    urlMap.put("createdAt", url.getCreatedAt().toString());
                    urlMap.put("expiresAt", url.getExpiresAt().toString());
                    return urlMap;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // Editar uma URL existente - Exige autenticação e propriedade
    @PutMapping("/{shortUrlToken}") // Rota ajustada para ser mais RESTful
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "bearerAuth") 
    public ResponseEntity<Map<String, String>> editUrl(
            @PathVariable String shortUrlToken,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal User currentUser
    ) {
        String newOriginalUrl = request.get("url");
        if (newOriginalUrl == null || newOriginalUrl.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nova URL não pode estar vazia.");
        }
        try { new URI(newOriginalUrl); } catch (URISyntaxException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato da nova URL inválido.", e);
        }

        Url updatedUrl = urlService.editUrl(shortUrlToken, newOriginalUrl, currentUser);

        Map<String, String> response = new HashMap<>();
        response.put("id", updatedUrl.getId().toString());
        response.put("shortUrlToken", updatedUrl.getShortUrl());
        response.put("fullShortUrl", baseUrl + updatedUrl.getShortUrl());
        response.put("originalUrl", updatedUrl.getOriginalUrl());
        response.put("clickCount", String.valueOf(updatedUrl.getClickCount()));
        response.put("createdAt", updatedUrl.getCreatedAt().toString());
        response.put("expiresAt", updatedUrl.getExpiresAt().toString());
        return ResponseEntity.ok(response);
    }

    // Deletar uma URL existente - Exige autenticação e propriedade
    @DeleteMapping("/{shortUrlToken}")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "bearerAuth") 
    public ResponseEntity<Void> deleteUrl(
            @PathVariable String shortUrlToken,
            @AuthenticationPrincipal User currentUser
    ) {
        urlService.deleteUrl(shortUrlToken, currentUser);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content para deleções bem-sucedidas
    }

    // Endpoint de teste (public) para verificar se o serviço está vivo
    @GetMapping("/test")
    public String test() {
        return "URL Shortener with Auth is running! Check routes: /auth/register, /auth/login (for tokens). /url-shorter/shorten, /url-shorter/my-urls, /url-shorter/{shortUrl} (GET), /url-shorter/{shortUrl} (PUT), /url-shorter/{shortUrl} (DELETE).";
    }
}
