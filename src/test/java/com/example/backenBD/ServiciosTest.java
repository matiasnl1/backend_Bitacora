package com.example.backenBD;

import com.example.backenBD.config.DataSeeder;
import com.example.backenBD.controller.*;
import com.example.backenBD.dto.*;
import com.example.backenBD.model.*;
import com.example.backenBD.repository.*;
import com.example.backenBD.security.JwtUtils;
import com.example.backenBD.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ServiciosTest {

    @Mock UsuarioRepository usuarios;
    @Mock BitacoraRepository bitacoras;
    @Mock RegistroRepository registros;
    @Mock PasswordEncoder encoder;
    @Mock JwtUtils jwt;

    AuthService auth;
    BitacoraService bitacoraService;
    RegistroService registroService;

    UsuarioEntity docente;
    UsuarioEntity estudiante;
    BitacoraEntity bitacora;
    RegistroEntity registro;

    @BeforeEach
    void preparar() {
        auth = new AuthService(usuarios, encoder, jwt);
        bitacoraService = new BitacoraService(bitacoras, usuarios);
        registroService = new RegistroService(registros, bitacoras, usuarios);

        docente = UsuarioEntity.builder().id("11111111-1").rut("11111111-1").nombre("Profe")
                .correo("p@c.cl").contrasena("hash").rol("DOCENTE").cursoAsignado("5° Básico A").build();
        estudiante = UsuarioEntity.builder().id("33333333-3").rut("33333333-3").nombre("Alumno")
                .correo("a@c.cl").contrasena("hash").rol("ESTUDIANTE").cursoAsignado("5° Básico A").build();
        bitacora = BitacoraEntity.builder().id(1L).titulo("Titulo").descripcion("Descripcion larga")
                .fecha("01/10/2026").curso("5° Básico A").estado("PUBLICADA").docenteId("11111111-1").build();
        registro = RegistroEntity.builder().id(2L).bitacoraId(1L).estudianteId("33333333-3")
                .observacion("Observacion larga").fecha("02/10/2026").estado("PENDIENTE").build();

        when(usuarios.findById("11111111-1")).thenReturn(Optional.of(docente));
        when(usuarios.findById("33333333-3")).thenReturn(Optional.of(estudiante));
        when(bitacoras.findById(1L)).thenReturn(Optional.of(bitacora));
        when(registros.findById(2L)).thenReturn(Optional.of(registro));
        when(bitacoras.save(any(BitacoraEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(registros.save(any(RegistroEntity.class))).thenAnswer(i -> i.getArgument(0));
    }

    private UsuarioRegistrationRequest nuevo(String rut, String rol, String curso, String asignatura) {
        return new UsuarioRegistrationRequest(rut, "Nombre", "N@C.CL", "123456", rol, curso, asignatura);
    }

    private BitacoraDTOs.BitacoraCreateRequest datos(String docenteId, String curso, String estado) {
        return new BitacoraDTOs.BitacoraCreateRequest("Nuevo titulo", "Nueva descripcion", "03/10/2026",
                curso, estado, docenteId);
    }

    private static void falla(org.junit.jupiter.api.function.Executable accion) {
        assertThrows(IllegalArgumentException.class, accion);
    }

    @Test
    void login() {
        when(usuarios.findByRut("11111111-1")).thenReturn(Optional.of(docente));
        when(encoder.matches("ok", "hash")).thenReturn(true);
        when(jwt.generateToken("11111111-1", "DOCENTE")).thenReturn("token");

        var controller = new AuthController(auth, usuarios);
        var respuesta = controller.login(new LoginDTOs.LoginRequest("11.111.111-1", "ok"));
        assertEquals("token", respuesta.getBody().getToken());

        falla(() -> auth.iniciarSesion(new LoginDTOs.LoginRequest("11111111-1", "mala")));
        falla(() -> auth.iniciarSesion(new LoginDTOs.LoginRequest("nadie@c.cl", "ok")));
    }

    @Test
    void registraUsuarios() {
        var controller = new AuthController(auth, usuarios);
        var creado = controller.registrar(nuevo("11111111-1", "docente", "5° Básico A", "Inglés"));
        assertEquals(HttpStatus.CREATED, creado.getStatusCode());
        assertNull(auth.registrarUsuario(nuevo("33333333-3", "ESTUDIANTE", "5° Básico A", "x"))
                .getAsignaturaAsignada());

        falla(() -> auth.registrarUsuario(nuevo("12345678-9", "DOCENTE", "c", "a")));
        falla(() -> auth.registrarUsuario(nuevo("11111111-1", "DOCENTE", "c", null)));
        falla(() -> auth.registrarUsuario(nuevo("11111111-1", "DOCENTE", null, "a")));
        falla(() -> auth.registrarUsuario(nuevo("11111111-1", "ESTUDIANTE", " ", null)));
        falla(() -> auth.registrarUsuario(nuevo("11111111-1", "ADMIN", "c", null)));
        when(usuarios.existsByCorreo("n@c.cl")).thenReturn(true);
        falla(() -> auth.registrarUsuario(nuevo("11111111-1", "DOCENTE", "c", "a")));
        when(usuarios.existsByRut("11111111-1")).thenReturn(true);
        falla(() -> auth.registrarUsuario(nuevo("11111111-1", "DOCENTE", "c", "a")));

        when(usuarios.findAll()).thenReturn(List.of(docente, estudiante));
        assertEquals(2, controller.listarUsuarios().getBody().size());
    }

    @Test
    void crudBitacoras() {
        var controller = new BitacoraController(bitacoraService);
        when(bitacoras.filtrarBitacoras(any(), any(), any())).thenReturn(List.of(bitacora));
        assertEquals(1, controller.listar("11111111-1", "5° Básico A", "publicada").getBody().size());
        assertEquals(1, controller.listar(null, " ", null).getBody().size());
        assertEquals(1L, controller.obtenerPorId(1L).getBody().getId());

        var creada = controller.crear(datos("11111111-1", "5° Básico A", "borrador"));
        assertEquals("BORRADOR", creada.getBody().getEstado());
        assertEquals("PUBLICADA", bitacoraService.crearBitacora(datos("11111111-1", "5° Básico A", null)).getEstado());

        var editada = controller.actualizar(1L, datos("11111111-1", "5° Básico A", "cerrada"));
        assertEquals("CERRADA", editada.getBody().getEstado());
        bitacoraService.editarBitacora(1L, new BitacoraDTOs.BitacoraCreateRequest());

        controller.eliminar(1L, "11111111-1");
        verify(bitacoras).delete(bitacora);

        falla(() -> bitacoraService.buscarBitacoraPorId(9L));
        falla(() -> bitacoraService.crearBitacora(datos("99999999-9", "5° Básico A", null)));
        falla(() -> bitacoraService.crearBitacora(datos("33333333-3", "5° Básico A", null)));
        falla(() -> bitacoraService.crearBitacora(datos("11111111-1", "6° Básico A", null)));
        falla(() -> bitacoraService.editarBitacora(9L, datos(null, null, null)));
        falla(() -> bitacoraService.editarBitacora(1L, datos("22222222-2", null, null)));
        falla(() -> bitacoraService.eliminarBitacora(9L, null));
        falla(() -> bitacoraService.eliminarBitacora(1L, "22222222-2"));
    }

    @Test
    void crudRegistros() {
        var controller = new RegistroController(registroService);
        when(registros.filtrarRegistros(any(), any())).thenReturn(List.of(registro));
        assertEquals(1, controller.listar(1L, "33333333-3").getBody().size());
        assertEquals(1, controller.listar(null, null).getBody().size());

        var crear = new RegistroDTOs.RegistroCreateRequest(1L, "33333333-3", "Observacion larga", null,
                "02/10/2026", "PENDIENTE");
        assertEquals("PENDIENTE", controller.crear(crear).getBody().getEstado());

        var editar = new RegistroDTOs.RegistroUpdateRequest("33333333-3", "Texto corregido", null);
        assertEquals("Texto corregido", controller.editarEstudiante(2L, editar).getBody().getObservacion());
        controller.eliminar(2L, "33333333-3");
        verify(registros).delete(registro);

        var revisar = new RegistroDTOs.RevisionRequest("11111111-1", "revisado", "Bien");
        assertEquals("REVISADO", controller.revisar(2L, revisar).getBody().getEstado());

        // Ya revisado: no se puede editar ni eliminar
        falla(() -> registroService.editarRegistroEstudiante(2L, editar));
        falla(() -> registroService.eliminarRegistro(2L, "33333333-3"));
        falla(() -> registroService.eliminarRegistro(2L, "44444444-4"));
        falla(() -> registroService.eliminarRegistro(9L, null));
        falla(() -> registroService.editarRegistroEstudiante(9L, editar));
        falla(() -> registroService.editarRegistroEstudiante(2L,
                new RegistroDTOs.RegistroUpdateRequest("44444444-4", "Texto corregido", null)));
        falla(() -> registroService.revisarRegistro(9L, revisar));
        falla(() -> registroService.revisarRegistro(2L,
                new RegistroDTOs.RevisionRequest("22222222-2", "REVISADO", null)));

        when(registros.existsByBitacoraIdAndEstudianteId(1L, "33333333-3")).thenReturn(true);
        falla(() -> registroService.crearRegistro(crear));
        estudiante.setCursoAsignado("6° Básico A");
        falla(() -> registroService.crearRegistro(crear));
        estudiante.setRol("DOCENTE");
        falla(() -> registroService.crearRegistro(crear));
        when(usuarios.findById("33333333-3")).thenReturn(Optional.empty());
        falla(() -> registroService.crearRegistro(crear));
        bitacora.setEstado("CERRADA");
        falla(() -> registroService.crearRegistro(crear));
        when(bitacoras.findById(1L)).thenReturn(Optional.empty());
        falla(() -> registroService.crearRegistro(crear));
        falla(() -> registroService.revisarRegistro(2L, revisar));
    }

    @Test
    void cargaDatosIniciales() {
        var seeder = new DataSeeder(usuarios, bitacoras, encoder);
        when(encoder.encode(anyString())).thenReturn("hash");
        estudiante.setCursoAsignado("6.º básico A");
        when(usuarios.findById("19000003-0")).thenReturn(Optional.of(estudiante));
        when(bitacoras.findAll()).thenReturn(List.of());

        seeder.run();
        assertEquals("5° Básico A", estudiante.getCursoAsignado());
        verify(bitacoras).save(any(BitacoraEntity.class));

        bitacora.setDocenteId("19000001-0");
        bitacora.setTitulo("Bitácora de Lenguaje - Octubre");
        when(usuarios.existsById(anyString())).thenReturn(true);
        when(bitacoras.findAll()).thenReturn(List.of(bitacora));
        seeder.run();
        verify(bitacoras, times(1)).save(any(BitacoraEntity.class));
    }
}
