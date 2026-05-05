package com.universidad.seguridad.service;

import com.universidad.seguridad.model.Usuario;
import com.universidad.seguridad.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Implementacion de {@link UserDetailsService} que carga usuarios desde
 * la base de datos MySQL en cada intento de autenticacion.
 *
 * Spring Security invoca {@link #loadUserByUsername(String)} con el valor
 * que el usuario escribio en el campo "username" del formulario - en este
 * proyecto, ese campo contiene el correo electronico, no un nombre de usuario.
 *
 * El objeto {@link UserDetails} devuelto contiene la contrasenia ya hasheada
 * con BCrypt - Spring Security se encarga de comparar el hash internamente.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repo;

    public UsuarioDetailsService(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario u = repo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + email));

        // El metodo .roles(...) de Spring Security agrega el prefijo "ROLE_"
        // automaticamente, por eso se lo quitamos aqui antes de pasarlo.
        String rolSinPrefijo = u.getRol().replace("ROLE_", "");

        return User.builder()
                .username(u.getEmail())
                .password(u.getContrasenia())   // BCrypt hash, ya almacenado asi en BD
                .roles(rolSinPrefijo)           // "ADMIN" o "USER"
                .disabled(!u.isActivo())
                .build();
    }
}
