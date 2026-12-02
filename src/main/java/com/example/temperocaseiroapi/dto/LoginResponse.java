package com.example.temperocaseiroapi.dto;

public record LoginResponse(
        String mensagem,
        String token,
        String nomeCompleto,
        String genero
) {
}
