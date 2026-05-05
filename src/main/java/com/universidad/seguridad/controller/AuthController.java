package com.universidad.seguridad.controller;

import com.universidad.seguridad.model.Usuario;
import com.universidad.seguridad.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controlador encargado de las pantallas relacionadas con la autenticacion:
 * pagina inicial, login, registro de nuevos usuarios, dashboard y panel de
 * administracion.
 *
 * Los flujos de login y logout NO se manejan aqui - de eso se encarga
 * Spring Security a traves del filter chain. Este controlador solo
 * RENDERIZA las vistas que Spring Security solicita.
 */
@Controller
public class AuthController {

    private final UsuarioService service;

    public AuthController(UsuarioService service) {
        this.service = service;
    }

    /** Pagina de bienvenida publica. */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /** Muestra el formulario de login (Spring procesa el POST a /login). */
    @GetMapping("/login")
    public String mostrarLogin() {
        return "auth/login";
    }

    /** Muestra el formulario de registro de nuevos usuarios. */
    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        if (!model.containsAttribute("usuario")) {
            model.addAttribute("usuario", new Usuario());
        }
        return "auth/registro";
    }

    /** Procesa el alta de un nuevo usuario. */
    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("usuario") Usuario usuario,
                            BindingResult result) {
        if (result.hasErrors()) {
            return "auth/registro";
        }
        try {
            service.registrar(usuario);
            return "redirect:/login?registrado";
        } catch (RuntimeException e) {
            // Email duplicado u otro fallo de regla de negocio
            result.rejectValue("email", "error.email", e.getMessage());
            return "auth/registro";
        }
    }

    /** Dashboard accesible para cualquier usuario autenticado. */
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        model.addAttribute("usuario", auth.getName());
        model.addAttribute("roles", auth.getAuthorities());
        return "dashboard";
    }

    /** Panel exclusivo para ADMIN: lista todos los usuarios. */
    @GetMapping("/admin")
    public String adminPanel(Model model) {
        model.addAttribute("usuarios", service.listarTodos());
        return "admin/panel";
    }

    /** Pantalla amigable cuando un usuario intenta acceder a una ruta sin permisos. */
    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "auth/acceso-denegado";
    }
}
