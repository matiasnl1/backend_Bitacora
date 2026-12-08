package com.example.backenBD;

import com.example.backenBD.controller.MobileController;
import com.example.backenBD.model.*;
import com.example.backenBD.repository.*;
import com.example.backenBD.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MobileControllerTest {

    static final String DOC = "Bearer doc";
    static final String EST = "Bearer est";

    @Mock UsuarioRepository usuarios;
    @Mock BitacoraRepository bitacoras;
    @Mock RegistroRepository registros;
    @Mock EvidenciaRepository evidencias;
    @Mock JwtUtils jwt;

    MobileController api;
    UsuarioEntity estudiante;
    BitacoraEntity bitacora;
    RegistroEntity registro;
    EvidenciaEntity evidencia;

    @BeforeEach
    void preparar() {
        api = new MobileController(usuarios, bitacoras, registros, evidencias, jwt);
        var docente = UsuarioEntity.builder().id("D").rut("D").rol("DOCENTE").build();
        estudiante = UsuarioEntity.builder().id("E").rut("E").rol("ESTUDIANTE")
                .cursoAsignado("5° Básico A").build();
        bitacora = BitacoraEntity.builder().id(1L).titulo("T").curso("5° Básico A")
                .estado("PUBLICADA").docenteId("D").build();
        registro = RegistroEntity.builder().id(2L).bitacoraId(1L).estudianteId("E")
                .observacion("o").estado("BORRADOR").build();
        evidencia = new EvidenciaEntity();
        evidencia.setId(3L);
        evidencia.setRegistroId(2L);
        evidencia.setNombreArchivo("foto.png");
        evidencia.setImagen(new byte[]{1, 2, 3});

        when(jwt.subject("doc")).thenReturn("D");
        when(jwt.subject("est")).thenReturn("E");
        when(usuarios.findByRut("D")).thenReturn(Optional.of(docente));
        when(usuarios.findByRut("E")).thenReturn(Optional.of(estudiante));
        when(bitacoras.findById(1L)).thenReturn(Optional.of(bitacora));
        when(bitacoras.lockById(1L)).thenReturn(Optional.of(bitacora));
        when(bitacoras.findAll()).thenReturn(List.of(bitacora));
        when(bitacoras.save(any(BitacoraEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(registros.findById(2L)).thenReturn(Optional.of(registro));
        when(registros.lockById(2L)).thenReturn(Optional.of(registro));
        when(registros.findAll()).thenReturn(List.of(registro));
        when(registros.saveAndFlush(any(RegistroEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(evidencias.findById(3L)).thenReturn(Optional.of(evidencia));
        when(evidencias.findByRegistroId(2L)).thenReturn(List.of(evidencia));
        when(evidencias.save(any(EvidenciaEntity.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static Map<String, Object> mapa(Object... pares) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < pares.length; i += 2) m.put((String) pares[i], pares[i + 1]);
        return m;
    }

    private static Map<String, Object> datosBitacora(long id, String estado, int mes) {
        return mapa("id", id, "curso", "5° Básico A", "asignatura", "Matemáticas", "estado", estado,
                "titulo", "Titulo", "proposito", "P", "instrucciones", "I", "mes", mes, "anio", 2026);
    }

    private static void falla(org.junit.jupiter.api.function.Executable accion) {
        assertThrows(IllegalArgumentException.class, accion);
    }

    @Test
    void rechazaSesionInvalida() {
        assertThrows(ResponseStatusException.class, () -> api.list("sin-bearer"));
        assertThrows(ResponseStatusException.class, () -> api.list("Bearer desconocido"));
    }

    @Test
    void seleccionaCurso() {
        assertEquals("6° Básico B",
                api.selectCourse(EST, mapa("curso", "6° Básico B")).get("cursoAsignado"));
        falla(() -> api.selectCourse(EST, mapa("curso", "x")));
        falla(() -> api.selectCourse(DOC, mapa("curso", "6° Básico B")));
    }

    @Test
    void listaYGuardaBitacoras() {
        assertEquals(1, api.list(DOC).size());
        assertEquals(1, api.list(EST).size());

        assertEquals("BORRADOR", api.save(DOC, datosBitacora(0, "BORRADOR", 10)).get("estado"));
        assertNotNull(api.save(DOC, datosBitacora(1, "CERRADA", 10)).get("fechaCierre"));

        falla(() -> api.save(EST, datosBitacora(0, "BORRADOR", 10)));
        falla(() -> api.save(DOC, datosBitacora(9, "BORRADOR", 10)));
        falla(() -> api.save(DOC, datosBitacora(0, "OTRO", 10)));
        falla(() -> api.save(DOC, datosBitacora(0, "BORRADOR", 13)));
    }

    @Test
    void estudianteCreaYDocenteRevisa() {
        var envio = mapa("id", 0, "bitacoraId", 1, "estado", "ENVIADO", "contenido", "Mi respuesta");
        when(registros.findByBitacoraIdAndEstudianteId(1L, "E")).thenReturn(List.of());
        assertEquals("ENVIADO", api.record(EST, envio).get("estado"));
        when(registros.findByBitacoraIdAndEstudianteId(1L, "E")).thenReturn(List.of(registro));
        assertEquals(2L, api.record(EST, envio).get("id"));

        // Ahora esta ENVIADO: el docente lo ve y lo revisa
        assertEquals(1, api.records(DOC).size());
        assertEquals(1, api.records(EST).size());
        var revision = mapa("id", 2, "bitacoraId", 1, "retroalimentacion", "Bien");
        assertEquals("REVISADO", api.record(DOC, revision).get("estado"));
        falla(() -> api.record(EST, envio));

        assertEquals("BORRADOR", api.edit(EST, 2L).get("estado"));
        falla(() -> api.record(DOC, revision));
        falla(() -> api.edit(DOC, 2L));
        falla(() -> api.record(EST, mapa("id", 0, "bitacoraId", 1, "estado", "ENVIADO", "contenido", " ")));
    }

    @Test
    void consultaEvidencias() {
        assertEquals("remote:3", api.evidence(EST, 2L).get(0).get("fileUri"));
        assertEquals("AQID", api.image(EST, 3L).get("imagen"));
        falla(() -> api.evidence(DOC, 2L)); // el docente no ve borradores
        falla(() -> api.image(DOC, 3L));
        falla(() -> api.evidence(EST, 9L));
    }

    @Test
    void agregaEvidencias() throws IOException {
        var salida = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", salida);
        String png = Base64.getEncoder().encodeToString(salida.toByteArray());

        assertTrue(api.add(EST, 2L, mapa("imagen", png, "nombreArchivo", "a.png")).containsKey("id"));
        verify(evidencias).save(any(EvidenciaEntity.class));

        falla(() -> api.add(EST, 2L, mapa("imagen", "")));
        falla(() -> api.add(EST, 2L, mapa("imagen", "AQID")));
        falla(() -> api.add(EST, 2L, mapa("imagen", "A".repeat(4000004))));

        when(evidencias.countByRegistroId(2L)).thenReturn(5L);
        assertEquals(-1, api.add(EST, 2L, mapa("imagen", png)).get("id"));
    }

    @Test
    void eliminaEvidencias() {
        assertEquals(1, api.delete(EST, 2L, 3L).get("deleted"));
        verify(evidencias).delete(evidencia);
        evidencia.setRegistroId(8L);
        falla(() -> api.delete(EST, 2L, 3L));
        registro.setEstado("ENVIADO");
        falla(() -> api.delete(EST, 2L, 3L));
    }
}
