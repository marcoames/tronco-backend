package com.example.tronco.security;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.Duration;
import java.util.TimeZone;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.tronco.entity.Role;
import com.example.tronco.entity.Usuario;

class TokenServiceTest {

    private TokenService tokenService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        String secret = "tronco-jwt-key-test";
        tokenService = new TokenService(secret);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Donquixote Doflamingo");
        usuario.setEmail("doflamingo@donquixote.com");
        usuario.setRole(Role.USER);
    }

    @Test
    void generateToken_ShouldReturnNonNullToken() {
        String token = tokenService.generateToken(usuario);
        assertNotNull(token, "Token não deve ser nulo");
        assertFalse(token.isEmpty(), "Token não deve ser vazio");
    }

    @Test
    void validateToken_ShouldReturnEmail_WhenTokenIsValid() {
        String token = tokenService.generateToken(usuario);

        String email = tokenService.validateToken(token);
        assertNotNull(email, "Email retornado não deve ser nulo");
        assertEquals(usuario.getEmail(), email, "Email retornado deve ser igual ao do usuário");
    }

    @Test
    void validateToken_ShouldReturnNull_WhenTokenIsInvalid() {
        String invalidToken = "tokenInvalido123";

        String email = tokenService.validateToken(invalidToken);
        assertNull(email, "Token inválido deve retornar null");
    }

    @Test
    void validateToken_ShouldReturnNull_WhenTokenIsExpired() {
        Algorithm algorithm = Algorithm.HMAC256("tronco-jwt-key-test"); // token expirado manualmente
        String expiredToken = JWT.create()
                .withIssuer("tronco-app")
                .withSubject(usuario.getEmail())
                .withClaim("role", usuario.getRole().toString())
                .withExpiresAt(java.util.Date.from(Instant.now().minusSeconds(3600))) // 1 hora antes
                .sign(algorithm);

        String email = tokenService.validateToken(expiredToken);
        assertNull(email, "Token expirado deve retornar null");
    }

    @Test
    void validateToken_ShouldReturnNull_WhenTokenIsNullOrEmpty() {        
        String nullToken = tokenService.validateToken(null); // token null
        assertNull(nullToken, "Token null deve retornar null");
        
        String emptyToken = tokenService.validateToken(""); // token vazio
        assertNull(emptyToken, "Token vazio deve retornar null");
    }


    @Test
    void generateToken_ShouldThrowException_WhenSecretIsInvalid() {
        TokenService badService = new TokenService(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> badService.generateToken(usuario));

        assertTrue(exception.getMessage().contains("The Secret cannot be null")); // mensagem padrao da biblioteca auth0
    }


    @Test
    void generatedToken_ShouldContainCorrectClaims() {
        String token = tokenService.generateToken(usuario);

        // decodifica o token sem validar assinatura para inspecionar os claims
        DecodedJWT decoded = JWT.decode(token);

        assertEquals("tronco-app", decoded.getIssuer(), "Issuer deve ser 'tronco-app'");
        assertEquals(usuario.getEmail(), decoded.getSubject(), "Subject deve ser o email do usuário");
        assertEquals(usuario.getRole().toString(), decoded.getClaim("role").asString(), "Claim 'role' deve corresponder ao usuário");
        assertNotNull(decoded.getExpiresAt(), "Token deve ter data de expiração");
    }

    @Test
    void expirationIsTwoHoursWhenJvmUsesUtc() {
        TimeZone originalTimeZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Instant beforeGeneration = Instant.now();

            Instant expiration = JWT.decode(tokenService.generateToken(usuario)).getExpiresAtAsInstant();

            long secondsUntilExpiration = Duration.between(beforeGeneration, expiration).toSeconds();
            assertTrue(secondsUntilExpiration >= 7_199 && secondsUntilExpiration <= 7_200);
        } finally {
            TimeZone.setDefault(originalTimeZone);
        }
    }
}
