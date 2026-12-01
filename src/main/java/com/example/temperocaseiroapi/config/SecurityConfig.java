
package com.example.temperocaseiroapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            .authorizeHttpRequests(auth -> auth

                // CADASTRO, LOGIN E RECUPERAÇÃO
                .requestMatchers(
                    HttpMethod.POST,
                    "/auth/cadastro",
                    "/auth/login",
                    "/auth/recuperar",
                    "/auth/validar",
                    "/auth/alterar"
                ).permitAll()

                // CONSULTAR RECEITAS
                .requestMatchers(
                    HttpMethod.GET,
                    "/receitas",
                    "/receitas/**"
                ).permitAll()

                // CADASTRAR RECEITAS
                // Liberação provisória para o TCC
                .requestMatchers(
                    HttpMethod.POST,
                    "/receitas"
                ).permitAll()

                // CONSULTAR CENTROS DE APOIO
                .requestMatchers(
                    HttpMethod.GET,
                    "/centrosapoio",
                    "/centrosapoio/**"
                ).permitAll()

                // DENÚNCIAS E EXCLUSÃO DE CONTAS
                .requestMatchers(
                    "/auth/denuncia",
                    "/auth/excluir"
                ).authenticated()

                // DEMAIS ROTAS EXIGEM AUTENTICAÇÃO
                .anyRequest().authenticated()
            )

            // Validação JWT
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt -> {})
            );

        return http.build();
    }
}

