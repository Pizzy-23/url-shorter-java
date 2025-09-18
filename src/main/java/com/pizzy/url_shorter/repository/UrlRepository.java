package com.pizzy.url_shorter.repository;

import com.pizzy.url_shorter.model.Url;
import com.pizzy.url_shorter.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {
    Optional<Url> findByShortUrl(String shortUrl);
    Optional<Url> findByOriginalUrl(String originalUrl); // Para evitar duplicação
    List<Url> findByUser(User user); // Listar URLs por um usuário específico
    // Busca uma URL pelo seu token encurtado E pelo seu proprietário, essencial para validação de segurança
    Optional<Url> findByShortUrlAndUser(String shortUrl, User user);
}
