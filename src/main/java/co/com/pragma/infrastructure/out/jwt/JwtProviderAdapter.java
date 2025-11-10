package co.com.pragma.infrastructure.out.jwt;

import co.com.pragma.domain.spi.IJwtProviderPort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.util.Base64;

@Component
public class JwtProviderAdapter implements IJwtProviderPort {

    @Value("${security.jwt.secret}")
    private String base64Secret;

    private SecretKey secretKey;

    @PostConstruct
    protected void init() {
        byte[] keyBytes = Base64.getDecoder().decode(this.base64Secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public Claims validateAndGetClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(this.secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}