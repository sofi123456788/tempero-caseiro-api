
package com.example.temperocaseiroapi.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import com.example.temperocaseiroapi.model.Usuario;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    // Gera um token para o usuário autenticado
    public String gerarToken(Usuario usuario) {

        Instant agora = Instant.now();

        // Informações que estarão dentro do token
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("tempero-caseiro-api")
                .issuedAt(agora)
                .expiresAt(agora.plus(2, ChronoUnit.HOURS))
                .subject(usuario.getEmail())
                .build();

        // Define o algoritmo usado na assinatura
        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        // Assina e gera o JWT
        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
