package com.ideiasdesucesso.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "votos",
        uniqueConstraints = @UniqueConstraint(
                name = "votos_usuario_ideia_key",
                columnNames = {"usuario_id", "ideia_id"}
        )
)
public class Voto {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ideia_id", nullable = false)
    private Ideia ideia;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Voto() {
    }

    public Voto(Usuario usuario, Ideia ideia) {
        this.usuario = usuario;
        this.ideia = ideia;
    }

    @jakarta.persistence.PrePersist
    void onCreate() {
        this.criadoEm = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Ideia getIdeia() {
        return ideia;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
