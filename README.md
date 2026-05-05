# 🔐 Sistema de Autenticación con Spring Security 6 — Post-Contenido 1 · Unidad 9

**Autor:** Gustavo Adolfo Ordoñez Aguilar
**Asignatura:** Programación Web — Unidad 9: Seguridad en Aplicaciones Web (Post-Contenido 1)
**Institución:** Universidad de Santander (UDES) — Ingeniería de Sistemas
**Año:** 2026

---

## 📋 Descripción

Sistema de autenticación y autorización completo construido sobre **Spring Boot 3** + **Spring Security 6**, que extiende la base JPA + MySQL del Post-Contenido de la Unidad 8. Implementa:

- **Registro de usuarios** con hash **BCrypt** (factor 12) — la contraseña jamás se almacena en texto claro.
- **Login basado en formulario** con `UserDetailsService` que consulta MySQL.
- **Autorización por roles** `ROLE_ADMIN` y `ROLE_USER` con rutas protegidas.
- **`SecurityFilterChain`** moderno (Spring Security 6) reemplazando la API deprecada `WebSecurityConfigurerAdapter`.
- **Logout** que invalida la sesión HTTP y elimina la cookie `JSESSIONID`.
- **Protección CSRF** activa por defecto en todos los formularios POST.
- **Vistas Thymeleaf** con control de acceso a nivel de UI (`sec:authorize`).
- Página de **Error 403** personalizada para acceso denegado.

---

## 🛠️ Tecnologías

| Componente            | Versión            |
|-----------------------|--------------------|
| Java                  | 17                 |
| Spring Boot           | 3.3.4              |
| Spring Security       | 6.3.x (auto)       |
| Spring Data JPA       | 3.3.x              |
| Hibernate             | 6.5.x              |
| MySQL                 | 8.0+               |
| Thymeleaf             | 3.1.x              |
| BCryptPasswordEncoder | factor 12          |
| Maven                 | 3.9+               |

---

## 🗂️ Estructura del proyecto

```
seguridad/
├── pom.xml
├── db/
│   └── init.sql                          ← Crea BD, usuario MySQL y siembra ADMIN
├── docs/                                 ← Capturas de pantalla
│   ├── 01-formulario-login.png
│   ├── 02-login-error.png
│   ├── 03-formulario-registro.png
│   ├── 04-dashboard-user.png
│   ├── 05-dashboard-admin.png
│   ├── 06-panel-admin.png
│   ├── 07-error-403.png
│   └── 08-bcrypt-mysql.png
└── src/main/
    ├── java/com/universidad/seguridad/
    │   ├── SeguridadApplication.java     ← @SpringBootApplication
    │   ├── config/
    │   │   └── SecurityConfig.java       ← SecurityFilterChain, BCrypt, DaoAuthProvider
    │   ├── controller/
    │   │   └── AuthController.java       ← /, /login, /registro, /dashboard, /admin, /acceso-denegado
    │   ├── model/
    │   │   └── Usuario.java              ← @Entity con @Email, @NotBlank
    │   ├── repository/
    │   │   └── UsuarioRepository.java    ← findByEmail, existsByEmail
    │   └── service/
    │       ├── UsuarioService.java       ← registrar() con BCrypt
    │       └── UsuarioDetailsService.java← implements UserDetailsService
    └── resources/
        ├── application.properties        ← MySQL (perfil por defecto)
        ├── application-dev.properties    ← H2 (perfil dev, sin MySQL)
        ├── static/css/style.css
        └── templates/
            ├── index.html
            ├── dashboard.html
            ├── auth/
            │   ├── login.html
            │   ├── registro.html
            │   └── acceso-denegado.html
            └── admin/
                └── panel.html
```

---

## 🔑 Flujo de seguridad

```
┌──────────┐  POST /login   ┌───────────────────────┐
│ Formulario│ ─────────────▶ │ Spring Security Filter│
│  login   │  (CSRF token)  │       Chain           │
└──────────┘                └────────────┬──────────┘
                                          │
                                          ▼
                            ┌───────────────────────────┐
                            │ DaoAuthenticationProvider │
                            └────────────┬──────────────┘
                                         │ loadUserByUsername(email)
                                         ▼
                            ┌──────────────────────────┐
                            │  UsuarioDetailsService   │
                            └────────────┬─────────────┘
                                         │ findByEmail(email)
                                         ▼
                            ┌──────────────────────────┐
                            │      MySQL — usuarios    │
                            └────────────┬─────────────┘
                                         │ Usuario (con hash BCrypt)
                                         ▼
                            ┌──────────────────────────┐
                            │ BCryptPasswordEncoder    │
                            │  .matches(raw, hash)     │
                            └────────────┬─────────────┘
                                         │ ✓ coincide
                                         ▼
                              redirect: /dashboard
```

**Reglas de autorización (definidas en `SecurityConfig`):**

| Ruta                                  | Acceso                |
|---------------------------------------|-----------------------|
| `/`, `/login`, `/registro`, `/css/**` | Público (`permitAll`) |
| `/admin/**`                           | Solo `ROLE_ADMIN`     |
| Cualquier otra (`/dashboard`, etc.)   | Cualquier autenticado |

---

## ⚙️ Requisitos previos

- **JDK 17** o superior (`java -version`).
- **Maven 3.9+** (`mvn -v`).
- **MySQL 8** corriendo en `localhost:3306` (o usar el perfil `dev` con H2).

---

## 🚀 Cómo ejecutar — Opción A: con MySQL

### 1) Crear la base de datos y el usuario ADMIN

```bash
mysql -u root -p < db/init.sql
```

Esto crea:
- La base de datos `estudiantes_db`.
- El usuario `appuser` (password `apppass`).
- La tabla `usuarios`.
- Un usuario ADMIN inicial:
  - **Email:** `admin@universidad.edu`
  - **Password:** `admin123`
  - **Rol:** `ROLE_ADMIN`

### 2) Levantar la aplicación

```bash
mvn spring-boot:run
```

Abrir <http://localhost:8080/login> en el navegador.

### 3) Probar el flujo completo

| Acción                                              | Resultado esperado |
|-----------------------------------------------------|--------------------|
| Acceder a `/dashboard` sin sesión                   | Redirige a `/login` |
| Login con `admin@universidad.edu` / `admin123`      | Va a `/dashboard` con badge ADMIN |
| Click en "Panel de Administración"                  | Lista todos los usuarios |
| Logout y registrar nuevo usuario en `/registro`     | Crea un `ROLE_USER` con BCrypt |
| Login con el nuevo usuario                          | Va a `/dashboard` con badge USER |
| Intentar acceder a `/admin` siendo USER             | Página de Error 403 |

---

## 🧪 Cómo ejecutar — Opción B: sin MySQL (perfil `dev` con H2)

Útil para revisar la app sin instalar MySQL:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

- Consola H2 disponible en <http://localhost:8080/h2-console>
- JDBC URL: `jdbc:h2:mem:seguridaddb`
- Usuario `sa`, sin password

> ⚠️ Con el perfil `dev` la base se recrea en cada arranque, por lo que el usuario ADMIN debe registrarse manualmente o ejecutar un `INSERT` por la consola H2.

---

## 🔐 Sobre BCrypt y el factor de coste 12

`BCryptPasswordEncoder(12)` significa **2¹² = 4096 iteraciones internas**. En hardware actual produce un hash en aproximadamente **250 ms**, lo que:

- Es **imperceptible para el usuario** durante el login.
- Hace los **ataques de fuerza bruta** prohibitivamente caros (un atacante con GPU consumer-grade necesitaría años incluso para una contraseña de 8 caracteres).
- Cada hash incluye un **salt aleatorio único**, por lo que dos usuarios con la misma contraseña producen hashes diferentes (visible en la captura `08-bcrypt-mysql.png`).

Formato del hash almacenado en MySQL:

```
$2a$12$YZff9jux9Na.fbkuCN.QyuJ3QXOdjClr0YkqyAJqAl/P/sNpTH37S
└┬┘ └┬┘ └─────────┬───────────┘└──────────────┬──────────────┘
 │   │            │                            │
 │   │            └─ Salt (22 chars Base64)   └─ Hash (31 chars Base64)
 │   └─ Factor de coste (12)
 └─ Algoritmo (2a = BCrypt)
```

---

## 🛡️ Protección CSRF

Spring Security 6 activa la protección CSRF **por defecto** para todos los métodos que modifican estado (POST, PUT, DELETE). El módulo `thymeleaf-extras-springsecurity6` inyecta automáticamente el token oculto en cada `<form>`:

```html
<form th:action="@{/logout}" method="post">
    <!-- Thymeleaf agrega aquí: <input type="hidden" name="_csrf" value="..."/> -->
    <button type="submit">Cerrar Sesión</button>
</form>
```

Esto previene ataques en los que un sitio malicioso intenta forzar al navegador del usuario a enviar peticiones autenticadas a nuestra aplicación.

---

## 📸 Capturas de pantalla

### 1. Formulario de login

![Login](docs/01-formulario-login.png)

Página `/login` con formulario personalizado (no el de Spring por defecto). El campo `username` recibe el correo electrónico. El form envía un POST a `/login` que es interceptado por Spring Security.

---

### 2. Login con credenciales incorrectas

![Login Error](docs/02-login-error.png)

Cuando las credenciales son inválidas, Spring redirige a `/login?error=true` y Thymeleaf muestra el mensaje de error mediante `th:if="${param.error}"`.

---

### 3. Formulario de registro

![Registro](docs/03-formulario-registro.png)

Ruta `/registro`. La contraseña se hashea con BCrypt en el servicio `UsuarioService.registrar()` antes de persistirse. El rol asignado por defecto a los nuevos registros es `ROLE_USER`.

---

### 4. Dashboard con rol USER

![Dashboard USER](docs/04-dashboard-user.png)

Cuando un usuario con rol `ROLE_USER` ingresa, ve la tarjeta azul de "Acceso de Usuario Estándar". El bloque de administración (`sec:authorize="hasRole('ADMIN')"`) **no se renderiza** para este rol.

---

### 5. Dashboard con rol ADMIN

![Dashboard ADMIN](docs/05-dashboard-admin.png)

Para un usuario con rol `ROLE_ADMIN`, el badge cambia a amarillo y aparece la tarjeta naranja con el enlace al "Panel de Administración".

---

### 6. Panel de Administración (`/admin`)

![Panel ADMIN](docs/06-panel-admin.png)

Tabla con todos los usuarios registrados. Esta ruta está protegida por la regla `requestMatchers("/admin/**").hasRole("ADMIN")` en `SecurityConfig`.

---

### 7. Error 403 — Acceso Denegado

![403 Forbidden](docs/07-error-403.png)

Cuando un usuario con rol `ROLE_USER` intenta acceder a `/admin`, Spring Security devuelve **HTTP 403 Forbidden** y se redirige a la página personalizada `/acceso-denegado` configurada con `.exceptionHandling().accessDeniedPage(...)`.

---

### 8. Contraseñas BCrypt en MySQL

![BCrypt en MySQL](docs/08-bcrypt-mysql.png)

Evidencia de que las contraseñas se almacenan **hasheadas**, no en texto claro. Todos los hashes comienzan con `$2a$12$` (algoritmo BCrypt, factor 12). Cada hash es único gracias al salt aleatorio, incluso si dos usuarios tuvieran la misma contraseña.

---

## ✅ Checkpoints cubiertos

| Checkpoint del laboratorio | Evidencia |
|----------------------------|-----------|
| **Checkpoint 1** — Aplicación arranca, `/dashboard` redirige a `/login`, formulario personalizado | `01-formulario-login.png` |
| **Checkpoint 2** — Registro guarda hash BCrypt, login funciona, USER recibe 403 al ir a `/admin` | `03-formulario-registro.png`, `04-dashboard-user.png`, `07-error-403.png`, `08-bcrypt-mysql.png` |
| **Checkpoint 3** — ADMIN accede a `/admin`, logout invalida sesión, post-logout redirige a `/login` | `05-dashboard-admin.png`, `06-panel-admin.png`, `02-login-error.png` |

---

## 👥 Usuarios de prueba

| Email                       | Password   | Rol         | Acceso a `/admin` |
|-----------------------------|------------|-------------|-------------------|
| `admin@universidad.edu`     | `admin123` | `ROLE_ADMIN` | ✅ Sí             |
| `maria@universidad.edu`     | (registre) | `ROLE_USER`  | ❌ 403            |
| `juan@universidad.edu`      | (registre) | `ROLE_USER`  | ❌ 403            |

> El usuario ADMIN se inserta por `db/init.sql`. Los usuarios USER se crean a través del formulario `/registro`.

---

## 🔄 Comandos Git para subir el proyecto

```bash
cd seguridad
git init
git config user.name  "Gustavo Adolfo Ordoñez Aguilar"
git config user.email "tu-correo@gmail.com"

# Commit 1 — dependencias + configuración de seguridad
git add pom.xml src/main/resources/application*.properties src/main/java/com/universidad/seguridad/SeguridadApplication.java src/main/java/com/universidad/seguridad/config/ .gitignore
git commit -m "chore: agregar Spring Security 6, BCrypt y SecurityFilterChain con autorizacion por rol"

# Commit 2 — entidad, repositorio y servicios
git add src/main/java/com/universidad/seguridad/model/ src/main/java/com/universidad/seguridad/repository/ src/main/java/com/universidad/seguridad/service/ src/test/ db/
git commit -m "feat: entidad Usuario con BCrypt, UserDetailsService contra MySQL y servicio de registro"

# Commit 3 — controlador, vistas Thymeleaf y documentacion
git add src/main/java/com/universidad/seguridad/controller/ src/main/resources/templates/ src/main/resources/static/ README.md docs/
git commit -m "feat: AuthController, vistas Thymeleaf con sec:authorize y README con capturas"

# Conectar al repo remoto
git branch -M main
git remote add origin https://github.com/GaoaCorp/Ordonez-post1-u9-web.git
git push -u origin main
```

---

## 📚 Cobertura de la rúbrica

| Criterio                   | Cobertura |
|----------------------------|-----------|
| **Implementación (40%)**   | `SecurityConfig` con `SecurityFilterChain`, form-login personalizado, `UsuarioDetailsService` consultando MySQL, `BCryptPasswordEncoder(12)`, reglas por rol con `requestMatchers(...).hasRole("ADMIN")`. ✔️ |
| **Funcionalidad (25%)**    | Registro hashea con BCrypt, login autentica contra BD, `/admin/**` solo ADMIN, logout invalida sesión y elimina JSESSIONID, mensajes de error en login fallido. ✔️ |
| **Documentación (20%)**    | README con configuración MySQL, usuarios de prueba, 8 capturas (login, login-error, registro, dashboard USER, dashboard ADMIN, panel ADMIN, error 403, BCrypt en MySQL). ✔️ |
| **Estilo y convenciones (15%)** | Arquitectura en capas (`config`, `controller`, `service`, `repository`, `model`), inyección por constructor en todas las clases, 3 commits descriptivos, ninguna contraseña hardcodeada en el código fuente — solo el hash BCrypt en `db/init.sql`. ✔️ |

---

**Repositorio:** <https://github.com/GaoaCorp/Ordonez-post1-u9-web>

_Universidad de Santander · Programación Web · 2026_
