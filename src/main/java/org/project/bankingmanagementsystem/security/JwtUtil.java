package org.project.bankingmanagementsystem.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    // A secure 256-bit signing key string for development.
    //Must be at least 32 characters long.
    private final String SECRET_STRING = "yourSuperSecretKeyThatIsAtleast32BytesLongForSecurity";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));
    private final int jwtExpirationMs = 86400000;

    // 1. Generate a token when a user logs in successfully
    public String  generateToken(String userName, String role){
        return Jwts.builder()
                .subject(userName)                                                 // set who the owner is
                .claim("role", role)                                         // Custom data: drop their role (e.g. , ROLE_USER)inside)
                .issuedAt(new Date())                                              // Timestamp of when it was made
                .expiration(new Date((new Date()). getTime() + jwtExpirationMs))   // Timestamp of when it was dies
                .signWith(key)                                                     // Locks it with your secret key
                .compact();                                                        // Crushes it into a single encrypt
    }
    // 2. Extract the username from an incoming token
    public String extractUserName(String token){
        return extractClaim(token, Claims::getSubject);
    }
    // 3. Helper method to extract specific data(claims) out of the token
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver){
        final Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
                return claimsResolver.apply(claims);
    }
    //4. Check if the token belongs to the user and isn't expired
    public boolean validateToken(String token, String userName){
        final String extractedUserName = extractUserName(token);
        return  (extractedUserName.equals(userName) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token){
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }
}
