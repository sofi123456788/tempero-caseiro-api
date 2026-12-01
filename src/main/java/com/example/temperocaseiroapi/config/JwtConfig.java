
package com.example.temperocaseiroapi.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Configuration
public class JwtConfig {

    // Recupera a chave JWT da variável de ambiente
    @Value("${JWT_SECRET}")
    private String jwtSecret;

    // Configura a chave secreta utilizada pelo JWT
    @Bean
    public SecretKey secretKey() {

        byte[] chave = Base64.getDecoder().decode(jwtSecret);

        if (chave.length != 32) {
            throw new IllegalStateException(
                "A chave JWT deve possuir 256 bits"
            );
        }

        return new SecretKeySpec(chave, "HmacSHA256");
    }

    // Responsável por assinar e gerar tokens JWT
    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(secretKey)
        );
    }

    // Responsável por validar os tokens recebidos
    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {

        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }
}
