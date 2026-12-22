package com.censoms;

import com.censoms.dto.PersonaRequest;
import com.censoms.dto.LegajoRequest;
import com.censoms.dto.LegajoAdicionalRequest;
import com.censoms.dto.NovedadRequest;
import com.censoms.domain.Adicional;
import com.censoms.domain.Funcion;
import com.censoms.domain.HistorialLaboral;
import com.censoms.domain.UdoPresupuestaria;
import com.censoms.domain.Persona;
import com.censoms.domain.TipoNovedad;
import com.censoms.domain.TipoAdicional;
import com.censoms.domain.Titulo;
import com.censoms.domain.Usuario;
import com.censoms.repository.FuncionRepository;
import com.censoms.repository.HistorialLaboralRepository;
import com.censoms.repository.AdicionalRepository;
import com.censoms.repository.LegajoAdicionalRepository;
import com.censoms.repository.LegajoRepository;
import com.censoms.repository.NovedadRepository;
import com.censoms.repository.PersonaRepository;
import com.censoms.repository.RolRepository;
import com.censoms.repository.TipoNovedadRepository;
import com.censoms.repository.TipoAdicionalRepository;
import com.censoms.repository.TrasladoUdoRepository;
import com.censoms.repository.TituloRepository;
import com.censoms.repository.UdoPresupuestariaRepository;
import com.censoms.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(authorities = {"ROLE_ADMIN", "PERSONAS_READ", "PERSONAS_WRITE", "PERSONAS_DELETE"})
class PersonaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PersonaRepository repository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private LegajoRepository legajoRepository;

    @Autowired
    private AdicionalRepository adicionalRepository;

    @Autowired
    private TipoAdicionalRepository tipoAdicionalRepository;

    @Autowired
    private LegajoAdicionalRepository legajoAdicionalRepository;

    @Autowired
    private FuncionRepository funcionRepository;

    @Autowired
    private TituloRepository tituloRepository;

    @Autowired
    private NovedadRepository novedadRepository;

    @Autowired
    private HistorialLaboralRepository historialLaboralRepository;

    @Autowired
    private TrasladoUdoRepository trasladoUdoRepository;

    @Autowired
    private TipoNovedadRepository tipoNovedadRepository;

    @Autowired
    private UdoPresupuestariaRepository udoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @BeforeEach
    void limpiar() {
        novedadRepository.deleteAll();
        trasladoUdoRepository.deleteAll();
        historialLaboralRepository.deleteAll();
        legajoAdicionalRepository.deleteAll();
        legajoRepository.deleteAll();
        repository.deleteAll();
        tipoAdicionalRepository.deleteAll();
        adicionalRepository.deleteAll();
        funcionRepository.deleteAll();
        tituloRepository.deleteAll();
        tipoNovedadRepository.deleteAll();
    }

    @Test
    @WithAnonymousUser
    void iniciarSesionConNombreDeUsuario() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"Admin123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void cicloCompletoDeAltaConsultaYBorrado() throws Exception {
        PersonaRequest request = new PersonaRequest();
        request.setApellidoNombre("López, Ana");
        request.setDni("12345678");
        request.setCuil("20123456789");
        request.setSexo("F");
        request.setFechaNacimiento(LocalDate.of(1990, 5, 20));

        MvcResult resultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dni").value("12345678"))
                .andReturn();

        JsonNode cuerpo = objectMapper.readTree(resultado.getResponse().getContentAsString());
        long id = cuerpo.get("idPersona").asLong();

        mockMvc.perform(get("/api/personas/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apellidoNombre").value("López, Ana"))
                .andExpect(jsonPath("$.dni").value("12345678"))
                .andExpect(jsonPath("$.cuil").value("20123456789"))
                .andExpect(jsonPath("$.sexo").value("F"))
                .andExpect(jsonPath("$.fechaNacimiento").value("1990-05-20"));

        mockMvc.perform(get("/api/personas/dni/{dni}", "12345678"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/personas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idPersona").value(id));

        mockMvc.perform(get("/api/personas/{id}", 9999))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/personas/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void rechazaSolicitudSinCamposObligatorios() throws Exception {
        mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.apellidoNombre").exists());
    }

    @Test
    @WithMockUser(authorities = {"ROLE_ADMIN", "PERSONAS_READ", "PERSONAS_DELETE"})
    void usuarioSinPermisoDeEscrituraNoPuedeCrearPersonas() throws Exception {
        Persona persona = repository.save(new Persona("Persona para borrar", "99887766"));

        mockMvc.perform(delete("/api/personas/{id}", persona.getIdPersona()))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertFalse(repository.existsById(persona.getIdPersona()));

        PersonaRequest request = new PersonaRequest();
        request.setApellidoNombre("Persona sin permiso de alta");
        request.setDni("88776655");
        mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void asignaPermisosDeLecturaEscrituraYBorradoAlUsuarioComun() {
        com.censoms.domain.Rol usuario = rolRepository.findByCodigo("USUARIO").orElseThrow();
        java.util.Set<String> permisosUsuario = usuario.getPermisos().stream()
                .map(com.censoms.domain.Permiso::getCodigo)
                .collect(java.util.stream.Collectors.toSet());
        org.junit.jupiter.api.Assertions.assertTrue(permisosUsuario.contains("PERSONAS_DELETE"));
        org.junit.jupiter.api.Assertions.assertTrue(permisosUsuario.contains("PERSONAS_WRITE"));

        com.censoms.domain.Rol admin = rolRepository.findByCodigo("ADMIN").orElseThrow();
        org.junit.jupiter.api.Assertions.assertTrue(admin.getPermisos().stream()
                .anyMatch(permiso -> permiso.getCodigo().equals("PERSONAS_DELETE")));
    }

    @Test
    @WithMockUser(username = "usuario-planilla",
            authorities = {"PERSONAS_READ", "PERSONAS_WRITE", "PERSONAS_DELETE"})
    void usuarioComunPuedeCrearYEditarPersonasDentroDeSuUdo() throws Exception {
        UdoPresupuestaria udo = new UdoPresupuestaria();
        udo.setCodigo("TEST-" + System.nanoTime());
        udo.setDescripcion("UDO de prueba");
        udo = udoRepository.save(udo);

        Usuario usuario = new Usuario();
        usuario.setUsername("usuario-planilla");
        usuario.setPasswordHash("test-password-hash");
        usuario.setUdo(udo);
        usuarioRepository.save(usuario);

        PersonaRequest alta = new PersonaRequest();
        alta.setApellidoNombre("Persona de prueba");
        alta.setDni("87654321");
        LegajoRequest legajo = new LegajoRequest();
        legajo.setIdUdo(udo.getIdUdo());
        alta.setLegajo(legajo);

        MvcResult altaResultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alta)))
                .andExpect(status().isCreated())
                .andReturn();
        long idPersona = objectMapper.readTree(altaResultado.getResponse().getContentAsString())
                .get("idPersona").asLong();

        PersonaRequest edicion = new PersonaRequest();
        edicion.setApellidoNombre("Persona editada");
        edicion.setDni("87654321");
        legajo.setAfectado(true);
        legajo.setControlado(true);
        edicion.setLegajo(legajo);
        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edicion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.apellidoNombre").value("Persona editada"));
        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.afectado").value(true))
                .andExpect(jsonPath("$.controlado").value(true))
                .andExpect(jsonPath("$.controladoAt").isNotEmpty());
    }

    @Test
    void cambioDeUdoAfectadoRequiereVerificacionYRegistraElMovimientoAlAceptar() throws Exception {
        UdoPresupuestaria udoAnterior = guardarUdo("HISTORIAL-ANTERIOR");
        UdoPresupuestaria udoNueva = guardarUdo("HISTORIAL-NUEVA");

        PersonaRequest alta = new PersonaRequest();
        alta.setApellidoNombre("Persona trasladada");
        alta.setDni("76543210");
        LegajoRequest legajoInicial = new LegajoRequest();
        legajoInicial.setIdUdo(udoAnterior.getIdUdo());
        legajoInicial.setAfectado(false);
        alta.setLegajo(legajoInicial);
        MvcResult resultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alta)))
                .andExpect(status().isCreated())
                .andReturn();
        long idPersona = objectMapper.readTree(resultado.getResponse().getContentAsString())
                .get("idPersona").asLong();
        com.censoms.domain.Legajo legajoControlado = legajoRepository
                .findFirstByPersona_IdPersonaOrderByIdLegajoDesc(idPersona)
                .orElseThrow();
        legajoControlado.setControlado(true);
        legajoControlado.setControladoAt(LocalDateTime.now());
        legajoRepository.save(legajoControlado);

        PersonaRequest edicion = new PersonaRequest();
        edicion.setApellidoNombre("Persona trasladada");
        edicion.setDni("76543210");
        LegajoRequest legajoActualizado = new LegajoRequest();
        legajoActualizado.setIdUdo(udoNueva.getIdUdo());
        legajoActualizado.setAfectado(true);
        edicion.setLegajo(legajoActualizado);
        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edicion)))
                .andExpect(status().isBadRequest());

        com.censoms.domain.Legajo legajoAnterior = legajoRepository
                .findFirstByPersona_IdPersonaOrderByIdLegajoDesc(idPersona)
                .orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(udoAnterior.getIdUdo(), legajoAnterior.getUdo().getIdUdo());
        org.junit.jupiter.api.Assertions.assertTrue(legajoAnterior.isControlado());

        MvcResult solicitudResultado = mockMvc.perform(post("/api/legajos/traslados/persona/{idPersona}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                java.util.Map.of(
                                        "idUdoDestino", udoNueva.getIdUdo(),
                                        "afectado", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.udoAnterior").value(
                        udoAnterior.getCodigo() + " - HISTORIAL-ANTERIOR"))
                .andExpect(jsonPath("$.udoActual").value(
                        udoNueva.getCodigo() + " - HISTORIAL-NUEVA"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andReturn();
        long idTraslado = objectMapper.readTree(solicitudResultado.getResponse().getContentAsString())
                .get("idTraslado").asLong();

        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.afectado").value(true))
                .andExpect(jsonPath("$.controlado").value(false))
                .andExpect(jsonPath("$.udo.idUdo").value(udoAnterior.getIdUdo()));
        mockMvc.perform(get("/api/legajos/traslados/pendientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idPersona").value(idPersona))
                .andExpect(jsonPath("$[0].udoAnterior").value(
                        udoAnterior.getCodigo() + " - HISTORIAL-ANTERIOR"))
                .andExpect(jsonPath("$[0].udoActual").value(
                        udoNueva.getCodigo() + " - HISTORIAL-NUEVA"));

        mockMvc.perform(post("/api/legajos/traslados/{idTraslado}/decision", idTraslado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"aceptado\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ACEPTADO"));

        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.controlado").value(false))
                .andExpect(jsonPath("$.udo.idUdo").value(udoNueva.getIdUdo()))
                .andExpect(jsonPath("$.udoAnterior.idUdo").value(udoAnterior.getIdUdo()));
        mockMvc.perform(get("/api/legajos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].afectado").value(true))
                .andExpect(jsonPath("$[0].udo.idUdo").value(udoNueva.getIdUdo()))
                .andExpect(jsonPath("$[0].udoAnterior.idUdo").value(udoAnterior.getIdUdo()));

        List<HistorialLaboral> movimientos = historialLaboralRepository.findAll();
        org.junit.jupiter.api.Assertions.assertEquals(2, movimientos.size());
        HistorialLaboral movimiento = movimientos.get(movimientos.size() - 1);
        org.junit.jupiter.api.Assertions.assertEquals("CAMBIO_UDO_AFECTADO", movimiento.getMovimiento());
        org.junit.jupiter.api.Assertions.assertEquals(
                udoAnterior.getIdUdo(),
                leerDatosHistorial(movimiento.getDatosAnteriores()).get("idUdo").asLong());
        org.junit.jupiter.api.Assertions.assertEquals(
                udoNueva.getIdUdo(),
                leerDatosHistorial(movimiento.getDatosNuevos()).get("idUdo").asLong());

        mockMvc.perform(delete("/api/personas/{id}", idPersona))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(historialLaboralRepository.findAll().isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(trasladoUdoRepository.findAll().isEmpty());
    }

    private JsonNode leerDatosHistorial(String datos) throws Exception {
        JsonNode node = objectMapper.readTree(datos);
        return node.isTextual() ? objectMapper.readTree(node.asText()) : node;
    }

    private UdoPresupuestaria guardarUdo(String codigo) {
        UdoPresupuestaria udo = new UdoPresupuestaria();
        udo.setCodigo(codigo + "-" + System.nanoTime());
        udo.setDescripcion(codigo);
        return udoRepository.save(udo);
    }

    @Test
    @WithMockUser(authorities = {"PERSONAS_READ"})
    void usuarioConPermisoDeLecturaPuedeCargarCatalogosDePlanilla() throws Exception {
        mockMvc.perform(get("/api/agrupamientos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/funciones")).andExpect(status().isOk());
        mockMvc.perform(get("/api/relaciones-laborales")).andExpect(status().isOk());
        mockMvc.perform(get("/api/tipos-novedad")).andExpect(status().isOk());
        mockMvc.perform(get("/api/titulos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/escalafones")).andExpect(status().isOk());
    }

    @Test
    void guardaYConsultaDatosDelLegajoConLaPersona() throws Exception {
        Funcion funcion = new Funcion();
        funcion.setDescripcion("Enfermería");
        funcion = funcionRepository.save(funcion);
        Titulo titulo = new Titulo();
        titulo.setDescripcion("Licenciatura en Enfermería");
        titulo = tituloRepository.save(titulo);

        PersonaRequest request = new PersonaRequest();
        request.setApellidoNombre("Pérez, Laura");
        request.setDni("87654321");
        LegajoRequest legajo = new LegajoRequest();
        legajo.setIdFuncion(funcion.getIdFuncion());
        legajo.setIdTitulo(titulo.getIdTitulo());
        legajo.setFechaDesde(LocalDate.of(2012, 7, 20));
        request.setLegajo(legajo);

        MvcResult resultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        long idPersona = objectMapper.readTree(resultado.getResponse().getContentAsString())
                .get("idPersona").asLong();

        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.funcion.idFuncion").value(funcion.getIdFuncion()))
                .andExpect(jsonPath("$.titulo.idTitulo").value(titulo.getIdTitulo()))
                .andExpect(jsonPath("$.fechaDesde").value("2012-07-20"));

        mockMvc.perform(get("/api/legajos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].funcion.descripcion").value("Enfermería"))
                .andExpect(jsonPath("$[0].titulo.descripcion").value("Licenciatura en Enfermería"));

        mockMvc.perform(delete("/api/personas/{id}", idPersona))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(legajoRepository.findAll().isEmpty());
    }

    @Test
    void guardaYActualizaFechaDeBajaDelLegajo() throws Exception {
        PersonaRequest alta = new PersonaRequest();
        alta.setApellidoNombre("Gómez, Ana");
        alta.setDni("34567890");
        LegajoRequest legajo = new LegajoRequest();
        legajo.setFechaDesde(LocalDate.of(2020, 3, 1));
        legajo.setFechaHasta(LocalDate.of(2024, 5, 15));
        alta.setLegajo(legajo);

        MvcResult resultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alta)))
                .andExpect(status().isCreated())
                .andReturn();
        long idPersona = objectMapper.readTree(resultado.getResponse().getContentAsString())
                .get("idPersona").asLong();

        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaDesde").value("2020-03-01"))
                .andExpect(jsonPath("$.fechaHasta").value("2024-05-15"));

        PersonaRequest actualizacion = new PersonaRequest();
        actualizacion.setApellidoNombre("Gómez, Ana");
        actualizacion.setDni("34567890");
        LegajoRequest legajoActualizado = new LegajoRequest();
        legajoActualizado.setFechaDesde(LocalDate.of(2020, 3, 1));
        legajoActualizado.setFechaHasta(LocalDate.of(2025, 1, 31));
        actualizacion.setLegajo(legajoActualizado);

        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizacion)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaHasta").value("2025-01-31"));

        LegajoRequest bajaInvalida = new LegajoRequest();
        bajaInvalida.setFechaDesde(LocalDate.of(2020, 3, 1));
        bajaInvalida.setFechaHasta(LocalDate.of(2019, 1, 1));
        actualizacion.setLegajo(bajaInvalida);

        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizacion)))
                .andExpect(status().isBadRequest());

        LegajoRequest sinBaja = new LegajoRequest();
        sinBaja.setFechaDesde(LocalDate.of(2020, 3, 1));
        actualizacion.setLegajo(sinBaja);

        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizacion)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaHasta").doesNotExist());
    }

    @Test
    void guardaActualizaYEliminaMultiplesCategoriasDeAdicionales() throws Exception {
        Adicional mayorHorario = crearAdicional("Mayor Horario");
        Adicional titulo = crearAdicional("Adicional por título");
        Adicional jefatura = crearAdicional("Adicional por jefatura");
        TipoAdicional tipoMayorHorario = crearTipoAdicional(
                mayorHorario, "Mayor Horario 50%");

        PersonaRequest alta = new PersonaRequest();
        alta.setApellidoNombre("Suárez, Marina");
        alta.setDni("23456789");
        LegajoRequest legajo = new LegajoRequest();
        legajo.setAdicionales(List.of(
                asignacionAdicional(mayorHorario, tipoMayorHorario),
                asignacionAdicional(titulo, null)));
        alta.setLegajo(legajo);

        MvcResult altaResultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alta)))
                .andExpect(status().isCreated())
                .andReturn();
        long idPersona = objectMapper.readTree(altaResultado.getResponse().getContentAsString())
                .get("idPersona").asLong();

        String adicionalesGuardados = mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adicionales.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        org.junit.jupiter.api.Assertions.assertTrue(adicionalesGuardados.contains("Mayor Horario"));
        org.junit.jupiter.api.Assertions.assertTrue(adicionalesGuardados.contains("Adicional por título"));
        org.junit.jupiter.api.Assertions.assertTrue(adicionalesGuardados.contains("Mayor Horario 50%"));

        LegajoRequest actualizado = new LegajoRequest();
        actualizado.setAdicionales(List.of(asignacionAdicional(jefatura, null)));
        PersonaRequest edicion = new PersonaRequest();
        edicion.setApellidoNombre("Suárez, Marina");
        edicion.setDni("23456789");
        edicion.setLegajo(actualizado);
        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edicion)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adicionales.length()").value(1))
                .andExpect(jsonPath("$.adicionales[0].adicional.idAdicional").value(jefatura.getIdAdicional()))
                .andExpect(jsonPath("$.adicionales[0].tipoAdicional").doesNotExist());

        LegajoRequest sinAdicionales = new LegajoRequest();
        sinAdicionales.setAdicionales(List.of());
        edicion.setLegajo(sinAdicionales);
        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edicion)))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/legajos/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adicionales.length()").value(0));

        mockMvc.perform(delete("/api/personas/{id}", idPersona))
                .andExpect(status().isNoContent());
    }

    @Test
    void rechazaCategoriasDeAdicionalesDuplicadas() throws Exception {
        Adicional adicional = crearAdicional("Adicional repetido");
        LegajoRequest legajo = new LegajoRequest();
        legajo.setAdicionales(List.of(
                asignacionAdicional(adicional, null),
                asignacionAdicional(adicional, null)));
        PersonaRequest request = new PersonaRequest();
        request.setApellidoNombre("Persona con adicional duplicado");
        request.setDni("34567890");
        request.setLegajo(legajo);

        mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void requiereSeleccionarUnTipoCuandoSeAgregaMayorHorario() throws Exception {
        Adicional adicional = crearAdicional("Mayor Horario con tipo obligatorio");
        crearTipoAdicional(adicional, "Tipo obligatorio");
        LegajoRequest legajo = new LegajoRequest();
        legajo.setAdicionales(List.of(asignacionAdicional(adicional, null)));
        PersonaRequest request = new PersonaRequest();
        request.setApellidoNombre("Persona sin tipo de adicional");
        request.setDni("45678901");
        request.setLegajo(legajo);

        mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazaTipoQueNoPerteneceAlAdicionalSeleccionado() throws Exception {
        Adicional mayorHorario = crearAdicional("Mayor Horario");
        Adicional titulo = crearAdicional("Título");
        TipoAdicional tipoMayorHorario = crearTipoAdicional(mayorHorario, "Mayor Horario 50%");
        LegajoRequest legajo = new LegajoRequest();
        legajo.setAdicionales(List.of(asignacionAdicional(titulo, tipoMayorHorario)));
        PersonaRequest request = new PersonaRequest();
        request.setApellidoNombre("Persona con tipo de adicional ajeno");
        request.setDni("56789012");
        request.setLegajo(legajo);

        mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = {"CATALOGO_WRITE", "ROLES_WRITE"})
    void administraCatalogosDeAdicionalYTipoDesdeDatosMaestros() throws Exception {
        MvcResult adicionalResultado = mockMvc.perform(post("/api/adicionales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"descripcion\":\"Adicional de prueba\",\"estado\":true}"))
                .andExpect(status().isCreated())
                .andReturn();
        long idAdicional = objectMapper.readTree(adicionalResultado.getResponse().getContentAsString())
                .get("idAdicional").asLong();

        MvcResult tipoResultado = mockMvc.perform(post("/api/tipos-adicionales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idAdicional\":" + idAdicional
                                + ",\"descripcion\":\"Tipo de prueba\",\"estado\":true}"))
                .andExpect(status().isCreated())
                .andReturn();
        long idTipo = objectMapper.readTree(tipoResultado.getResponse().getContentAsString())
                .get("idTipoAdicional").asLong();

        mockMvc.perform(get("/api/tipos-adicionales"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].adicional.idAdicional").value(idAdicional));
        mockMvc.perform(delete("/api/tipos-adicionales/{id}", idTipo))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/adicionales/{id}", idAdicional))
                .andExpect(status().isNoContent());
    }

    private Adicional crearAdicional(String descripcion) {
        Adicional adicional = new Adicional();
        adicional.setDescripcion(descripcion);
        return adicionalRepository.save(adicional);
    }

    private TipoAdicional crearTipoAdicional(Adicional adicional, String descripcion) {
        TipoAdicional tipo = new TipoAdicional();
        tipo.setAdicional(adicional);
        tipo.setDescripcion(descripcion);
        return tipoAdicionalRepository.save(tipo);
    }

    private LegajoAdicionalRequest asignacionAdicional(Adicional adicional, TipoAdicional tipo) {
        LegajoAdicionalRequest request = new LegajoAdicionalRequest();
        request.setIdAdicional(adicional.getIdAdicional());
        if (tipo != null) {
            request.setIdTipoAdicional(tipo.getIdTipoAdicional());
        }
        return request;
    }

    @Test
    void registraVariasNovedadesYCalculaDiasCalendarioIncluyendoAmbasFechas() throws Exception {
        TipoNovedad tipo = new TipoNovedad();
        tipo.setDescripcion("Licencia");
        tipo = tipoNovedadRepository.save(tipo);

        NovedadRequest primera = new NovedadRequest();
        primera.setIdTipoNovedad(tipo.getIdTipoNovedad());
        primera.setFechaDesde(LocalDate.of(2026, 2, 10));
        primera.setFechaHasta(LocalDate.of(2026, 2, 12));
        primera.setObservaciones("Licencia anual");

        NovedadRequest segunda = new NovedadRequest();
        segunda.setIdTipoNovedad(tipo.getIdTipoNovedad());
        segunda.setFechaDesde(LocalDate.of(2026, 3, 5));
        segunda.setFechaHasta(LocalDate.of(2026, 3, 5));
        segunda.setObservaciones("Día particular");

        PersonaRequest request = new PersonaRequest();
        request.setApellidoNombre("Gómez, Julia");
        request.setDni("11223344");
        request.setNovedades(List.of(primera, segunda));

        MvcResult resultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        long idPersona = objectMapper.readTree(resultado.getResponse().getContentAsString())
                .get("idPersona").asLong();
        List<com.censoms.domain.Novedad> guardadas = novedadRepository.findAll().stream()
                .sorted(Comparator.comparing(com.censoms.domain.Novedad::getFechaDesde))
                .toList();
        org.junit.jupiter.api.Assertions.assertEquals(2, guardadas.size());
        org.junit.jupiter.api.Assertions.assertEquals(3, guardadas.get(0).getDias());
        org.junit.jupiter.api.Assertions.assertEquals(primera.getFechaDesde(), guardadas.get(0).getFechaDesde());
        org.junit.jupiter.api.Assertions.assertEquals(primera.getFechaHasta(), guardadas.get(0).getFechaHasta());
        org.junit.jupiter.api.Assertions.assertEquals(1, guardadas.get(1).getDias());
        org.junit.jupiter.api.Assertions.assertEquals(segunda.getFechaDesde(), guardadas.get(1).getFechaDesde());
        org.junit.jupiter.api.Assertions.assertEquals(segunda.getFechaHasta(), guardadas.get(1).getFechaHasta());

        mockMvc.perform(get("/api/novedades/persona/{idPersona}", idPersona))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipoNovedad").value("Licencia"))
                .andExpect(jsonPath("$[0].fechaDesde").value("2026-02-10"))
                .andExpect(jsonPath("$[0].dias").value(3))
                .andExpect(jsonPath("$[0].observaciones").value("Licencia anual"))
                .andExpect(jsonPath("$[1].dias").value(1));

        mockMvc.perform(delete("/api/personas/{id}", idPersona))
                .andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(novedadRepository.findAll().isEmpty());
    }

    @Test
    void actualizaAgregaYEliminaNovedadesAlActualizarUnaPersona() throws Exception {
        TipoNovedad tipo = new TipoNovedad();
        tipo.setDescripcion("Licencia");
        tipo = tipoNovedadRepository.save(tipo);

        NovedadRequest inicial = new NovedadRequest();
        inicial.setIdTipoNovedad(tipo.getIdTipoNovedad());
        inicial.setFechaDesde(LocalDate.of(2026, 1, 10));
        inicial.setFechaHasta(LocalDate.of(2026, 1, 12));
        inicial.setObservaciones("Original");
        NovedadRequest aEliminar = new NovedadRequest();
        aEliminar.setIdTipoNovedad(tipo.getIdTipoNovedad());
        aEliminar.setFechaDesde(LocalDate.of(2026, 2, 1));
        aEliminar.setFechaHasta(LocalDate.of(2026, 2, 2));

        PersonaRequest alta = new PersonaRequest();
        alta.setApellidoNombre("Gómez, Julia");
        alta.setDni("11223344");
        alta.setNovedades(List.of(inicial, aEliminar));
        MvcResult altaResultado = mockMvc.perform(post("/api/personas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alta)))
                .andExpect(status().isCreated())
                .andReturn();
        long idPersona = objectMapper.readTree(altaResultado.getResponse().getContentAsString())
                .get("idPersona").asLong();

        List<com.censoms.domain.Novedad> iniciales = novedadRepository.findAll().stream()
                .sorted(Comparator.comparing(com.censoms.domain.Novedad::getFechaDesde))
                .toList();
        long idInicial = iniciales.get(0).getIdNovedad();

        NovedadRequest modificada = new NovedadRequest();
        modificada.setIdNovedad(idInicial);
        modificada.setIdTipoNovedad(tipo.getIdTipoNovedad());
        modificada.setFechaDesde(LocalDate.of(2026, 1, 11));
        modificada.setFechaHasta(LocalDate.of(2026, 1, 15));
        modificada.setObservaciones("Actualizada");
        NovedadRequest nueva = new NovedadRequest();
        nueva.setIdTipoNovedad(tipo.getIdTipoNovedad());
        nueva.setFechaDesde(LocalDate.of(2026, 3, 1));
        nueva.setFechaHasta(LocalDate.of(2026, 3, 1));

        PersonaRequest edicion = new PersonaRequest();
        edicion.setApellidoNombre("Gómez, Julia");
        edicion.setDni("11223344");
        edicion.setNovedades(List.of(modificada, nueva));
        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(edicion)))
                .andExpect(status().isOk());

        List<com.censoms.domain.Novedad> actualizadas = novedadRepository.findAll();
        org.junit.jupiter.api.Assertions.assertEquals(2, actualizadas.size());
        com.censoms.domain.Novedad guardada = actualizadas.stream()
                .filter(novedad -> novedad.getIdNovedad().equals(idInicial))
                .findFirst()
                .orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 1, 11), guardada.getFechaDesde());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 1, 15), guardada.getFechaHasta());
        org.junit.jupiter.api.Assertions.assertEquals("Actualizada", guardada.getObservaciones());

        PersonaRequest eliminarTodas = new PersonaRequest();
        eliminarTodas.setApellidoNombre("Gómez, Julia");
        eliminarTodas.setDni("11223344");
        eliminarTodas.setNovedades(List.of());
        mockMvc.perform(put("/api/personas/{id}", idPersona)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(eliminarTodas)))
                .andExpect(status().isOk());
        org.junit.jupiter.api.Assertions.assertTrue(novedadRepository.findAll().isEmpty());
    }
}
