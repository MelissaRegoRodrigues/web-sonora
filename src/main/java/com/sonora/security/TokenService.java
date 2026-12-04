package com.sonora.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.sonora.model.Usuario;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    private static final String EMISSOR = "sonora";

    @Value("${api.security.token.secret}")
    private String segredo;

    @Value("${api.security.token.expiracao-horas:2}")
    private long expiracaoHoras;

    public String gerar(Usuario usuario) {
        try {
            return JWT.create()
                    .withIssuer(EMISSOR)
                    .withSubject(usuario.getEmail())
                    .withExpiresAt(Instant.now().plus(expiracaoHoras, ChronoUnit.HOURS))
                    .sign(Algorithm.HMAC256(segredo));
        } catch (JWTCreationException ex) {
            throw new IllegalStateException("Não foi possível gerar o token de acesso", ex);
        }
    }

    /** Devolve o e-mail (subject) se o token for válido e não estiver expirado. */
    public Optional<String> validar(String token) {
        try {
            return Optional.ofNullable(JWT.require(Algorithm.HMAC256(segredo))
                    .withIssuer(EMISSOR)
                    .build()
                    .verify(token)
                    .getSubject());
        } catch (JWTVerificationException ex) {
            return Optional.empty();
        }
    }
}
