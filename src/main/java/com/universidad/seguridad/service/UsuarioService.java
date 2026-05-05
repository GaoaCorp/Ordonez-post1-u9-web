package com.universidad.seguridad.service;

import com.universidad.seguridad.model.Usuario;
import com.universidad.seguridad.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de gestion de usuarios.
 *
 * Responsabilidades:
 * <ul>
 *   <li>Registrar nuevos usuarios aplicando hash BCrypt a la contrasenia.</li>
 *   <li>Asignar el rol por defecto {@code ROLE_USER} a los nuevos registros.</li>
 *   <li>Listar usuarios para el panel de administracion.</li>
 * </ul>
 *
 * La inyeccion se hace por constructor (recomendado por Spring desde 4.3+)
 * para favorecer la inmutabilidad y facilitar las pruebas.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    /**
     * Registra un nuevo usuario en la base de datos.
     *
     * @param usuario datos del nuevo usuario (la contrasenia llega en texto claro
     *                desde el formulario y se hashea aqui antes de persistir)
     * @throws RuntimeException si el correo ya esta registrado
     */
    @Transactional
    public void registrar(Usuario usuario) {
        if (repo.existsByEmail(usuario.getEmail())) {
            throw new RuntimeException("El correo ya esta registrado");
        }
        // Hashear la contrasenia ANTES de guardar - regla de oro de seguridad.
        usuario.setContrasenia(encoder.encode(usuario.getContrasenia()));
        usuario.setRol("ROLE_USER"); // rol por defecto para auto-registro
        usuario.setActivo(true);
        repo.save(usuario);
    }

    /** Lista todos los usuarios. Usado por el panel de ADMIN. */
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return repo.findAll();
    }
}
