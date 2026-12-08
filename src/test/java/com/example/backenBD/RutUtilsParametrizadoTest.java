package com.example.backenBD;

import com.example.backenBD.util.RutUtils;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RutUtilsParametrizadoTest {

    @ParameterizedTest(name = "normalizar({0}) = {1}")
    @CsvSource({
            "'11.111.111-1', 11111111-1",
            "' 12.345.678-k ', 12345678-K",
            "12345678k, 12345678-K",
            "1-9, 1-9",
            "19, 1-9",
            "5, 5"
    })
    void normalizaFormatos(String entrada, String esperado) {
        assertEquals(esperado, RutUtils.normalizar(entrada));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void normalizarVacioDevuelveNull(String rut) {
        assertNull(RutUtils.normalizar(rut));
    }

    @ParameterizedTest(name = "RUT de prueba {0} es valido")
    @ValueSource(strings = {
            "11111111-1", "22222222-2", "55555555-5", "66666666-6", "77777777-7",
            "33333333-3", "44444444-4", "88888888-8", "99999999-9", "10101010-1"
    })
    void rutsDePruebaSonValidos(String rut) {
        assertTrue(RutUtils.esValido(rut));
    }

    @ParameterizedTest(name = "RUT {0} cumple Modulo 11")
    @ValueSource(strings = {
            "12345678-5", "7654321-6", "20000000-5", "10000000-8", "14000000-0",
            "23000000-K", "23000000-k", "23.000.000-K", " 12.345.678-5"
    })
    void rutsConDigitoCorrectoSonValidos(String rut) {
        assertTrue(RutUtils.esValido(rut));
    }

    @ParameterizedTest(name = "RUT {0} es invalido")
    @ValueSource(strings = {
            "12345678-9", "7654321-0", "12345678-K", "123456-7", "123456789-0",
            "abc", "", "12.345.678-0", "20000000-K"
    })
    void rutsInvalidosSeRechazan(String rut) {
        assertFalse(RutUtils.esValido(rut));
    }
}