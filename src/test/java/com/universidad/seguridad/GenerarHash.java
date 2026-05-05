package com.universidad.seguridad;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

/**
 * Clase utilitaria para generar el hash BCrypt del usuario ADMIN
 * que debe insertarse manualmente en MySQL (Paso 7 de la guia).
 *
 * Este test esta deshabilitado por defecto - se activa
 * temporalmente quitando @Disabled cuando se necesita generar el hash.
 *
 * Uso:
 *   1. Comentar la anotacion @Disabled
 *   2. Ejecutar:  mvn test -Dtest=GenerarHash#generarHashAdmin
 *   3. Copiar el hash impreso en consola
 *   4. Volver a activar @Disabled
 *   5. Insertar el hash en MySQL con:
 *      INSERT INTO usuarios (nombre, email, contrasenia, rol, activo)
 *      VALUES ('Administrador', 'admin@universidad.edu',
 *              '<hash copiado>', 'ROLE_ADMIN', 1);
 */
@SpringBootTest
@ActiveProfiles("dev")
@Disabled("Activar manualmente cuando se necesite regenerar el hash del ADMIN")
class GenerarHash {

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void generarHashAdmin() {
        String passwordEnTextoClaro = "admin123";
        String hash = encoder.encode(passwordEnTextoClaro);
        System.out.println("\n==========================================================");
        System.out.println("Password en texto claro: " + passwordEnTextoClaro);
        System.out.println("Hash BCrypt (factor 12): " + hash);
        System.out.println("==========================================================\n");
        System.out.println("Use este hash en el INSERT de MySQL del README.\n");
    }
}
