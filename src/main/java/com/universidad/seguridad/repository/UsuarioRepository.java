package com.universidad.seguridad.repository;

import com.universidad.seguridad.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio de acceso a usuarios. Extiende {@link JpaRepository} para
 * obtener gratis las operaciones CRUD basicas.
 *
 * El metodo {@link #findByEmail(String)} es invocado por
 * {@code UsuarioDetailsService} en cada intento de login.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** Busca un usuario por su correo (campo unico). */
    Optional<Usuario> findByEmail(String email);

    /** Indica si ya existe un usuario registrado con ese correo. */
    boolean existsByEmail(String email);
}
