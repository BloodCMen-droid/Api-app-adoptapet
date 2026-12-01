package com.adoptapet.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Favoritos: relación usuario ↔ mascota con PK compuesta (evita duplicados). */
@Entity
@Table(name = "usuario_mascota")
@NoArgsConstructor
public class UsuarioMascota {

    @EmbeddedId
    private UsuarioMascotaId id = new UsuarioMascotaId();

    @MapsId("usuarioId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @MapsId("mascotaId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mascota_id")
    private Mascota mascota;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    public UsuarioMascota(Usuario usuario, Mascota mascota) {
        this.id = new UsuarioMascotaId(usuario.getId(), mascota.getId());
        this.usuario = usuario;
        this.mascota = mascota;
    }

    @PrePersist
    void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
    }

	public UsuarioMascotaId getId() {
		return id;
	}

	public void setId(UsuarioMascotaId id) {
		this.id = id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public Mascota getMascota() {
		return mascota;
	}

	public void setMascota(Mascota mascota) {
		this.mascota = mascota;
	}

	public LocalDateTime getFechaRegistro() {
		return fechaRegistro;
	}

	public void setFechaRegistro(LocalDateTime fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}
    
    

}
