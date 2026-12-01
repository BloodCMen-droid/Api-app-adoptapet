package com.adoptapet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/** Clave primaria compuesta de la tabla usuario_mascota. */
@Embeddable
@EqualsAndHashCode
public class UsuarioMascotaId implements Serializable {

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "mascota_id")
    private Long mascotaId;
    
    public UsuarioMascotaId() {
    }
    public UsuarioMascotaId(Long usuarioId, Long mascotaId) {
        this.usuarioId = usuarioId;
        this.mascotaId = mascotaId;
    }
	public Long getUsuarioId() {
		return usuarioId;
	}
	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}
	public Long getMascotaId() {
		return mascotaId;
	}
	public void setMascotaId(Long mascotaId) {
		this.mascotaId = mascotaId;
	}


    
    
}
