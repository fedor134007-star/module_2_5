package com.module_2_5.example.security;

import com.module_2_5.example.entity.UserEntity;
import com.module_2_5.example.exception.AuthException;
import com.module_2_5.example.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
@RequiredArgsConstructor
public class SecurityService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration}")
    private Integer expirationInSeconds;
    @Value("${jwt.issuer}")
    private String issuer;

    private TokenDetails generateToken(UserEntity user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        claims.put("username", user.getUsername());
        return generateToken(claims, user.getId().toString());
    }

    private TokenDetails generateToken(Map<String, Object> claims, String subject) {
        long expirationTimeInMilliseconds = expirationInSeconds * 1000L;
        Date expirationDate = new Date(new Date().getTime() + expirationTimeInMilliseconds);

        return generateToken(expirationDate, claims, subject);
    }

    private TokenDetails generateToken(Date expirationDate, Map<String, Object> claims, String subject) {
        Date createdData = new Date();

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        String token = Jwts.builder()
                .claims(claims)
                .issuer(issuer)
                .subject(subject)
                .issuedAt(createdData)
                .id(UUID.randomUUID().toString())
                .expiration(expirationDate)
                .signWith(key)
                .compact();
        return TokenDetails
                .builder()
                .token(token)
                .issuedAt(createdData)
                .expiredAt(expirationDate)
                .build();
    }

    public Mono<TokenDetails> authenticate(String username, String password) {
        return userRepository.findByUsername(username).flatMap(user -> {
            if (!user.isEnabled()) {
                return Mono.error(new AuthException("Account disabled", "USER_ACCOUNT_DISABLED"));
            }

            if (!passwordEncoder.matches(password, user.getPassword())) {
                return Mono.error(new AuthException("Invalid password", "INVALID_PASSWORD"));
            }
            return Mono.just(generateToken(user)
                    .toBuilder()
                    .userId(user.getId())
                    .build()
            );

        }).switchIfEmpty(Mono.error(new AuthException("Invalid username", "INVALID_USERNAME")));

    }
}
