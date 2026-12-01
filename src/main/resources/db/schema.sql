-- =====================================================================
-- AdoptaPet - Esquema MySQL 8.x (6 tablas definitivas)
-- Uso: mysql -u root -p < src/main/resources/db/schema.sql
-- Luego se puede usar spring.jpa.hibernate.ddl-auto=validate
-- =====================================================================
CREATE DATABASE IF NOT EXISTS adoptapet CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE adoptapet;

CREATE TABLE IF NOT EXISTS usuario (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    firebase_uid VARCHAR(128) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_firebase_uid UNIQUE (firebase_uid)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS mascota (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    nombre              VARCHAR(100) NOT NULL,
    tipo                VARCHAR(30)  NOT NULL,
    descripcion         TEXT         NULL,
    edad                INT          NULL,
    estado              VARCHAR(30)  NOT NULL,
    fecha_registro      DATETIME(6)  NOT NULL,
    fecha_actualizacion DATETIME(6)  NULL,
    PRIMARY KEY (id),
    INDEX idx_mascota_estado (estado),
    INDEX idx_mascota_tipo (tipo)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS usuario_mascota (
    usuario_id     BIGINT      NOT NULL,
    mascota_id     BIGINT      NOT NULL,
    fecha_registro DATETIME(6) NOT NULL,
    PRIMARY KEY (usuario_id, mascota_id),
    CONSTRAINT fk_favorito_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_favorito_mascota FOREIGN KEY (mascota_id) REFERENCES mascota (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS mascota_imagen (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    mascota_id   BIGINT       NOT NULL,
    url          VARCHAR(500) NOT NULL,
    public_id    VARCHAR(255) NOT NULL,
    es_principal BOOLEAN      NOT NULL,
    orden        INT          NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_imagen_mascota FOREIGN KEY (mascota_id) REFERENCES mascota (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS solicitud_adopcion (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    firebase_uid        VARCHAR(128) NOT NULL,
    mascota_id          BIGINT       NOT NULL,
    nombres             VARCHAR(100) NOT NULL,
    apellidos           VARCHAR(100) NOT NULL,
    dni                 VARCHAR(15)  NOT NULL,
    edad                INT          NOT NULL,
    estado_civil        VARCHAR(30)  NULL,
    telefono            VARCHAR(20)  NOT NULL,
    correo              VARCHAR(150) NOT NULL,
    direccion           VARCHAR(255) NOT NULL,
    motivo_adopcion     TEXT         NULL,
    estado              VARCHAR(30)  NOT NULL,
    fecha_solicitud     DATETIME(6)  NOT NULL,
    fecha_actualizacion DATETIME(6)  NULL,
    PRIMARY KEY (id),
    INDEX idx_solicitud_uid (firebase_uid),
    CONSTRAINT fk_solicitud_mascota FOREIGN KEY (mascota_id) REFERENCES mascota (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS refugio (
    id        BIGINT         NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(150)   NOT NULL,
    direccion VARCHAR(255)   NOT NULL,
    latitud   DECIMAL(10, 7) NOT NULL,
    longitud  DECIMAL(10, 7) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

-- Registro único del refugio (editar con los datos reales)
INSERT INTO refugio (nombre, direccion, latitud, longitud)
SELECT 'Refugio AdoptaPet', 'Dirección por configurar', -12.0464000, -77.0428000
WHERE NOT EXISTS (SELECT 1 FROM refugio);
