package com.universidad.seguridad;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifica que el contexto de Spring Boot se carga correctamente,
 * incluyendo Spring Security, los beans de SecurityConfig y el
 * UserDetailsService. Usa el perfil "dev" (H2 en memoria) para no
 * requerir MySQL durante los tests.
 */
@SpringBootTest
@ActiveProfiles("dev")
class SeguridadApplicationTests {

    @Test
    void contextLoads() {
        // Si algun bean no se construye correctamente, el test falla.
    }
}
