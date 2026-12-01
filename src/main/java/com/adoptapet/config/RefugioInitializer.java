package com.adoptapet.config;

import com.adoptapet.model.Refugio;
import com.adoptapet.repository.RefugioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Crea el único registro de refugio al arrancar, si la tabla está vacía. */
@Component
public class RefugioInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RefugioInitializer.class);

    private final RefugioRepository refugioRepository;
    private final String nombre;
    private final String direccion;
    private final BigDecimal latitud;
    private final BigDecimal longitud;

    public RefugioInitializer(RefugioRepository refugioRepository,
                              @Value("${adoptapet.refugio.nombre:Refugio AdoptaPet}") String nombre,
                              @Value("${adoptapet.refugio.direccion:Dirección por configurar}") String direccion,
                              @Value("${adoptapet.refugio.latitud:-12.0464000}") BigDecimal latitud,
                              @Value("${adoptapet.refugio.longitud:-77.0428000}") BigDecimal longitud) {
        this.refugioRepository = refugioRepository;
        this.nombre = nombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (refugioRepository.count() > 0) {
            return;
        }
        Refugio refugio = new Refugio();
        refugio.setNombre(nombre);
        refugio.setDireccion(direccion);
        refugio.setLatitud(latitud);
        refugio.setLongitud(longitud);
        refugioRepository.save(refugio);
        log.info("Registro de refugio creado: {}", nombre);
    }
}
