package rs.ac.bg.fon.backend.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import rs.ac.bg.fon.backend.entities.User;

import java.time.Instant;

@Service
public class JwtService {
    private final Algorithm algorithm;
    private final long expirationSeconds;

    public JwtService(
            @Value("${jwt.secret}")String secret,
            @Value("${jwt.expiration-seconds}") long expirationSeconds) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(User user){
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(user.getEmail())
                .withClaim("id",user.getId())
                .withClaim("role",user.getClassName())
                .withIssuedAt(now)
                .withExpiresAt(now.plusSeconds(expirationSeconds))
                .sign(algorithm);
    }

    public DecodedJWT verifyToken(String token){
        return JWT.require(algorithm)
                .build().verify(token);
    }
}
