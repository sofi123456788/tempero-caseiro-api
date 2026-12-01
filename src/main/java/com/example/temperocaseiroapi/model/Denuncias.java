
package com.example.temperocaseiroapi.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "denuncias")
public class Denuncias {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) // Identifica que cada denúncia pertence a um usuário e um usuário pode registrar várias denúncias
    @JoinColumn(name = "usuario_id", nullable = false) // coluna usuario_id funciona como chave estrangeira 
    private Usuario usuario; // objeto usuario estbelece esse relacionamento 

    @Column(name = "tipo_violencia", nullable = false, length = 30)
    private String tipoViolencia;

    @Column(name = "relato", columnDefinition = "TEXT")
    private String relato;

    @Column(name = "data_denuncia", nullable = false)
    private LocalDateTime dataDenuncia;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    // Construtor vazio obrigatório para JPA
    public Denuncias() {
    }

    // Construtor para criar uma denúncia
    public Denuncias(Usuario usuario, String tipoViolencia, String relato) {
        this.usuario = usuario;
        this.tipoViolencia = tipoViolencia;
        this.relato = relato;
    }

    // Executado antes da inserção no banco de dados
    @PrePersist
    public void antesDeSalvar() {
        if (this.dataDenuncia == null) {
            this.dataDenuncia = LocalDateTime.now();
        }

        if (this.status == null) {
            this.status = "RECEBIDA";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getTipoViolencia() {
        return tipoViolencia;
    }

    public void setTipoViolencia(String tipoViolencia) {
        this.tipoViolencia = tipoViolencia;
    }

    public String getRelato() {
        return relato;
    }

    public void setRelato(String relato) {
        this.relato = relato;
    }

    public LocalDateTime getDataDenuncia() {
        return dataDenuncia;
    }

    public void setDataDenuncia(LocalDateTime dataDenuncia) {
        this.dataDenuncia = dataDenuncia;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
