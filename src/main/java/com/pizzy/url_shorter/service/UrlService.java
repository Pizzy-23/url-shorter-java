package com.pizzy.url_shorter.service;

import com.pizzy.url_shorter.model.Url;
import com.pizzy.url_shorter.model.User;
import com.pizzy.url_shorter.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
public class UrlService {

    private final UrlRepository urlRepository;

    @Value("${urlshortener.base-url:http://localhost:8080/url-shorter/}")
    private String baseUrl;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    // Método para encurtar uma URL, agora requer o usuário logado
    @Transactional
    public Url shortenUrl(String originalUrl, User user) {
        // Opcional: Para evitar encurtar a mesma URL para o mesmo usuário múltiplas vezes
        Optional<Url> existingUrlForUser = urlRepository.findByOriginalUrl(originalUrl)
                                                        .filter(url -> url.getUser().getId().equals(user.getId()));
        if (existingUrlForUser.isPresent()) {
            return existingUrlForUser.get();
        }

        String shortUrlToken;
        // Gera um token único
        do {
            shortUrlToken = generateShortUrlToken();
        } while (urlRepository.findByShortUrl(shortUrlToken).isPresent()); // Garante unicidade global

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiry = now.plusDays(7); // Expira em 7 dias

        // Cria e salva a URL, associando-a ao usuário
        Url url = new Url(originalUrl, shortUrlToken, now, expiry, user);
        return urlRepository.save(url);
    }

    // Busca a URL original por seu token e incrementa o contador de cliques
    @Transactional
    public Optional<Url> getUrlByShortUrlAndIncrementClicks(String shortUrlToken) {
        return urlRepository.findByShortUrl(shortUrlToken)
                .map(url -> {
                    url.setClickCount(url.getClickCount() + 1);
                    urlRepository.save(url); // Persiste o novo contador
                    return url;
                });
    }

    // Gera um token alfanumérico aleatório de 6 caracteres (Base64 URL Safe)
    private String generateShortUrlToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[4]; // 4 bytes geram cerca de 6 caracteres base64
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    // Retorna todas as URLs criadas por um usuário específico (para listagem)
    public List<Url> getUrlsByUser(User user) {
        return urlRepository.findByUser(user);
    }

    // Edita uma URL existente, com validação de propriedade
    @Transactional
    public Url editUrl(String shortUrlToken, String newOriginalUrl, User currentUser) {
        // Encontra a URL e verifica se pertence ao usuário logado
        Url urlToEdit = urlRepository.findByShortUrlAndUser(shortUrlToken, currentUser)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL encurtada não encontrada ou você não tem permissão para editá-la."));

        // Atualiza a URL original e (opcionalmente) a data de criação/expiração
        urlToEdit.setOriginalUrl(newOriginalUrl);
        urlToEdit.setCreatedAt(LocalDateTime.now());
        urlToEdit.setExpiresAt(LocalDateTime.now().plusDays(7)); // Renova a expiração

        return urlRepository.save(urlToEdit);
    }

    // Deleta uma URL existente, com validação de propriedade
    @Transactional
    public void deleteUrl(String shortUrlToken, User currentUser) {
        // Encontra a URL e verifica se pertence ao usuário logado
        Url urlToDelete = urlRepository.findByShortUrlAndUser(shortUrlToken, currentUser)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "URL encurtada não encontrada ou você não tem permissão para deletá-la."));

        urlRepository.delete(urlToDelete);
    }
}
