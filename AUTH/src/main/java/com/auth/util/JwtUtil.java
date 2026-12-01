package com.auth.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    public static final String secret_key="YUFCHFTDGCMJHNKUNYRXRUITV7563589";

    private Key getKey(){
        return Keys.hmacShaKeyFor(secret_key.getBytes(StandardCharsets.UTF_8));
    }


    public String generatedToken(String username){
        Map<String,Object> claims=new HashMap<>();
        claims.put("username",username);
        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis()+1000*60*5))
                .signWith(getKey())
                .compact();
    }
//    private Key getKey(){
//        byte[] bytes=Base64.getDecoder().decode(secret_key);
//        return Keys.hmacShaKeyFor(bytes);
//    }


    private Claims getClaims(String token){
        return Jwts.parser()
                .verifyWith((SecretKey)getKey())
                .build().parseSignedClaims(token)
                .getPayload();
    }

    public Date extractExpiration(String token){
        return getClaims(token).getExpiration();
    }
}
