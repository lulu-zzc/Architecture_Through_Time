package archmap.com.architecturemap.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import java.util.Map;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class JwtUtils {
    private static SecretKey loadKey() {
        String secret = System.getenv("ARCHMAP_JWT_SECRETKEY");
        if (secret == null || secret.isBlank())
            throw new IllegalStateException("Missing ARCHMAP_JWT_SECRETKEY environment variable");
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    private static final SecretKey KEY = loadKey();
    private static final long EXPIRATION_TIME=12*60*60*1000;  //12h

    public static String generatedJwt(Map<String,Object> dataMap){
        return Jwts.builder()
                .claims(dataMap)
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(KEY)
                .compact();
    }

    public static Claims parseJwt(String token) throws Exception{
        return Jwts.parser()
                .verifyWith(KEY)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static Integer getUserId(String token) throws Exception {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Missing token");
        }

        Claims claims = parseJwt(token);
        Object rawId = claims.get("id");

        if (!(rawId instanceof Number)) {
            throw new IllegalArgumentException("Invalid user ID in token");
        }

        long id = ((Number) rawId).longValue();
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid user ID in token");
        }
        return (int) id;
    }

}
