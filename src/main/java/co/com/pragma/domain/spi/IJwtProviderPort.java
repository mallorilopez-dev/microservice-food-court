package co.com.pragma.domain.spi;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

public interface IJwtProviderPort {

    Claims validateAndGetClaims(String token);
}