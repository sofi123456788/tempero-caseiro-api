package com.example.temperocaseiroapi.dto;

public class DenunciaCriadaResponse {

    private Long id;
    private String mensagem;

    public DenunciaCriadaResponse(Long id, String mensagem) {
        this.id = id;
        this.mensagem = mensagem;
    }

    public Long getId() {
        return id;
    }

    public String getMensagem() {
        return mensagem;
    }
}
