package com.example.backenBD;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

// Necesita MariaDB encendido: solo se ejecuta si existe la variable JWT_SECRET
@EnabledIfEnvironmentVariable(named = "JWT_SECRET", matches = ".+")
@SpringBootTest
class BackenBdApplicationTests {

    @Test
    void contextLoads() {
    }
}
