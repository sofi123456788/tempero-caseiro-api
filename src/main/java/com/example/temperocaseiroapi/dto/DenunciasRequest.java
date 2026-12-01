
package com.example.temperocaseiroapi.dto;

public class DenunciasRequest {

    private String tipoViolencia;
    private String relatoViolencia;

    public DenunciasRequest() {
    }

    public String getTipoViolencia() {
        return tipoViolencia;
    }

    public void setTipoViolencia(String tipoViolencia) {
        this.tipoViolencia = tipoViolencia;
    }

    public String getRelatoViolencia() {
        return relatoViolencia;
    }

    public void setRelatoViolencia(String relatoViolencia) {
        this.relatoViolencia = relatoViolencia;
    }
}
