package com.eclock.auth.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.http.HttpHeaders;


@Component
public class JwtService {
    static final long EXPIRATIONTIME = 86400000;
    static final String PREFIX = "Bearer ";
    private static final String SECRET = "mySuperSecretKeyThatIsAtLeast32Chars!!123456";

    static final Key key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    public String getToken(String username) {

        return Jwts.builder()
                .expiration(new Date(System.currentTimeMillis() + EXPIRATIONTIME))
                .subject(username)
                .issuedAt(new Date())
                .signWith(key)
                .compact();


    }

    public String getAuthUser(HttpServletRequest request) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        if(token != null) {
            String user = getUsernameFromToken(token);
        }

        return null;

    }

    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) key)
                .build()
                .parseSignedClaims(token.replace(PREFIX, ""))
                .getPayload()
                .getSubject();
    }


    public boolean validateToken(String token) {
        try{
            Jwts.parser()
                    .verifyWith((SecretKey) key)
                    .build()
                    .parseSignedClaims(token.replace(PREFIX, ""));
            return true;
        }catch(Exception ex) {
            return false;
        }
    }





}
