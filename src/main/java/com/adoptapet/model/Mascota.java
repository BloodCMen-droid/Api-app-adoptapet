package com.adoptapet.model;

import com.adoptapet.model.enums.EstadoMascota;
import com.adoptapet.model.enums.TipoMascota;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "mascota")
@NoArgsConstructor
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private TipoMascota tipo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    /** Edad en meses o años según la convención del equipo. */
    private Integer edad;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 30)
    private EstadoMascota estado;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC, id ASC")
    private List<MascotaImagen> imagenes = new ArrayList<>();

    @OneToMany(mappedBy = "mascota")
    private List<UsuarioMascota> favoritos = new ArrayList<>();

    @OneToMany(mappedBy = "mascota")
    private List<SolicitudAdopcion> solicitudes = new ArrayList<>();

    @PrePersist
    void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
        if (this.estado == null) {
            this.estado = EstadoMascota.DISPONIBLE;
        }
    }

    @PreUpdate
    void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    public Optional<MascotaImagen> getImagenPrincipal() {
        return imagenes.stream().filter(MascotaImagen::isEsPrincipal).findFirst();
    }

    public void agregarImagen(MascotaImagen imagen) {
        imagen.setMascota(this);
        imagenes.add(imagen);
    }
    public Long getId() {
        return id;
    }

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public TipoMascota getTipo() {
		return tipo;
	}

	public void setTipo(TipoMascota tipo) {
		this.tipo = tipo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Integer getEdad() {
		return edad;
	}

	public void setEdad(Integer edad) {
		this.edad = edad;
	}

	public EstadoMascota getEstado() {
		return estado;
	}

	public void setEstado(EstadoMascota estado) {
		this.estado = estado;
	}

	public LocalDateTime getFechaRegistro() {
		return fechaRegistro;
	}

	public void setFechaRegistro(LocalDateTime fechaRegistro) {
		this.fechaRegistro = fechaRegistro;
	}

	public LocalDateTime getFechaActualizacion() {
		return fechaActualizacion;
	}

	public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
		this.fechaActualizacion = fechaActualizacion;
	}

	public List<MascotaImagen> getImagenes() {
		return imagenes;
	}

	public void setImagenes(List<MascotaImagen> imagenes) {
		this.imagenes = imagenes;
	}

	public List<UsuarioMascota> getFavoritos() {
		return favoritos;
	}

	public void setFavoritos(List<UsuarioMascota> favoritos) {
		this.favoritos = favoritos;
	}

	public List<SolicitudAdopcion> getSolicitudes() {
		return solicitudes;
	}

	public void setSolicitudes(List<SolicitudAdopcion> solicitudes) {
		this.solicitudes = solicitudes;
	}

	public void setId(Long id) {
		this.id = id;
	}

    
    
    

}
