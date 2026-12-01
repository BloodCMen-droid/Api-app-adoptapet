package com.adoptapet.controller;

import com.adoptapet.service.ImageStorageService;
import com.adoptapet.util.FirebaseUidHeader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integración de los controllers (sin seguridad en el backend).
 * Ningún endpoint usa Authorization; el usuario se identifica con el encabezado X-Firebase-Uid.
 */
@SpringBootTest
class ApiIntegrationTest {

    private static final String USER_1 = "user-1";
    private static final String USER_2 = "user-2";

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private ImageStorageService imageStorageService;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    // ---------------------------------------------------------------- sin seguridad

    @Test
    void catalogoYRefugioFuncionanSinToken() throws Exception {
        mvc.perform(get("/api/v1/mascotas")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
        mvc.perform(get("/api/v1/refugio")).andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").exists());
    }

    @Test
    void endpointsDeAdministracionFuncionanSinToken() throws Exception {
        crearMascota("Toby");
        mvc.perform(get("/api/v1/admin/solicitudes")).andExpect(status().isOk());
    }

    @Test
    void faltaEncabezadoFirebaseUidDevuelve400() throws Exception {
        mvc.perform(get("/api/v1/favoritos")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/favoritos").header(FirebaseUidHeader.NOMBRE, "   "))
                .andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------- usuarios

    @Test
    void syncCreaUsuarioYLuegoDevuelve200() throws Exception {
        mvc.perform(uid(post("/api/v1/usuarios/sync"), USER_2)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.firebaseUid").value("user-2"));
        mvc.perform(uid(post("/api/v1/usuarios/sync"), USER_2)).andExpect(status().isOk());
        mvc.perform(uid(get("/api/v1/usuarios/me"), USER_2)).andExpect(status().isOk())
                .andExpect(jsonPath("$.firebaseUid").value("user-2"));
    }

    // ---------------------------------------------------------------- mascotas

    @Test
    void validacionDeMascotaDevuelve400() throws Exception {
        mvc.perform(post("/api/v1/admin/mascotas")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"tipo\":\"PERRO\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists());
    }

    @Test
    void mascotaDesactivadaDesapareceDelCatalogoPublico() throws Exception {
        long id = crearMascota("Fantasma");

        mvc.perform(delete("/api/v1/admin/mascotas/" + id)).andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/mascotas/" + id)).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- favoritos

    @Test
    void favoritosAgregarDuplicadoYQuitar() throws Exception {
        long id = crearMascota("Luna");

        mvc.perform(uid(post("/api/v1/favoritos/" + id), USER_1)).andExpect(status().isCreated());
        mvc.perform(uid(post("/api/v1/favoritos/" + id), USER_1)).andExpect(status().isConflict());
        mvc.perform(uid(get("/api/v1/favoritos"), USER_1)).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.mascotaId == " + id + ")]").exists());
        mvc.perform(uid(delete("/api/v1/favoritos/" + id), USER_1)).andExpect(status().isNoContent());
        mvc.perform(uid(delete("/api/v1/favoritos/" + id), USER_1)).andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- solicitudes

    @Test
    void flujoCompletoDeAdopcion() throws Exception {
        long mascotaId = crearMascota("Rocky");

        MvcResult creada = mvc.perform(uid(post("/api/v1/solicitudes"), USER_1)
                        .contentType(MediaType.APPLICATION_JSON).content(solicitudJson(mascotaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ENVIADA"))
                .andExpect(jsonPath("$.firebaseUid").value("user-1"))
                .andReturn();
        long solicitudId = extraerId(creada);

        // La mascota pasa a EN_PROCESO al recibir la solicitud
        mvc.perform(get("/api/v1/mascotas/" + mascotaId)).andExpect(jsonPath("$.estado").value("EN_PROCESO"));

        // Otro usuario no puede ver la solicitud ajena
        mvc.perform(uid(get("/api/v1/solicitudes/" + solicitudId), USER_2)).andExpect(status().isForbidden());
        mvc.perform(uid(get("/api/v1/solicitudes/" + solicitudId), USER_1)).andExpect(status().isOk());

        // El admin aprueba → la mascota queda ADOPTADA
        mvc.perform(patch("/api/v1/admin/solicitudes/" + solicitudId + "/estado")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"APROBADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("APROBADA"));
        mvc.perform(get("/api/v1/mascotas/" + mascotaId)).andExpect(jsonPath("$.estado").value("ADOPTADA"));

        // Nueva solicitud sobre mascota adoptada → 409
        mvc.perform(uid(post("/api/v1/solicitudes"), USER_2)
                        .contentType(MediaType.APPLICATION_JSON).content(solicitudJson(mascotaId)))
                .andExpect(status().isConflict());

        // El admin ve todas las solicitudes
        mvc.perform(get("/api/v1/admin/solicitudes").param("mascotaId", String.valueOf(mascotaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    // ---------------------------------------------------------------- helpers

    private long crearMascota(String nombre) throws Exception {
        MvcResult r = mvc.perform(post("/api/v1/admin/mascotas")
                        .contentType(MediaType.APPLICATION_JSON).content(mascotaJson(nombre)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"))
                .andReturn();
        return extraerId(r);
    }

    private static MockHttpServletRequestBuilder uid(MockHttpServletRequestBuilder builder, String firebaseUid) {
        return builder.header(FirebaseUidHeader.NOMBRE, firebaseUid);
    }

    private static long extraerId(MvcResult result) throws Exception {
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(result.getResponse().getContentAsString());
        if (!m.find()) {
            throw new IllegalStateException("La respuesta no contiene id");
        }
        return Long.parseLong(m.group(1));
    }

    private static String mascotaJson(String nombre) {
        return """
                {"nombre":"%s","tipo":"PERRO","descripcion":"Juguetón y cariñoso","edad":2}
                """.formatted(nombre);
    }

    private static String solicitudJson(long mascotaId) {
        return """
                {"mascotaId":%d,"nombres":"Ana","apellidos":"Pérez","dni":"12345678","edad":30,
                 "estadoCivil":"SOLTERA","telefono":"999888777","correo":"ana@correo.com",
                 "direccion":"Av. Siempre Viva 123","motivoAdopcion":"Tengo un patio grande"}
                """.formatted(mascotaId);
    }
}
