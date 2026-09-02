package archmap.com.architecturemap.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import java.util.Map;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

public class JwtUtils {
    private static final String SECRET_KEY="luluGoesToAntarcticaChaseHerWhales1DreamsComeTrue1WeGOTTHEAURA314159265358797323846";
    private static final SecretKey KEY =
            Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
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

}
