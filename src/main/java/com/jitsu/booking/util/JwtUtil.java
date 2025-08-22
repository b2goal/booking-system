package com.jitsu.booking.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;
import java.util.Optional;

/**
 * Utility class for handling JSON Web Tokens (JWT).
 * This includes generating, verifying, and decoding tokens.
 */
public class JwtUtil {

    // --- Constants ---

    /**
     * The secret key used for demo.
     */
    private static final String SECRET = "your-very-secret-key-that-is-long-and-secure";
    private static final String ISSUER = "JitsuBookingApp";
    private static final Algorithm ALGORITHM = Algorithm.HMAC256(SECRET);
    private static final JWTVerifier VERIFIER = JWT.require(ALGORITHM)
            .withIssuer(ISSUER)
            .build();

    /**
     * The token's expiration time in milliseconds.
     * 864_000_000 milliseconds = 10 days.
     */
    private static final long EXPIRATION_TIME = 864_000_000;
    public static final String ROLE = "role";

    public record DecodedToken(int userId, String role) {}

    public static String generateToken(int userId, String role) {
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(String.valueOf(userId))
                .withClaim(ROLE, role)
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .sign(ALGORITHM);
    }

    public static Optional<DecodedToken> verifyAndDecode(String token) {
        try {

            DecodedJWT jwt = VERIFIER.verify(token);

            int userId = Integer.parseInt(jwt.getSubject());
            String role = jwt.getClaim(ROLE).asString();

            return Optional.of(new DecodedToken(userId, role));
        } catch (JWTVerificationException e) {
            System.err.println("JWT Verification failed: " + e.getMessage());
            return Optional.empty();
        }
    }
}