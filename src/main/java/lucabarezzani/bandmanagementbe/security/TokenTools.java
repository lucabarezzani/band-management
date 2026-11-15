package lucabarezzani.bandmanagementbe.security;

import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.utils.exceptions.UnauthorizedException;

@Service 
public class TokenTools {

    private final SecretKey key;
    private final long expirationMs;

    public TokenTools(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        // La chiave è in Base64 e deve essere di almeno 256 bit (32 byte), altrimenti jjwt la rifiuta.
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
    }

    public String generateToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                // Il ruolo nel token serve al frontend per scegliere le viste.
                // Il backend invece usa il ruolo letto dal database (vedi JwtAuthFilter).
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key)
                .compact();
    }

    /**
     * Controlla firma e scadenza del token.
     * Se è tutto a posto non fa niente; altrimenti lancia una UnauthorizedException
     * con un messaggio diverso per token scaduto e token non valido.
     */
    public void validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
        } catch (ExpiredJwtException e) {
            throw new UnauthorizedException("Token expired, please log in again");
        } catch (JwtException | IllegalArgumentException e) {
            // Firma sbagliata (token manomesso), formato non valido, token vuoto...
            throw new UnauthorizedException("Invalid token, please log in again");
        }
    }


    public UUID extractId(String token) {
        return UUID.fromString(
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject()
        );
    }
}
