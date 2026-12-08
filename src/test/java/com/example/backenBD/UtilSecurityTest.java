package com.example.backenBD;

import com.example.backenBD.exceptions.GlobalExceptionHandler;
import com.example.backenBD.security.JwtUtils;
import com.example.backenBD.security.SecurityConfig;
import com.example.backenBD.util.AsignaturaValidator;
import com.example.backenBD.util.RutUtils;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UtilSecurityTest {

    @Test
    void normalizaRut() {
        assertEquals("11111111-1", RutUtils.normalizar("11.111.111-1"));
        assertEquals("11111111-1", RutUtils.normalizar("111111111"));
        assertNull(RutUtils.normalizar(null));
        assertNull(RutUtils.normalizar("  "));
    }

    @Test
    void validaRut() {
        assertTrue(RutUtils.esValido("11111111-1"));
        assertTrue(RutUtils.esValido("12345678-5"));
        assertFalse(RutUtils.esValido("12345678-9"));
        assertFalse(RutUtils.esValido("abc"));
        assertFalse(RutUtils.esValido(null));
    }

    @Test
    void validaCursoYAsignatura() {
        assertTrue(AsignaturaValidator.curso("5° Básico A"));
        assertFalse(AsignaturaValidator.curso("9° Básico A"));
        assertTrue(AsignaturaValidator.valida("matematicas", "5° Básico A"));
        assertTrue(AsignaturaValidator.valida("Física", "1° Medio A"));
        assertTrue(AsignaturaValidator.valida("Filosofía", "3° Medio B"));
        assertFalse(AsignaturaValidator.valida("Filosofía", "5° Básico A"));
    }

    @Test
    void generaYLeeToken() {
        for (String secreto : new String[]{"", Base64.getEncoder().encodeToString(new byte[64])}) {
            JwtUtils jwt = new JwtUtils();
            ReflectionTestUtils.setField(jwt, "secretKey", secreto);
            ReflectionTestUtils.setField(jwt, "jwtExpiration", 60000L);
            assertEquals("11111111-1", jwt.subject(jwt.generateToken("11111111-1", "DOCENTE")));
        }
    }

    @Test
    void configuracionDeSeguridad() {
        SecurityConfig config = new SecurityConfig();
        var encoder = config.passwordEncoder();
        assertTrue(encoder.matches("123456", encoder.encode("123456")));
        var cors = config.corsConfigurationSource()
                .getCorsConfiguration(new MockHttpServletRequest("GET", "/api/mobile/bitacoras"));
        assertNotNull(cors);
        assertTrue(cors.getAllowedMethods().contains("GET"));
    }

    @Test
    void manejaExcepciones() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        var binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "rut", "El RUT es obligatorio"));
        var ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(binding);

        assertEquals(HttpStatus.BAD_REQUEST, handler.handleValidationErrors(ex).getStatusCode());
        Map<String, Object> body = handler.handleIllegalArgument(new IllegalArgumentException("mal")).getBody();
        assertEquals("mal", body.get("message"));
        assertEquals(HttpStatus.UNAUTHORIZED,
                handler.handleStatus(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "x")).getStatusCode());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                handler.handleRuntime(new RuntimeException("boom")).getStatusCode());
    }
}
