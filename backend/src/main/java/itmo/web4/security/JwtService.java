package itmo.web4.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;
import java.util.logging.Logger;

@Singleton
public class JwtService {

    private static final Logger LOGGER = Logger.getLogger(JwtService.class.getName());
    private static final long EXPIRATION_SECONDS = 60L * 60L * 12L; 

    private Key signingKey;

    @PostConstruct
    public void init() {
        String secret = Optional.ofNullable(System.getenv("JWT_SECRET"))
                .orElse(System.getProperty("jwt.secret"));

        if (secret == null || secret.length() < 32) {
            secret = generateFallbackSecret();
            LOGGER.warning("JWT_SECRET is not set or too short. Using a generated secret; tokens will be invalid after restart.");
        }

        signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId, String username) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(EXPIRATION_SECONDS)))
                .claim("u", username)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Long parseUserId(String token) throws JwtException {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return Long.parseLong(claims.getSubject());
    }

    public String parseUsername(String token) throws JwtException {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("u", String.class);
    }

    private String generateFallbackSecret() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}

