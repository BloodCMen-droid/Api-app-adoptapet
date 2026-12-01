package com.adoptapet.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Usuario identificado únicamente por su Firebase UID.
 * No almacena contraseñas ni datos de perfil; solo sirve para relacionar favoritos.
 */
@Entity
@Table(name = "usuario")
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "firebase_uid", length = 128, unique = true, nullable = false)
    private String firebaseUid;

    @OneToMany(mappedBy = "usuario")
    private List<UsuarioMascota> favoritos = new ArrayList<>();

    public Usuario(String firebaseUid) {
        this.firebaseUid = firebaseUid;
    }
    public Long getId() {
        return id;
    }
	public String getFirebaseUid() {
		return firebaseUid;
	}
	public void setFirebaseUid(String firebaseUid) {
		this.firebaseUid = firebaseUid;
	}
	public List<UsuarioMascota> getFavoritos() {
		return favoritos;
	}
	public void setFavoritos(List<UsuarioMascota> favoritos) {
		this.favoritos = favoritos;
	}
	public void setId(Long id) {
		this.id = id;
	}
	
}
