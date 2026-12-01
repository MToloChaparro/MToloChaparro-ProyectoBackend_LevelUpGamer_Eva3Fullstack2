package cl.duoc.tienda.controller;

import cl.duoc.tienda.model.Rol;
import cl.duoc.tienda.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Prueba la cadena de seguridad completa (filtro JWT + reglas por rol) con H2 en memoria.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:tienda_api_test;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.jwt.secret=clave-secreta-solo-para-pruebas-de-al-menos-32-caracteres",
    "app.seed.admin.password=Adm1n#2026",
    "app.seed.vendedor.password=Vend#2026!"
})
class SeguridadApiTest {

    @Autowired private MockMvc mvc;
    @Autowired private JwtService jwt;

    private String bearer(String correo, Rol rol) {
        return "Bearer " + jwt.accessToken(correo, rol);
    }

    // ---------- Rutas publicas ----------

    @Test
    void listarProductos_EsPublico() throws Exception {
        mvc.perform(get("/api/v1/productos")).andExpect(status().isOk());
    }

    @Test
    void listarCategorias_EsPublico_YTraeLasSembradas() throws Exception {
        mvc.perform(get("/api/v1/categorias"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nombre").exists());
    }

    // ---------- Escritura de productos: solo ADMINISTRADOR ----------

    @Test
    void crearProducto_SinToken_Devuelve401() throws Exception {
        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void crearProducto_ComoCliente_Devuelve403() throws Exception {
        mvc.perform(post("/api/v1/productos")
                .header("Authorization", bearer("cliente@duoc.cl", Rol.CLIENTE))
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void crearProducto_ComoVendedor_Devuelve403() throws Exception {
        mvc.perform(post("/api/v1/productos")
                .header("Authorization", bearer("vendedor@duoc.cl", Rol.VENDEDOR))
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void crearProducto_ComoAdminConBodyInvalido_Devuelve400ConErroresPorCampo() throws Exception {
        mvc.perform(post("/api/v1/productos")
                .header("Authorization", bearer("admin@duoc.cl", Rol.ADMINISTRADOR))
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Error de validación"))
            .andExpect(jsonPath("$.errors.codigo").exists())
            .andExpect(jsonPath("$.errors.nombre").exists());
    }

    // ---------- Ordenes ----------

    @Test
    void listarOrdenes_ComoVendedor_Devuelve200() throws Exception {
        mvc.perform(get("/api/v1/ordenes").header("Authorization", bearer("vendedor@duoc.cl", Rol.VENDEDOR)))
            .andExpect(status().isOk());
    }

    @Test
    void listarOrdenes_ComoCliente_Devuelve403() throws Exception {
        mvc.perform(get("/api/v1/ordenes").header("Authorization", bearer("cliente@duoc.cl", Rol.CLIENTE)))
            .andExpect(status().isForbidden());
    }

    @Test
    void cambiarEstadoOrden_ComoVendedor_Devuelve403() throws Exception {
        mvc.perform(patch("/api/v1/ordenes/1/estado")
                .header("Authorization", bearer("vendedor@duoc.cl", Rol.VENDEDOR))
                .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ENVIADA\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void cambiarEstadoOrden_ComoAdminSobreOrdenInexistente_Devuelve404() throws Exception {
        mvc.perform(patch("/api/v1/ordenes/9999/estado")
                .header("Authorization", bearer("admin@duoc.cl", Rol.ADMINISTRADOR))
                .contentType(MediaType.APPLICATION_JSON).content("{\"estado\":\"ENVIADA\"}"))
            .andExpect(status().isNotFound());
    }

    // ---------- Autenticacion ----------

    @Test
    void login_ConCredencialesDelAdminSembrado_DevuelveTokens() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"admin@duoc.cl\",\"password\":\"Adm1n#2026\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.refreshToken").isNotEmpty())
            .andExpect(jsonPath("$.usuario.rol").value("ADMINISTRADOR"));
    }

    @Test
    void login_ConPasswordIncorrecta_Devuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"admin@duoc.cl\",\"password\":\"incorrecta\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void me_ConTokenValido_DevuelveElUsuario() throws Exception {
        mvc.perform(get("/api/v1/auth/me").header("Authorization", bearer("admin@duoc.cl", Rol.ADMINISTRADOR)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.correo").value("admin@duoc.cl"))
            .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"));
    }

    @Test
    void me_SinToken_Devuelve401() throws Exception {
        mvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void me_ConTokenManipulado_Devuelve401() throws Exception {
        String tokenValido = jwt.accessToken("admin@duoc.cl", Rol.ADMINISTRADOR);
        String[] partes = tokenValido.split("\\.");
        String firmaAlterada = partes[2].charAt(0) == 'A'
            ? "B" + partes[2].substring(1)
            : "A" + partes[2].substring(1);
        String tokenManipulado = partes[0] + "." + partes[1] + "." + firmaAlterada;

        mvc.perform(get("/api/v1/auth/me")
                .header("Authorization", "Bearer " + tokenManipulado))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void me_ConRefreshTokenComoAccessToken_Devuelve401() throws Exception {
        String refresh = jwt.refreshToken("admin@duoc.cl", Rol.ADMINISTRADOR);
        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer " + refresh))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void register_ConCorreoNoPermitido_Devuelve400() throws Exception {
        String body = "{\"run\":\"111111111\",\"nombre\":\"Ana\",\"apellidos\":\"Soto\","
            + "\"correo\":\"ana@hotmail.com\",\"password\":\"clave12\",\"direccion\":\"Calle 1\"}";
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.correo").exists());
    }

    @Test
    void register_ConRunValido_CreaClienteQuePuedeIniciarSesion() throws Exception {
        String registro = "{\"run\":\"190110222\",\"nombre\":\"Ana\",\"apellidos\":\"Soto\","
            + "\"correo\":\"cliente.registro@gmail.com\",\"password\":\"clave12\","
            + "\"direccion\":\"Calle 1\"}";

        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(registro))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"))
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.refreshToken").isNotEmpty());

        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correo\":\"cliente.registro@gmail.com\",\"password\":\"clave12\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.usuario.correo").value("cliente.registro@gmail.com"))
            .andExpect(jsonPath("$.usuario.rol").value("CLIENTE"));
    }
}
