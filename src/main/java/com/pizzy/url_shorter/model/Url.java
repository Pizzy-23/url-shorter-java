package com.pizzy.url_shorter.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class Url {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String originalUrl;
    @Column(unique = true, nullable = false, length = 10) 
    private String shortUrl;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    @Column(nullable = false)
    private Long clickCount = 0L; 

    @ManyToOne(fetch = FetchType.LAZY) 
    @JoinColumn(name = "user_id")
    private User user; 

    public Url(String originalUrl, String shortUrl, LocalDateTime createdAt, LocalDateTime expiresAt, User user) {
        this.originalUrl = originalUrl;
        this.shortUrl = shortUrl;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.user = user;
        this.clickCount = 0L; 
    }
}
