package com.example.backenBD;

import com.example.backenBD.util.AsignaturaValidator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AsignaturaValidatorParametrizadoTest {

    @ParameterizedTest(name = "norm({0}) = {1}")
    @CsvSource({
            "'  Matemáticas ', matematicas",
            "'Lenguaje   y  Comunicación', lenguaje y comunicacion",
            "INGLÉS, ingles"
    })
    void normalizaTexto(String entrada, String esperado) {
        assertEquals(esperado, AsignaturaValidator.norm(entrada));
    }

    @ParameterizedTest(name = "curso valido: {0}")
    @ValueSource(strings = {"1° Básico A", "8° Básico B", "1° Medio A", "4° Medio B", "5° Básico A"})
    void cursosValidos(String curso) {
        assertTrue(AsignaturaValidator.curso(curso));
    }

    @ParameterizedTest(name = "curso invalido: {0}")
    @ValueSource(strings = {"9° Básico A", "0° Básico A", "5° Básico C", "5° basico A",
            "5 Básico A", "5° Medio A", "", "x"})
    void cursosInvalidos(String curso) {
        assertFalse(AsignaturaValidator.curso(curso));
    }

    @ParameterizedTest(name = "asignatura base valida: {0}")
    @ValueSource(strings = {
            "Historia y Geografía", "Matemáticas", "Lenguaje y Comunicación", "Ciencias Naturales",
            "Inglés", "Educación Física", "Artes Visuales", "Música", "Tecnología", "Orientación",
            "Religión", "matematicas", "INGLES", "  Música  "
    })
    void asignaturasBaseEnBasico(String asignatura) {
        assertTrue(AsignaturaValidator.valida(asignatura, "5° Básico A"));
    }

    @ParameterizedTest(name = "{0} no existe en basico")
    @ValueSource(strings = {"Física", "Química", "Biología", "Filosofía", "Economía", "Programación"})
    void asignaturasNoValidasEnBasico(String asignatura) {
        assertFalse(AsignaturaValidator.valida(asignatura, "5° Básico A"));
    }

    @ParameterizedTest(name = "{0} valida en {1}")
    @CsvSource({
            "Física, 1° Medio A",
            "Química, 1° Medio A",
            "Biología, 2° Medio B",
            "Física, 3° Medio A",
            "Química, 4° Medio B",
            "Biología, 3° Medio B",
            "Filosofía, 3° Medio A",
            "Filosofía, 4° Medio B",
            "Economía, 3° Medio A",
            "Probabilidades y Estadística, 4° Medio A",
            "Ciencias para la Ciudadanía, 3° Medio B",
            "Educación Ciudadana, 4° Medio B"
    })
    void asignaturasValidasEnMedio(String asignatura, String curso) {
        assertTrue(AsignaturaValidator.valida(asignatura, curso));
    }

    @ParameterizedTest(name = "{0} no valida en {1}")
    @CsvSource({
            "Filosofía, 1° Medio A",
            "Filosofía, 2° Medio B",
            "Economía, 2° Medio A",
            "Programación, 3° Medio A"
    })
    void asignaturasInvalidasEnMedio(String asignatura, String curso) {
        assertFalse(AsignaturaValidator.valida(asignatura, curso));
    }
}