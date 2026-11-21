# PROMPT DE CONTEXTO COMPLETO — URBAN LOOK / PELUQUERÍA ADSO

> **Qué es este documento:** es un prompt de contexto exhaustivo del proyecto **Urban Look / Peluquería ADSO**. Contiene la arquitectura, el estado real del repositorio, las ramas, la estructura de carpetas, el contrato frontend–backend, las reglas de negocio implementadas, los riesgos conocidos y, en el **Apéndice A**, el **código fuente completo** de todos los archivos de lógica y presentación del proyecto.
>
> **Fecha de generación:** 2026-11-06.
>
> **Fuente de verdad:** el árbol de trabajo actual en `C:\Users\Usuario\Desktop\peluqueria adso`, no solo el último commit. El árbol tenía cambios locales sin confirmar al generar este documento; el Apéndice A reproduce esos cambios.
>
> **Cómo usarlo:** copia este documento completo como contexto inicial de un modelo/agente. Si el repositorio cambia después, el código del Apéndice A puede quedar desactualizado: en ese caso manda el código real del repositorio.

---

## 0. Instrucciones obligatorias para el modelo que reciba este prompt

1. **Lee el código antes de opinar.** Este documento describe el estado observado, pero no sustituye la lectura del archivo real cuando se vaya a modificar.
2. **No inventes endpoints, campos, tablas, roles, permisos ni relaciones.** Todo lo que no esté en el código o en este documento debe tratarse como no implementado.
3. **Distingue siempre entre:**
   - funcionalidad realmente conectada al backend y a MySQL;
   - funcionalidad simulada o estática en el frontend;
   - funcionalidad incompleta;
   - funcionalidad solo visual.
4. **Respeta el nombre exacto `peluqueria-FrondEnd`.** Está escrito con la errata histórica “FrondEnd”; no lo renombres ni corrijas sin autorización.
5. **No modifiques imágenes ni librerías de terceros** (`peluqueria-FrondEnd/img`, `peluqueria-FrondEnd/Librerias`) sin una petición explícita.
6. **No asumas seguridad real en el frontend.** `localStorage` y las redirecciones por rol son control visual, no autenticación ni autorización del backend.
7. **Antes de cambiar algo, identifica la capa responsable:** HTML/JS de frontend, `server.js`, controlador, servicio, repositorio, entidad, configuración, base de datos o recurso estático.
8. **No sobrescribas cambios locales del usuario.** Revisa `git status` y el diff antes de editar.
9. **Haz cambios quirúrgicos.** No reestructures, renombres ni “modernices” archivos ajenos a la tarea.
10. **Valida lo más cerca posible de lo cambiado** (por ejemplo `.\mvnw.cmd test`, abrir la página, revisar consola del navegador, probar el endpoint).
11. **Informa siempre:** diagnóstico, archivos afectados, comportamiento anterior, comportamiento nuevo, validación ejecutada, riesgos y limitaciones.
12. **Responde en español** salvo que se pida otro idioma.

---

## 1. Resumen ejecutivo

**Urban Look** es un proyecto académico ADSO de una barbería/peluquería con tres piezas:

1. **Frontend estático** en HTML5, CSS3, JavaScript vanilla, Bootstrap 5 local, Bootstrap Icons por CDN y jQuery local.
2. **Servidor Node.js mínimo** (`server.js`) que solo sirve archivos estáticos del frontend en el puerto **3000**.
3. **Backend REST** en **Spring Boot 4.1.1 / Java 21**, con Spring Web MVC, Spring Data JPA, MySQL y empaquetado WAR. Escucha en el puerto **8080**.

La base de datos se llama **`peluqueria_adso`** y se gestiona con **MySQL/MariaDB de XAMPP**. El esquema lo crea/actualiza Hibernate con `spring.jpa.hibernate.ddl-auto=update`; los datos iniciales están en `peluqueria-backend/database/seed.sql`.

**Flujo real de una petición:**

```text
Navegador
  -> http://localhost:3000  (server.js sirve archivos estáticos)
  -> peluqueria-FrondEnd/*.html + JavaScript/api.js
  -> http://localhost:8080/api/...
  -> Controlador Spring Boot
  -> Servicio
  -> Repositorio JPA
  -> MySQL: peluqueria_adso
```

**No hay** tokens JWT, sesiones de servidor, Spring Security, cookies de autenticación, migraciones Flyway/Liquibase, Docker, pruebas de integración reales ni mecanismo de recuperación de contraseña. La autenticación es un `POST /api/auth/login` que devuelve datos del usuario y el frontend los guarda en `localStorage`.

**Roles manejados:** `CLIENTE`, `EMPLEADO`, `ADMIN` (tabla `roles`, IDs 1, 2 y 3 respectivamente).

**Credenciales sembradas por `seed.sql`:**

- `admin` / `admin123` — rol ADMIN.
- `andres` / `barbero123` — rol EMPLEADO.

Las contraseñas del seed están en texto plano, pero el backend las migra a hash **PBKDF2-HMAC-SHA256** en el primer inicio de sesión correcto.

---

## 2. Repositorio, ramas y estado de trabajo

### 2.1 Datos generales

```text
Ruta absoluta:  C:\Users\Usuario\Desktop\peluqueria adso
Repositorio:    https://github.com/DuwanParraL/Proyecto_ADSO_Peluqueria.git
Remoto:         origin
Rama actual:    main
HEAD:           3b508710a0556c8d4165dbe08fa98c3af2127d3f
Commit HEAD:    "primer prepropuesta de proyecto, funcionalidades de backend y frontend, conectadas, permite mejoras"
Autor HEAD:     Duwan Parra
Fecha HEAD:     Tue Oct 20 15:41:37 2026 -0500
Worktrees:      solo C:/Users/Usuario/Desktop/peluqueria adso [main]
```

### 2.2 Ramas y referencias

| Referencia | Commit | Estado |
|---|---|---|
| `refs/heads/main` | `3b50871` | Rama de trabajo actual. Sigue a `origin/main`. |
| `refs/remotes/origin/main` | `3b50871` | Igual que `main`. |
| `refs/remotes/origin/HEAD` | `3b50871` | Apunta a `origin/main`. |
| `refs/remotes/origin/copilot/explanation-of-the-project-code` | `3f3334c` | Rama remota antigua/alternativa, con mensaje “este es el primer commit de mi proyecto”. **No está fusionada**. Su árbol es mucho más pequeño que `main`; un diff contra `main` muestra que le faltan casi todos los archivos actuales. No es la versión vigente. |
| `refs/agents/...` | varios | Referencias internas de checkpoints de sesiones de agente/OpenCode (`refs/agents/<session-id>/checkpoints/turn/<n>`). **No son ramas de trabajo** y no deben usarse como fuente del proyecto. |

**Historial de `main` (12 commits, del más reciente al más antiguo):**

```text
3b50871 primer prepropuesta de proyecto, funcionalidades de backend y frontend, conectadas, permite mejoras
7b9af59 preventivo
1a3e172 Agregando empleados al backend
165afcb Merge pull request #1 from paulatorres2502/main
c7bd1b9 estructuración, diseño Urban Look e integración con backend
638e798 primera fase terminada del backend
4606f3c Actualizacion, anadido roles
292b731 algunos cambios en back End
f14c3fa ya parte basica del front prueba
d0b61e2 agregar estructura al frondEnd
0dd5917 Agregar codigo fuente de peluqueria-backend
d382c66 Commit inicial: backend y frontend
```

> `git rev-list --all --count` devuelve 24 porque también cuenta los checkpoints de agente. El historial visible de `main` son los 12 commits anteriores.

### 2.3 Estado del árbol de trabajo al generar este documento

```text
 D docs/PROMPT_CONTEXTO_COMPLETO.md
 M peluqueria-FrondEnd/admin/citas.html
 M peluqueria-FrondEnd/admin/dias_libres.html
 M peluqueria-FrondEnd/admin/empleados.html
 M peluqueria-FrondEnd/cliente/agendar.html
 M peluqueria-FrondEnd/index.html
 M peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/AuthController.java
 M peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/ServiciosController.java
 M peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/usuariosController.java
 M peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/CitasServices.java
 M peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/UsuariosServices.java
 M peluqueria-backend/src/main/resources/application.properties
?? peluqueria-backend/database/
?? peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/PasswordService.java
```

**Interpretación:**

- El documento de contexto anterior (`docs/PROMPT_CONTEXTO_COMPLETO.md`) estaba **eliminado** del disco; este archivo lo recrea. Por eso, después de generarlo, ese `D` desaparecerá o cambiará a `??`.
- Hay **11 archivos modificados** respecto de `HEAD` y **2 rutas nuevas sin seguimiento**: `peluqueria-backend/database/` (contiene `seed.sql`) y `PasswordService.java`.
- Los cambios locales más importantes respecto de `HEAD` son:
  - hash PBKDF2 de contraseñas y migración automática al iniciar sesión;
  - validación más estricta al crear citas (cliente, servicio, barbero, día libre, horario y turno ocupado);
  - actualización parcial de usuarios sin sobrescribir campos con `null`;
  - guardas de rol en las páginas admin;
  - exigencia de sesión real para agendar desde el index y desde `cliente/agendar.html`;
  - eliminación del dialecto fijo de Hibernate para permitir detección automática en XAMPP.
- **No** se deben revertir estos cambios sin autorización.

### 2.4 Reglas de Git

- No hacer `commit`, `push`, `merge`, `rebase`, `reset`, `checkout`, `clean` ni cambios de rama sin autorización explícita.
- No ejecutar migraciones ni borrar tablas.
- `target/` es salida generada de Maven y no es fuente de verdad.
- Las imágenes y librerías minificadas no se reproducen en el Apéndice A; se inventarían en la sección 4.

---

## 3. Arquitectura y flujo

### 3.1 Componentes

| Componente | Tecnología | Puerto | Responsabilidad real |
|---|---|---|---|
| Servidor estático | Node.js `http` (`server.js`) | 3000 | Servir `peluqueria-FrondEnd` con tipos MIME básicos. No autentica, no accede a MySQL, no hace proxy. |
| Frontend | HTML + CSS + JS vanilla + Bootstrap 5 + jQuery local | 3000 | Renderizar páginas, capturar formularios, llamar a la API REST y guardar la sesión visual en `localStorage`. |
| Backend | Spring Boot 4.1.1, Java 21, Spring Web MVC, Spring Data JPA | 8080 | Exponer CRUD REST, validar disponibilidad de citas y hashear contraseñas. |
| Base de datos | MySQL/MariaDB (XAMPP), nombre `peluqueria_adso` | 3306 | Persistencia. Esquema generado por Hibernate; datos iniciales por `seed.sql`. |

### 3.2 Capas del backend

```text
PeluqueriaAdsoApplication (arranque)
  └── configuracion/corsConfig (CORS global)
  └── controladores/ (7 controladores REST)
        └── servicios/ (6 servicios de negocio + PasswordService)
              └── repositorios/ (6 interfaces JpaRepository)
                    └── entidades/ (6 entidades JPA)
                          └── MySQL peluqueria_adso
```

- Inyección por constructor en todos los controladores y servicios.
- **No hay interfaces de servicio**: las clases concretas se inyectan directamente.
- **No hay `@Transactional` explícito** ni control de concurrencia.
- **No hay relaciones JPA** (`@ManyToOne`, `@OneToMany`): las relaciones son IDs enteros sin restricciones FK declaradas.

### 3.3 Flujo de autenticación

```text
login.html / modal de index.html
  -> auth.js: procesarInicioSesion(usuario, password)
  -> api.js: POST http://localhost:8080/api/auth/login
  -> AuthController.login
  -> UsuariosRepository.findByUserOrCorreo
  -> PasswordService.matches (texto plano legado o PBKDF2)
  -> si era texto plano: se hashea y se guarda
  -> respuesta { idUsuario, usuario, nombreCompleto, idRol, rol, [idEmpleado, especialidad, horaEntrada, horaSalida] }
  -> localStorage.setItem('usuarioActivo', JSON.stringify(respuesta))
  -> redirección:
       ADMIN o EMPLEADO -> admin/citas.html
       CLIENTE          -> recarga (modal) o cliente/catalogo.html (login standalone)
```

### 3.4 Flujo de agendamiento

```text
index.html (formulario rápido) o cliente/agendar.html
  -> exige sesión con idUsuario
  -> GET /api/servicios/estado
  -> GET /api/empleados/activos + GET /api/usuarios (para componer nombres)
  -> POST /api/citas
  -> CitasController.save
  -> CitasServices.validarDisponibilidadPeluquero
  -> CitasRepository.save
  -> 201 Created + cita, o 409 Conflict + { mensaje }
```

### 3.5 Flujo del panel administrativo

```text
login con rol ADMIN o EMPLEADO
  -> admin/citas.html | admin/dias_libres.html | admin/empleados.html
  -> admin.js: AdminModule.verificarPermisosAdmin()
       (solo revisa localStorage; si no hay sesión o el rol no es ADMIN/EMPLEADO, redirige)
  -> api.js: GET/POST/PUT/DELETE sobre citas, diaslibres, empleados y usuarios
```

---

## 4. Estructura de carpetas y archivos

### 4.1 Árbol de código (sin recursos binarios)

```text
peluqueria adso/
├── .gitignore
├── index.html                         # Redirección al frontend (para abrir sin Node)
├── iniciar-backend.bat                # Arranque con ruta absoluta de Maven (dependiente del PC)
├── server.js                          # Servidor estático Node en :3000
├── .github/
│   └── modernize/java-upgrade/
│       ├── .gitignore
│       └── hooks/scripts/
│           ├── recordToolUse.ps1
│           └── recordToolUse.sh
├── .vscode/
│   └── settings.json
├── docs/
│   └── PROMPT_CONTEXTO_COMPLETO.md    # Este documento
├── peluqueria-backend/
│   ├── .gitattributes
│   ├── .gitignore
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── pom.xml
│   ├── .mvn/wrapper/maven-wrapper.properties
│   ├── .github/modernize/java-upgrade/...   # copia de los hooks anteriores
│   ├── .vscode/settings.json
│   ├── database/
│   │   └── seed.sql
│   └── src/
│       ├── main/
│       │   ├── java/com/sena/adso/peluqueria/adso/
│       │   │   ├── PeluqueriaAdsoApplication.java
│       │   │   ├── ServletInitializer.java
│       │   │   ├── configuracion/corsConfig.java
│       │   │   ├── controladores/
│       │   │   │   ├── AuthController.java
│       │   │   │   ├── CitasController.java
│       │   │   │   ├── DiasLibresController.java
│       │   │   │   ├── EmpleadosController.java
│       │   │   │   ├── RolesController.java
│       │   │   │   ├── ServiciosController.java
│       │   │   │   └── usuariosController.java
│       │   │   ├── entidades/
│       │   │   │   ├── CitasEntity.java
│       │   │   │   ├── DiasLibresEntity.java
│       │   │   │   ├── EmpleadosEntity.java
│       │   │   │   ├── RolesEntity.java
│       │   │   │   ├── ServiciosEntity.java
│       │   │   │   └── UsuariosEntity.java
│       │   │   ├── repositorios/
│       │   │   │   ├── CitasRepository.java
│       │   │   │   ├── DiasLibreRepository.java
│       │   │   │   ├── EmpleadosRepository.java
│       │   │   │   ├── RolesRepository.java
│       │   │   │   ├── ServiciosRepository.java
│       │   │   │   └── UsuariosRepository.java
│       │   │   └── servicios/
│       │   │       ├── CitasServices.java
│       │   │       ├── DiasLibresServices.java
│       │   │       ├── EmpleadosServices.java
│       │   │       ├── PasswordService.java
│       │   │       ├── RolesServices.java
│       │   │       ├── ServiciosServices.java
│       │   │       └── UsuariosServices.java
│       │   └── resources/application.properties
│       └── test/java/com/sena/adso/peluqueria/adso/
│           └── PeluqueriaAdsoApplicationTests.java
└── peluqueria-FrondEnd/
    ├── index.html
    ├── login.html
    ├── registro.html
    ├── admin/
    │   ├── citas.html
    │   ├── dias_libres.html
    │   └── empleados.html
    ├── cliente/
    │   ├── agendar.html
    │   └── catalogo.html
    ├── css/
    │   └── estilos.css
    ├── JavaScript/
    │   ├── api.js
    │   ├── auth.js
    │   ├── admin.js
    │   ├── cliente.js
    │   └── main.js
    ├── img/                           # 28 imágenes JPG/PNG (no se reproducen)
    └── Librerias/
        ├── bootstrap/css/bootstrap.min.css
        ├── bootstrap/js/bootstrap.bundle.min.js
        └── jquery/jquery-4.0.0.min.js
```

### 4.2 Recursos que no se reproducen en el Apéndice A

**Imágenes** (binarias, 26 archivos, aproximadamente 31,2 MB en total): `Agendar cita sin iniciar sesion.png`, `barber_andres.jpg`, `barber_mateo.jpg`, `barber_sebastian.jpg`, `confirmacion de cita.png`, `contactenos.jpeg`, `fondo-barberia.jpg`, `formulario agendar cita (1..4).png`, `historia.jpeg`, `imagen servicios.jpeg`, `inicio pagina.jpeg`, `inicio sesion.png`, `MAPA DE NAVEGACION 1.drawio (2).png`, `Mis citas.png`, `Modificacion de datos.png`, `perfil Administrativo.png`, `perfil Cliente.png`, `perfil trabajador.png`, `profesionales.jpeg`, `recuperar contraseña.png`, `registrarse.png`, `reseñas.jpeg`, `servicios.jpeg`.

**Librerías de terceros minificadas** (no son código propio):

- `Librerias/bootstrap/css/bootstrap.min.css` (~232 KB).
- `Librerias/bootstrap/js/bootstrap.bundle.min.js` (~80 KB).
- `Librerias/jquery/jquery-4.0.0.min.js` (~79 KB).

Se inventarían aquí para que el modelo sepa que existen, pero no se incluyen para no inflar el prompt con código de terceros. El frontend también carga **Bootstrap Icons 1.11.3 por CDN** y la fuente **Google Fonts (Montserrat/Outfit) por CDN** definida en `estilos.css`.

---

## 5. Frontend en detalle

### 5.1 Páginas

| Archivo | Tipo | Propósito | Dependencias JS | Conectada al backend |
|---|---|---|---|---|
| `index.html` | Landing de una sola página | Secciones Inicio/Profesionales/Servicios/Quiénes somos/Contacto/Agendar; modales de login y registro; formulario rápido de cita | `api.js`, `auth.js`, `main.js` + script inline | Sí: login, registro, servicios, empleados, citas |
| `login.html` | Página independiente | Formulario de inicio de sesión | `api.js`, `auth.js` | Sí: `/api/auth/login` |
| `registro.html` | Página independiente | Registro de cliente | `api.js` + script inline | Sí: `POST /api/usuarios` con `id_roles: 1` |
| `admin/citas.html` | Panel admin | Lista todas las citas, contador de pendientes, cambia estado y elimina | `api.js`, `auth.js`, `admin.js` + inline | Sí |
| `admin/dias_libres.html` | Panel admin | Lista, crea y elimina días libres | `api.js`, `auth.js`, `admin.js` + inline | Sí |
| `admin/empleados.html` | Panel admin | Lista barberos, crea usuario+empleado, vincula usuario existente, activa/desactiva y elimina | `api.js`, `auth.js`, `admin.js` + inline | Sí |
| `cliente/catalogo.html` | Cliente | Catálogo dinámico de servicios activos; botón Agendar con `?servicio=<id>` | `api.js`, `auth.js` + inline | Sí: `/api/servicios/estado` |
| `cliente/agendar.html` | Cliente | Formulario de cita; exige sesión; carga servicios y barberos | `api.js`, `auth.js` + inline | Sí |

### 5.2 `index.html` (landing)

- **Header:** logo, botón de login o perfil con dropdown, botón “Panel Admin” visible solo si el rol es `ADMIN` o `EMPLEADO`, botón de cerrar sesión.
- **Navegación por pestañas:** botones `.nav-link-custom` con `data-target`; `main.js` alterna `.section-panel.active` y hace scroll suave.
- **Secciones reales:**
  - Hero de bienvenida.
  - `#section-profesionales`: tres tarjetas estáticas de barberos (Andrés Morales, Mateo Restrepo, Sebastián Castro). **Los nombres y fotos son estáticos**; el botón “Agendar” llama a `seleccionarBarberoYAgendar(...)`, que intenta mapear el nombre a IDs 1, 2 o 3.
  - `#section-servicios`: tarjetas estáticas de servicios con filtros por categoría, precios y botón “Seleccionar”; la barra flotante suma precios en el cliente. **No consulta los servicios del backend** en esta sección.
  - `#section-quienes-somos`: subpestañas Historia/Reseñas, contenido estático.
  - `#section-contactenos`: formulario de contacto que **solo muestra un `alert`**; no envía nada.
  - `#section-agendar`: formulario rápido con selects de barbero/servicio/hora y campos nombre/celular. Los selects se rellenan dinámicamente desde el backend; la cita se crea con `POST /api/citas`.
- **Modales:** `#modal-login` (formulario `#formLoginModal`) y `#modal-registro` (formulario `#formRegistro`). `main.js` maneja apertura/cierre, ojo de contraseña y registro.
- **Registro desde el modal:** envía `POST /api/usuarios` con `id_roles: 1`, `user` derivado del correo antes de la `@`, y `identification` desde el campo documento.
- **Sesión:** `main.js` oculta el botón de login y muestra el perfil si existe `localStorage.usuarioActivo`.
- **Detalle importante:** el formulario rápido incluye la hora `18:30:00`, pero el empleado sembrado trabaja hasta las `17:00:00`; el backend rechazará esa hora con `409`.

### 5.3 `login.html` y `registro.html`

- `login.html` usa `#formLogin`, `#usuario`, `#password` y `#login-error-msg`; `auth.js` engancha el submit y llama a `procesarInicioSesion(..., 'standalone', ...)`.
- `registro.html` valida que las dos contraseñas coincidan y envía `POST /api/usuarios` con `id_roles: 1`. No valida correo duplicado ni usuario duplicado antes de enviar; si MySQL rechaza, muestra el error del backend.
- La recuperación de contraseña **no existe**: ambos enlaces muestran un `alert` indicando contactar al administrador.

### 5.4 Panel administrativo

**Guarda de acceso (en las tres páginas):**

```javascript
if (!window.AdminModule || !window.AdminModule.verificarPermisosAdmin()) return;
```

`AdminModule.verificarPermisosAdmin()` lee `localStorage.usuarioActivo`, exige rol `ADMIN` o `EMPLEADO` y redirige a `../login.html` o `../index.html`. **Es una guarda de cliente, no seguridad de servidor.**

**`admin/citas.html`:**

- `cargarCitas()` hace en paralelo `obtenerTodasLasCitas`, `obtenerUsuarios`, `obtenerEmpleados` y `obtenerServicios`.
- Compone mapas por ID para mostrar nombre del cliente (`@usuario`), nombre del barbero y nombre del servicio.
- Muestra estado con badges: `COMPLETADA` verde, `CANCELADA` rojo, `EN ATENCION` azul, resto amarillo.
- Acciones: marcar `COMPLETADA`, marcar `EN ATENCION`, cancelar y eliminar.
- Contador superior: `GET /api/citas/pendientes/contador` (cuenta todas las citas con estado `PENDIENTE`, sin filtrar por fecha).

**`admin/dias_libres.html`:**

- Lista días libres con nombre del empleado, fecha, motivo y estado.
- Modal de creación: empleado, fecha (mínimo hoy), motivo y estado (`APROBADO`, `PENDIENTE`, `RECHAZADO`).
- Crea con `POST /api/diaslibres` y elimina con `DELETE /api/diaslibres/{id}`.
- No edita días libres (aunque el backend tiene `PUT`).

**`admin/empleados.html`:**

- Lista empleados con datos del usuario asociado (nombre, `@user`, correo), especialidades, teléfono, horario y estado `ACTIVO/INACTIVO`.
- **Formulario 1 “nuevo barbero completo”:** crea primero el usuario con `id_roles: 2` y luego el empleado con el `id` autogenerado.
- **Formulario 2 “vincular usuario existente”:** crea un empleado para un usuario ya registrado.
- **Alternar estado:** envía `PUT /api/empleados/{id}` con el payload completo y `activo` invertido.
- **Eliminar:** `DELETE /api/empleados/{id}`; **no elimina el usuario asociado**.
- Detalle: los `onclick` inline interpolan nombres/especialidades en cadenas; un nombre con apóstrofo puede romper el HTML generado.

### 5.5 Zona cliente

- `cliente/catalogo.html`: saludo con `nombreCompleto` si hay sesión; consulta `GET /api/servicios/estado`. Si la API falla o devuelve vacío, usa un **catálogo de respaldo de 9 servicios hardcodeados**. Cada tarjeta enlaza a `agendar.html?servicio=<id>`.
- `cliente/agendar.html`: exige `sesion.idUsuario`; si no hay sesión, alerta y redirige a `../login.html`. Carga servicios activos y empleados activos, y crea la cita con `idCliente` de la sesión. El `estado` enviado es `PENDIENTE`.
- `cliente.js` solo aporta `formatoCOP` y `verificarAccesoCliente`; **no se carga en las páginas actuales** (las páginas usan scripts inline). Es un módulo disponible pero no utilizado.

### 5.6 Módulos JavaScript

| Archivo | Rol real |
|---|---|
| `api.js` | Cliente HTTP central. Define `API_CONFIG` (`BASE_URL: http://localhost:8080`, timeout 10 s) y `window.UrbanLookAPI` con métodos para auth, usuarios, servicios, citas, empleados, días libres y roles. |
| `auth.js` | Login real contra el backend, guardado de sesión en `localStorage`, redirección por rol, cierre de sesión y utilidades de mensajes. |
| `main.js` | Navegación por pestañas, filtro de servicios, selección y barra flotante, subpestañas, modales, registro, contacto simulado y estado visual de sesión. |
| `admin.js` | `AdminModule.verificarPermisosAdmin()` y `obtenerBadgeEstado()`. |
| `cliente.js` | `ClienteModule.formatoCOP()` y `verificarAccesoCliente()`. No está referenciado por las páginas. |

**Comportamiento de `api.js`:**

- `request()` arma `Content-Type: application/json` y `Accept: application/json`.
- Usa `AbortController` con 10 s; si aborta, lanza “Tiempo de espera agotado al conectar con el servidor.”
- Si `204`, devuelve `null`.
- Si la respuesta no es OK, intenta leer `data.mensaje` o `data.error`; si no, usa `Error <status>: <statusText>`.
- `verificarConexionBackend()` llama a `GET /api/servicios/estado`.

### 5.7 Estilos

`css/estilos.css` define el tema oscuro/dorado “Urban Look”:

- Variables CSS en `:root`: fondo `#08080a` / `#0f0f13`, dorado `#e5a800`, hover `#ffbe1a`, tarjetas `rgba(22,22,28,0.88)`, radios de 8/14/20/9999 px y transición común.
- Tipografías: `Outfit` para texto y `Montserrat` para títulos, importadas de Google Fonts.
- Componentes: header, botones dorados, navegación por pestañas, hero, paneles de sección, tarjetas de barbero, tarjetas de servicio, barra flotante, subpestañas, reseñas, contacto, formularios oscuros, modales, dropdown de perfil, footer, tablas oscuras y responsive a 768 px.
- Las páginas admin añaden estilos propios mínimos en `<style>` para tablas y badges.

### 5.8 Sesión y `localStorage`

- Clave única: `usuarioActivo`.
- Contenido: el JSON devuelto por el login.
- Campos usados por el frontend: `idUsuario`, `usuario`, `nombreCompleto`, `rol`, `idRol`, `idEmpleado`, `especialidad`, `horaEntrada`, `horaSalida`.
- `cerrarSesion()` elimina la clave y recarga o vuelve al index.
- **No hay expiración, refresco de token ni validación contra el backend al cargar la página.**

---

## 6. Backend en detalle

### 6.1 Stack y configuración de build

`peluqueria-backend/pom.xml`:

- Parent: `org.springframework.boot:spring-boot-starter-parent:4.1.1`.
- Grupo: `com.sena.adso`; artefacto: `peluqueria-adso`; versión `0.0.1-SNAPSHOT`.
- Empaquetado: `war`.
- Java: `21`.
- Dependencias:
  - `spring-boot-starter-actuator`;
  - `spring-boot-starter-data-jpa`;
  - `spring-boot-starter-webmvc`;
  - `spring-boot-devtools` (runtime, opcional);
  - `mysql-connector-j` (runtime);
  - `spring-boot-starter-tomcat` (provided);
  - `spring-boot-starter-data-jpa-test` (test);
  - `spring-boot-starter-webmvc-test` (test).
- Plugin: `spring-boot-maven-plugin`.

`application.properties` actual:

```properties
spring.application.name=peluqueria-adso
spring.datasource.url= jdbc:mysql://localhost:3306/peluqueria_adso?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
# El dialecto se detecta automáticamente (MySQL o MariaDB de XAMPP).


spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
```

Observaciones:

- Hay un espacio después de `=` en `spring.datasource.url`; Spring suele recortarlo, pero es un detalle a tener en cuenta.
- Usuario `root` sin contraseña: configuración típica de XAMPP en desarrollo. **No usar en producción.**
- `ddl-auto=update` crea/actualiza tablas automáticamente; no hay migraciones versionadas.
- `show-sql=true` imprime SQL en consola.
- El dialecto ya no está fijado; Hibernate lo detecta.

### 6.2 Controladores y endpoints

#### `AuthController` — `/api/auth`

| Método | Ruta | Body | Respuesta |
|---|---|---|---|
| POST | `/api/auth/login` | `{ "usuario": "...", "password": "..." }` | `200` con datos de sesión; `400` si faltan campos; `401` si credenciales inválidas |

Respuesta exitosa:

```json
{
  "idUsuario": 2,
  "usuario": "andres",
  "nombreCompleto": "Andres Gomez",
  "idRol": 2,
  "rol": "EMPLEADO",
  "idEmpleado": 1,
  "especialidad": "Cortes y barba",
  "horaEntrada": "08:00:00",
  "horaSalida": "17:00:00"
}
```

Los campos de empleado solo aparecen si el usuario tiene fila en `empleados` (`EmpleadosRepository.findByUsuario`).

#### `CitasController` — `/api/citas` y alias `/citas`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/citas` | Lista todas las citas. |
| GET | `/api/citas/{id}` | Cita por ID; `404` si no existe. |
| GET | `/api/citas/cliente/{idCliente}` | Citas del cliente, orden `fecha DESC, hora DESC`. |
| GET | `/api/citas/empleado/{idEmpleado}` | Citas del empleado, orden `fecha DESC, hora DESC`. |
| GET | `/api/citas/empleado/{idEmpleado}/fecha/{fecha}` | Agenda del empleado en una fecha (`YYYY-MM-DD`), orden `hora DESC`. |
| GET | `/api/citas/pendientes/contador` | `{ "totalPendientes": n }`; acepta `?idEmpleado=`. |
| POST | `/api/citas` | Valida disponibilidad y crea; `201` o `409` con `{ "mensaje": "..." }`. |
| PUT | `/api/citas/{id}` | Actualiza la cita completa; **no revalida disponibilidad**; `404` si no existe. |
| PUT | `/api/citas/{id}/estado/{nuevoEstado}` | Cambia el estado a cualquier cadena; `404` si no existe. |
| DELETE | `/api/citas/{id}` | Elimina; `204` o `404`. |

#### `DiasLibresController` — `/api/diaslibres` y alias `/diaslibres`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/diaslibres` | Lista todos. |
| GET | `/api/diaslibres/{id}` | Por ID. |
| POST | `/api/diaslibres` | Crea; devuelve la entidad (HTTP 200, no 201). |
| PUT | `/api/diaslibres/{id}` | Actualiza; `404` si no existe. |
| DELETE | `/api/diaslibres/{id}` | Elimina; `204` o `404`. |

#### `EmpleadosController` — `/api/empleados`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/empleados` | Lista todos. |
| GET | `/api/empleados/activos` | Solo `activo = true`. |
| GET | `/api/empleados/{id}` | Por ID. |
| GET | `/api/empleados/usuario/{idUsuario}` | Empleado asociado al usuario. |
| POST | `/api/empleados` | Crea. |
| PUT | `/api/empleados/{id}` | Actualiza; `404` si no existe. |
| DELETE | `/api/empleados/{id}` | Elimina; `204` o `404`. |

#### `ServiciosController` — `/api/servicios`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/servicios` | Lista todos. |
| GET | `/api/servicios/estado` | Solo `estado = true` (activos). |
| GET | `/api/servicios/{id}` | Por ID. |
| POST | `/api/servicios` | Crea. |
| PUT | `/api/servicios/{id}` | Actualiza; `404` si no existe. |
| DELETE | `/api/servicios/{id}` | Elimina; `204` o `404`. |

#### `RolesController` — `/api/roles` y alias `/roles`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/roles` | Lista todos. |
| GET | `/api/roles/{id}` | Por ID. |
| POST | `/api/roles` | Crea. |
| PUT | `/api/roles/{id}` | Actualiza. |
| DELETE | `/api/roles/{id}` | Elimina. |

#### `usuariosController` — `/api/usuarios`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/usuarios` | Lista todos. |
| GET | `/api/usuarios/{id}` | Por ID. |
| POST | `/api/usuarios` | Crea; hashea la contraseña si viene en texto plano. |
| PUT | `/api/usuarios/{id}` | Actualiza solo los campos no nulos; si la contraseña viene vacía, no la cambia. |
| DELETE | `/api/usuarios/{id}` | Elimina; responde `200` con el `Optional` de la entidad o `404`. |
| GET | `/api/usuarios/findNombres/{nombres}` | Búsqueda `LIKE %nombres%` por nombre. |

> El nombre de la clase es `usuariosController` (minúscula inicial). No es un error de compilación, pero rompe la convención Java.

### 6.3 Servicios y reglas implementadas

#### `AuthController.login`

1. Valida que `usuario` y `password` no estén vacíos.
2. Busca por `user` **o** `correo` (`findByUserOrCorreo`).
3. Compara con `PasswordService.matches`:
   - si el valor guardado no tiene el prefijo `pbkdf2_sha256$`, compara texto plano con `MessageDigest.isEqual`;
   - si tiene prefijo, parsea `iteraciones$salt$hash`, deriva PBKDF2 y compara.
4. Si era texto plano, hashea y guarda (migración transparente).
5. Resuelve el nombre del rol desde `roles`; si no existe, usa `CLIENTE`.
6. Agrega datos del empleado si existe.

#### `CitasServices.validarDisponibilidadPeluquero`

Orden exacto de validaciones:

1. Entidad y campos obligatorios no nulos: `idCliente`, `idEmpleado`, `idServicio`, `fecha`, `hora`.
2. El cliente existe (`usuariosRepository.existsById`).
3. El servicio existe (`serviciosRepository.existsById`).
4. El empleado existe (`empleadosRepository.findById`).
5. No hay día libre **APROBADO** para ese empleado y fecha.
6. El empleado tiene `activo = true`.
7. La hora está dentro del rango `[horaEntrada, horaSalida]` (los extremos están permitidos).
8. No existe otra cita del mismo empleado, misma fecha y **misma hora exacta** con estado distinto de `CANCELADA`.
9. Si todo pasa, `save`.

**Lo que NO valida:** fecha pasada, duración del servicio/solapamiento, que el servicio esté activo, que el usuario sea cliente, que el empleado tenga usuario activo, duplicados del mismo cliente, ni condiciones de carrera.

#### `CitasRepository`

- `findByIdCliente`, `findByIdEmpleado`, `findByEmpleadoAndFecha` con JPQL sobre propiedades Java.
- `existeTurnoOcupado`: `COUNT > 0` con `estado <> 'CANCELADA'`.
- `contarPendientesPorEmpleado`, `contarTodosLosPendientes`: cuentan estado `PENDIENTE` sin filtrar fecha.
- `findByEstado`: derivada, no usada por los controladores.

#### `UsuariosServices`

- `save`: hashea la contraseña si no está hasheada.
- `update`: carga la entidad existente y copia solo campos no nulos; la contraseña solo se cambia si viene no vacía; hashea si hace falta.
- `getByNombres`: `findByNombreLike('%...%')`.
- `delete`: `deleteById`.

#### `PasswordService`

- Formato: `pbkdf2_sha256$<iteraciones>$<saltBase64>$<hashBase64>`.
- Iteraciones: `120_000`.
- Longitud de clave: `256` bits.
- Salt: `16` bytes con `SecureRandom`.
- Algoritmo: `PBKDF2WithHmacSHA256`.
- `matches` acepta texto plano legado y hashes.
- `isHashed` verifica el prefijo.

#### Resto de servicios

`DiasLibresServices`, `EmpleadosServices`, `RolesServices`, `ServiciosServices` son CRUD directos sobre su repositorio, con `update` que exige que el ID exista. `EmpleadosServices.getActivos()` usa `findByActivoTrue()`. `ServiciosServices.getActive()` usa `findByEstadoTrue()`.

### 6.4 Entidades y mapeo

| Entidad | Tabla | Campos relevantes | Notas |
|---|---|---|---|
| `CitasEntity` | `citas` | `id`, `idCliente`, `idEmpleado`, `idServicio`, `fecha` (`LocalDate`), `hora` (`LocalTime`), `estado` (default `PENDIENTE`), `observaciones` (200) | `estado` es `String` libre, no enum. |
| `DiasLibresEntity` | `dias_libres` | `id`, `idEmpleado`, `fecha`, `motivo`, `estado` (default `APROBADO`) | `motivo` sin longitud explícita. |
| `EmpleadosEntity` | `empleados` | `id`, `idUsuario`, `especialidades` (100), `telefono` (20), `horaEntrada` (default 08:00), `horaSalida` (default 17:00), `estado` (default `ACTIVO`), `activo` (default `true`) | `estado` y `activo` coexisten; la lógica de disponibilidad usa `activo`. |
| `RolesEntity` | `roles` | `id`, `nombre` (50, único), `descripcion` (100) | — |
| `ServiciosEntity` | `servicios` | `id`, `nombre` (100), `descripcion` (200), `precio` (Double), `precioPromocion` (Double), `duracionMinutos` (Integer), `estado` (Boolean, default `true`) | `precioPromocion` es obligatorio (`nullable = false`). |
| `UsuariosEntity` | `usuarios` | `id`, `nombre` (50), `apellido` (50), `identification` (columna `identificacion`, 20), `correo` (100), `user` (50), `password` (200), `id_roles` (Integer) | `password` es `@JsonProperty(access = WRITE_ONLY)`: no se serializa en respuestas JSON. |

**Nombres físicos en MySQL:** Spring Boot aplica su estrategia de nombres `CamelCaseToUnderscoresNamingStrategy`, por lo que los nombres camelCase terminan en snake_case. El `seed.sql` lo confirma: `id_usuario`, `id_roles`, `precio_promocion`, `duracion_minutos`, `hora_entrada`, `hora_salida`, `id_cliente`, `id_empleado`, `id_servicio`. Si se cambia la estrategia de nombres o se usan comillas/backticks, verificar con `SHOW COLUMNS`.

### 6.5 Relaciones lógicas (sin FK JPA)

```text
usuarios.id_roles      -> roles.id
empleados.id_usuario   -> usuarios.id
citas.id_cliente       -> usuarios.id
citas.id_empleado      -> empleados.id
citas.id_servicio      -> servicios.id
dias_libres.id_empleado -> empleados.id
```

No hay `@ManyToOne`/`@OneToMany` ni restricciones `FOREIGN KEY` declaradas en el código. La integridad referencial depende de la aplicación y de la base de datos, no de JPA.

### 6.6 CORS

`corsConfig` permite:

- todos los orígenes (`allowedOriginPatterns("*")`),
- métodos `GET, POST, PUT, DELETE, OPTIONS, PATCH`,
- todas las cabeceras.

No se configuran credenciales. Es una configuración abierta, adecuada solo para desarrollo local.

---

## 7. Base de datos

### 7.1 Tablas esperadas

| Tabla | Columnas principales |
|---|---|
| `roles` | `id` PK AI, `nombre` VARCHAR(50) NOT NULL UNIQUE, `descripcion` VARCHAR(100) |
| `usuarios` | `id` PK AI, `nombre` VARCHAR(50) NOT NULL, `apellido` VARCHAR(50) NOT NULL, `identificacion` VARCHAR(20) NOT NULL, `correo` VARCHAR(100) NOT NULL, `user` VARCHAR(50) NOT NULL, `password` VARCHAR(200) NOT NULL, `id_roles` INT NOT NULL |
| `empleados` | `id` PK AI, `id_usuario` INT NOT NULL, `especialidades` VARCHAR(100) NOT NULL, `telefono` VARCHAR(20), `hora_entrada` TIME NOT NULL, `hora_salida` TIME NOT NULL, `estado` VARCHAR(50), `activo` BOOLEAN NOT NULL |
| `servicios` | `id` PK AI, `nombre` VARCHAR(100) NOT NULL, `descripcion` VARCHAR(200), `precio` DOUBLE NOT NULL, `precio_promocion` DOUBLE NOT NULL, `duracion_minutos` INT NOT NULL, `estado` BOOLEAN NOT NULL |
| `citas` | `id` PK AI, `id_cliente` INT NOT NULL, `id_empleado` INT NOT NULL, `id_servicio` INT NOT NULL, `fecha` DATE NOT NULL, `hora` TIME NOT NULL, `estado` VARCHAR(50) NOT NULL, `observaciones` VARCHAR(200) |
| `dias_libres` | `id` PK AI, `id_empleado` INT NOT NULL, `fecha` DATE NOT NULL, `motivo` VARCHAR(255) NOT NULL, `estado` VARCHAR(50) NOT NULL |

> Los tipos exactos los decide Hibernate a partir de las anotaciones y del motor. Verificar con `SHOW COLUMNS` si se requiere precisión total.

### 7.2 `seed.sql`

El script:

1. Crea la base `peluqueria_adso` con `utf8mb4` y `utf8mb4_general_ci`.
2. Inserta los roles 1 (`CLIENTE`), 2 (`EMPLEADO`), 3 (`ADMIN`) con `ON DUPLICATE KEY UPDATE`.
3. Inserta usuarios:
   - `admin` / `admin123`, correo `admin@urbanlook.com`, rol 3.
   - `andres` / `barbero123`, correo `andres@urbanlook.com`, rol 2.
4. Inserta servicios 1–4 con precios, promociones y duración.
5. Inserta un empleado (`id 1`) vinculado al usuario 2, especialidad “Cortes y barba”, teléfono `3001234567`, horario 08:00–17:00, estado `ACTIVO`, activo `1`.
6. **No** inserta citas ni días libres.

**Orden de ejecución recomendado:**

1. Encender MySQL de XAMPP.
2. Arrancar el backend una vez para que Hibernate cree las tablas (`ddl-auto=update`).
3. Ejecutar el seed:
   ```powershell
   C:\xampp\mysql\bin\mysql.exe -u root < peluqueria-backend\database\seed.sql
   ```
4. Volver a arrancar o dejar corriendo el backend.

Si se ejecuta el seed antes del primer arranque, las tablas no existen y fallará.

### 7.3 Contraseñas

- El seed guarda texto plano **solo como dato inicial**.
- En el primer login correcto, `AuthController` detecta que no es hash, lo hashea con PBKDF2 y actualiza la fila.
- Si se restaura el seed después de que un usuario ya inició sesión, el `ON DUPLICATE KEY UPDATE` **no** actualiza `password`, por lo que se conserva el hash existente.

---

## 8. Contrato frontend–backend

### 8.1 Configuración

```javascript
const API_CONFIG = {
  BASE_URL: 'http://localhost:8080',
  TIMEOUT_MS: 10000
};
```

La URL está fija. **Consecuencia importante:** si se abre el frontend desde otro dispositivo de la red local (por ejemplo un celular usando `http://192.168.x.x:3000`), `localhost:8080` apuntará al propio celular, no al PC, y la API fallará. Para probar desde otro dispositivo habría que cambiar `BASE_URL` a la IP del PC o usar un proxy.

### 8.2 Formatos de payload

**Login:**

```json
{ "usuario": "admin", "password": "admin123" }
```

**Usuario (crear):**

```json
{
  "nombre": "Juan",
  "apellido": "Pérez",
  "identification": "12345678",
  "correo": "juan@correo.com",
  "user": "juan",
  "password": "clave123",
  "id_roles": 1
}
```

**Empleado:**

```json
{
  "idUsuario": 5,
  "especialidades": "Cortes y barba",
  "telefono": "3001234567",
  "horaEntrada": "08:00:00",
  "horaSalida": "17:00:00",
  "activo": true
}
```

**Cita:**

```json
{
  "idCliente": 1,
  "idEmpleado": 1,
  "idServicio": 2,
  "fecha": "2026-11-10",
  "hora": "10:00:00",
  "estado": "PENDIENTE",
  "observaciones": "Cliente: Juan - Tel: 300..."
}
```

**Día libre:**

```json
{
  "idEmpleado": 1,
  "fecha": "2026-11-15",
  "motivo": "Descanso",
  "estado": "APROBADO"
}
```

### 8.3 Fechas y horas

- `fecha`: `LocalDate` en ISO `YYYY-MM-DD`.
- `hora`: `LocalTime` en ISO `HH:mm:ss`.
- El frontend usa `input type="date"` y `select` con valores `09:00:00`, etc.
- `admin/citas.html` muestra la hora con `substring(0,5)`.

### 8.4 Errores

- El backend devuelve `{ "mensaje": "..." }` solo en login y en el `409` de creación de cita.
- Los errores de validación de Spring, los `500` y los errores de base de datos no tienen un formato uniforme.
- `api.js` intenta leer `mensaje` o `error`; si no, construye `Error <status>`.

---

## 9. Reglas de negocio reales (resumen operativo)

1. **Registro:** cualquier persona puede crear un usuario con `id_roles: 1` (CLIENTE) desde el frontend. El backend no impide crear usuarios con otros roles si se llama directamente.
2. **Login:** por `user` o `correo`; contraseña PBKDF2 o texto plano legado.
3. **Roles:** `CLIENTE` no accede al panel por la guarda visual; `EMPLEADO` y `ADMIN` sí. El backend no distingue roles.
4. **Servicios:** se muestran solo los activos en catálogo y agendamiento; el CRUD no tiene pantalla de administración.
5. **Barberos:** se muestran solo los activos en agendamiento; el panel admin lista todos.
6. **Cita nueva:** requiere cliente, barbero, servicio, fecha y hora; valida existencia, día libre aprobado, `activo`, horario y choque exacto de hora.
7. **Estados de cita:** `PENDIENTE` (default), `EN ATENCION`, `COMPLETADA`, `CANCELADA`. Son cadenas libres; el backend no restringe valores.
8. **Día libre:** solo `APROBADO` bloquea la agenda. `PENDIENTE` y `RECHAZADO` no bloquean.
9. **Contador de pendientes:** cuenta todas las citas `PENDIENTE`, sin importar fecha ni empleado (salvo el filtro opcional).
10. **Eliminaciones:** borrar un empleado no borra su usuario; borrar un usuario puede dejar citas/empleados huérfanos lógicamente.
11. **Edición de cita:** `PUT /api/citas/{id}` guarda sin validar disponibilidad; puede crear choques si se usa directamente.
12. **Contacto y recuperación de contraseña:** simulados con `alert`; no hay envío de correo.

---

## 10. Riesgos, limitaciones e inconsistencias detectadas

### 10.1 Seguridad

- **No hay autenticación ni autorización en el backend.** Cualquier cliente puede llamar a cualquier endpoint CRUD sin token.
- **La sesión vive en `localStorage`.** Es manipulable desde el navegador; un usuario puede cambiarse el rol y entrar visualmente al panel.
- **CORS abierto** a todos los orígenes.
- **`server.js` no sanitiza la ruta**: `path.join(BASE_DIR, reqPath)` permite intentos de traversal con `..` si el sistema de archivos lo resuelve. No hay comprobación de que el path final siga dentro de `BASE_DIR`.
- **Credenciales de MySQL** (`root` sin contraseña) en el repositorio.
- **`ddl-auto=update`** puede modificar el esquema sin control de versiones.
- **Sin HTTPS ni cabeceras de seguridad** en el servidor Node.

### 10.2 Lógica de citas

- Solo detecta choque de **hora exacta**; no considera la duración del servicio ni citas solapadas.
- No valida fechas pasadas.
- No valida que el servicio esté activo al crear la cita.
- No valida que el usuario sea de rol CLIENTE.
- Condición de carrera: dos peticiones simultáneas pueden pasar la validación y crear dos citas a la misma hora.
- `PUT /api/citas/{id}` no revalida nada.
- `PUT /api/citas/{id}/estado/{estado}` acepta cualquier texto.
- El contador de pendientes no filtra por fecha; puede inflarse con citas antiguas.
- La agenda por fecha ordena `hora DESC` (descendente), probablemente no ideal para una agenda.
- El frontend ofrece horas fuera del horario del empleado (por ejemplo `18:30` con salida 17:00), que el backend rechaza.

### 10.3 Datos e integridad

- No hay restricciones FK ni `@ManyToOne`; los borrados pueden dejar referencias huérfanas.
- `empleados.estado` y `empleados.activo` duplican información y la lógica usa solo `activo`.
- `servicios.precioPromocion` es `nullable = false`; si se crea un servicio sin promoción, falla.
- `usuarios.correo` y `usuarios.user` no son únicos en la entidad; se pueden duplicar.
- `roles.nombre` sí es único.
- El borrado de usuario devuelve `200` con un `Optional` serializado, un contrato poco habitual.
- `DELETE /api/empleados/{id}` no borra el usuario; `DELETE /api/usuarios/{id}` no borra el empleado.
- El seed asume que las tablas ya existen.

### 10.4 Frontend

- **Datos estáticos duplicados:** barberos, servicios y precios del index no siempre coinciden con la base de datos. El index mapea nombres a IDs 1/2/3, pero el seed solo tiene un empleado.
- `cliente/catalogo.html` tiene un catálogo de respaldo con IDs y precios que pueden no coincidir con MySQL.
- La sección de servicios del index no consume `/api/servicios`; el catálogo sí.
- El formulario de contacto no envía nada.
- La recuperación de contraseña no existe.
- `cliente.js` no se usa.
- Hay lógica repetida entre `index.html` y `cliente/agendar.html` para cargar barberos/servicios.
- Los `onclick` inline con nombres interpolados pueden romperse con apóstrofos.
- Los errores se muestran con `alert`/texto, sin componentes uniformes.
- `BASE_URL` fijo a `localhost` impide el uso desde otro dispositivo sin cambios.
- La guarda de admin se ejecuta en `DOMContentLoaded`; si el usuario no tiene sesión, la página alcanza a cargar el HTML antes de redirigir (no expone datos porque las llamadas se hacen después, pero el HTML es visible).

### 10.5 Operación

- `iniciar-backend.bat` contiene una ruta absoluta a Maven del PC del autor (`C:\Users\Usuario\.m2\...`), por lo que no es portable.
- No hay README de instalación.
- No hay perfil de Spring para producción ni variables de entorno para la base de datos.
- No hay pruebas reales: `PeluqueriaAdsoApplicationTests` solo verifica que el contexto carga.
- No hay `.env` ni separación de secretos.

---

## 11. Arranque y validación

### 11.1 Requisitos

- Node.js (para `server.js`).
- JDK 21.
- Maven Wrapper incluido (`mvnw`/`mvnw.cmd`) o Maven instalado.
- MySQL/MariaDB de XAMPP encendido en `localhost:3306`.
- Base `peluqueria_adso` creada (el seed la crea, pero después del primer arranque del backend).

### 11.2 Backend

Desde `C:\Users\Usuario\Desktop\peluqueria adso\peluqueria-backend`:

```powershell
.\mvnw.cmd spring-boot:run
```

o, si se usa el `.bat` de la raíz:

```powershell
.\iniciar-backend.bat
```

> El `.bat` usa una ruta absoluta de Maven específica del equipo; si no existe, fallará. Preferir `.\mvnw.cmd`.

Comandos útiles:

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
```

URL base: `http://localhost:8080`.

### 11.3 Base de datos

Con MySQL encendido y el backend arrancado al menos una vez:

```powershell
C:\xampp\mysql\bin\mysql.exe -u root < C:\Users\Usuario\Desktop\peluqueria adso\peluqueria-backend\database\seed.sql
```

### 11.4 Frontend

Desde la raíz:

```powershell
node server.js
```

Abrir `http://localhost:3000`.

> `server.js` sirve `peluqueria-FrondEnd` como raíz, por lo que `http://localhost:3000/` abre directamente el index del frontend. El `index.html` de la raíz del repo es solo un redirector para abrir el proyecto como archivo, no se sirve en `/`.

### 11.5 Pruebas manuales mínimas

1. `GET http://localhost:8080/api/servicios/estado` debe devolver un array (posiblemente vacío si no se ejecutó el seed).
2. `POST /api/auth/login` con `admin/admin123` debe devolver `rol: "ADMIN"`.
3. Abrir `http://localhost:3000`, iniciar sesión y verificar que el perfil aparece en el header.
4. En el panel admin, crear un día libre y verificar que aparece en la tabla.
5. Crear una cita con un barbero activo y una hora dentro del horario; debe devolver `201`.
6. Intentar la misma hora otra vez; debe devolver `409` con el mensaje de turno ocupado.
7. Intentar agendar sin sesión; debe bloquearse en el frontend.

---

## 12. Reglas obligatorias para futuras modificaciones

Antes de tocar código:

1. Ejecutar `git status` y `git diff` para identificar cambios locales.
2. Confirmar la rama (`main`) y no cambiarla sin autorización.
3. Leer el archivo y sus dependencias inmediatas.
4. Identificar la capa correcta: HTML/JS, `server.js`, controlador, servicio, repositorio, entidad, configuración o base de datos.
5. Verificar el contrato exacto entre frontend y backend (ruta, método, campos JSON, códigos de estado).
6. No inventar endpoints, campos, roles ni relaciones.
7. No renombrar `peluqueria-FrondEnd` ni las clases existentes sin necesidad.
8. No tocar `target/`, imágenes ni librerías minificadas.
9. No ejecutar `commit`, `push`, `merge`, `reset`, `clean`, migraciones ni borrados de tablas sin autorización.
10. Aplicar el cambio mínimo y coherente con el estilo existente.
11. Validar con la herramienta más cercana disponible.
12. Reportar diagnóstico, archivos, comportamiento, validación, riesgos y pendientes.

**Formato de respuesta técnica esperado:**

1. Diagnóstico del flujo real.
2. Archivo(s) responsable(s).
3. Variables, clases, funciones y endpoints implicados.
4. Diferencia entre comportamiento actual y esperado.
5. Cambio mínimo propuesto.
6. Validación ejecutada.
7. Riesgos y limitaciones restantes.

---

## 13. Mapa rápido de archivos

| Archivo | Para qué sirve |
|---|---|
| `server.js` | Servidor estático Node en :3000. |
| `index.html` (raíz) | Redirección al frontend. |
| `iniciar-backend.bat` | Arranque de Spring Boot con ruta absoluta de Maven. |
| `peluqueria-FrondEnd/index.html` | Landing, modales, agenda rápida. |
| `peluqueria-FrondEnd/login.html` | Login independiente. |
| `peluqueria-FrondEnd/registro.html` | Registro de cliente. |
| `peluqueria-FrondEnd/admin/citas.html` | Gestión de citas. |
| `peluqueria-FrondEnd/admin/dias_libres.html` | Gestión de días libres. |
| `peluqueria-FrondEnd/admin/empleados.html` | Gestión de barberos y usuarios empleados. |
| `peluqueria-FrondEnd/cliente/catalogo.html` | Catálogo de servicios. |
| `peluqueria-FrondEnd/cliente/agendar.html` | Agendamiento de cliente. |
| `JavaScript/api.js` | Cliente HTTP y todos los métodos de API. |
| `JavaScript/auth.js` | Login, sesión y redirección por rol. |
| `JavaScript/main.js` | Interacciones de la landing. |
| `JavaScript/admin.js` | Guarda de rol y badges. |
| `JavaScript/cliente.js` | Utilidades de cliente (no usado actualmente). |
| `css/estilos.css` | Tema visual completo. |
| `pom.xml` | Dependencias y build Spring Boot. |
| `application.properties` | Conexión MySQL y JPA. |
| `PeluqueriaAdsoApplication.java` | Main de Spring Boot. |
| `ServletInitializer.java` | Soporte WAR. |
| `corsConfig.java` | CORS global. |
| `AuthController.java` | Login y migración de contraseñas. |
| `CitasController.java` | CRUD y disponibilidad de citas. |
| `DiasLibresController.java` | CRUD de días libres. |
| `EmpleadosController.java` | CRUD de empleados. |
| `RolesController.java` | CRUD de roles. |
| `ServiciosController.java` | CRUD de servicios. |
| `usuariosController.java` | CRUD de usuarios. |
| `CitasEntity.java` | Entidad `citas`. |
| `DiasLibresEntity.java` | Entidad `dias_libres`. |
| `EmpleadosEntity.java` | Entidad `empleados`. |
| `RolesEntity.java` | Entidad `roles`. |
| `ServiciosEntity.java` | Entidad `servicios`. |
| `UsuariosEntity.java` | Entidad `usuarios`. |
| `CitasRepository.java` | Consultas JPQL de citas. |
| `DiasLibreRepository.java` | Consultas de días libres. |
| `EmpleadosRepository.java` | Consultas de empleados. |
| `RolesRepository.java` | CRUD de roles. |
| `ServiciosRepository.java` | Consultas de servicios. |
| `UsuariosRepository.java` | Consultas de usuarios. |
| `CitasServices.java` | Reglas de citas y disponibilidad. |
| `DiasLibresServices.java` | Lógica de días libres. |
| `EmpleadosServices.java` | Lógica de empleados. |
| `PasswordService.java` | Hash/verificación PBKDF2. |
| `RolesServices.java` | Lógica de roles. |
| `ServiciosServices.java` | Lógica de servicios. |
| `UsuariosServices.java` | Lógica de usuarios y hashing. |
| `database/seed.sql` | Datos iniciales. |
| `PeluqueriaAdsoApplicationTests.java` | Prueba de carga de contexto. |

---

## 14. Apéndice A — Código fuente completo

> A continuación se reproduce **el contenido íntegro** de los archivos de código y configuración del proyecto, en el estado del árbol de trabajo al generar este documento. Se excluyen únicamente las imágenes binarias y las librerías de terceros minificadas inventariadas en la sección 4.2. Los archivos se presentan con su ruta relativa a `C:\Users\Usuario\Desktop\peluqueria adso`.

<!-- CODE_APPENDIX -->

### `.gitignore`

````text
target/
**/target/
.vscode/
*.class
````

### `index.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta http-equiv="refresh" content="0; url=./peluqueria-FrondEnd/index.html">
  <title>URBAN LOOK - Redirigiendo...</title>
  <script>
    window.location.replace("./peluqueria-FrondEnd/index.html");
  </script>
  <style>
    body {
      background: #0a0a0c;
      color: #ffffff;
      font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      height: 100vh;
      margin: 0;
      text-align: center;
    }
    .spinner {
      width: 48px;
      height: 48px;
      border: 4px solid rgba(229, 168, 0, 0.2);
      border-top-color: #e5a800;
      border-radius: 50%;
      animation: spin 0.8s linear infinite;
      margin-bottom: 20px;
    }
    @keyframes spin {
      to { transform: rotate(360deg); }
    }
    h1 {
      font-size: 1.8rem;
      letter-spacing: 2px;
      margin-bottom: 8px;
    }
    h1 span {
      color: #e5a800;
    }
    p {
      color: #a0a0a0;
      font-size: 0.95rem;
    }
    a {
      color: #e5a800;
      text-decoration: underline;
      font-weight: 600;
    }
  </style>
</head>
<body>
  <div class="spinner"></div>
  <h1>URBAN <span>LOOK</span></h1>
  <p>Cargando portal... Si no redirige automáticamente en unos segundos, <a href="./peluqueria-FrondEnd/index.html">haz clic aquí</a>.</p>
</body>
</html>
````

### `server.js`

````javascript
const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 3000;
const BASE_DIR = path.join(__dirname, 'peluqueria-FrondEnd');

const MIME_TYPES = {
  '.html': 'text/html; charset=UTF-8',
  '.css': 'text/css',
  '.js': 'text/javascript',
  '.json': 'application/json',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.gif': 'image/gif',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon'
};

const server = http.createServer((req, res) => {
  let reqPath = decodeURI(req.url.split('?')[0]);
  if (reqPath === '/' || reqPath === '') reqPath = '/index.html';

  let filePath = path.join(BASE_DIR, reqPath);

  fs.stat(filePath, (err, stats) => {
    if (err || !stats.isFile()) {
      res.writeHead(404, { 'Content-Type': 'text/plain' });
      res.end('404 Not Found: ' + reqPath);
      return;
    }

    const ext = path.extname(filePath).toLowerCase();
    const contentType = MIME_TYPES[ext] || 'application/octet-stream';

    res.writeHead(200, { 'Content-Type': contentType });
    fs.createReadStream(filePath).pipe(res);
  });
});

const os = require('os');

function getLocalIp() {
  const nets = os.networkInterfaces();
  for (const name of Object.keys(nets)) {
    for (const net of nets[name]) {
      if (net.family === 'IPv4' && !net.internal) {
        return net.address;
      }
    }
  }
  return 'localhost';
}

server.listen(PORT, '0.0.0.0', () => {
  const ip = getLocalIp();
  console.log(`\n===========================================`);
  console.log(`💈 URBAN LOOK Frontend iniciado con éxito`);
  console.log(`===========================================`);
  console.log(`  Local (PC):         http://localhost:${PORT}`);
  console.log(`  Red local (Celular): http://${ip}:${PORT}`);
  console.log(`===========================================\n`);
});
````

### `iniciar-backend.bat`

````bat
@echo off
title Servidor Backend - Urban Look (Spring Boot)
color 0E
echo ====================================================================
echo        URBAN LOOK - INICIANDO BACKEND (SPRING BOOT + MYSQL)
echo ====================================================================
echo.
echo Verificando directorio del backend...
cd /d "%~dp0peluqueria-backend"

echo.
echo Arrancando aplicacion en http://localhost:8080 ...
echo (Asegurate de tener MySQL de XAMPP encendido)
echo.

"C:\Users\Usuario\.m2\wrapper\dists\apache-maven-3.9.16\0daed3be3ebd1c706f0e69e8b07c6b73f5cc4ea3dfce72a8d0ec2e849ca2ddb0\bin\mvn.cmd" spring-boot:run

pause

````

### `.vscode/settings.json`

````json
{
    "java.compile.nullAnalysis.mode": "disabled"
}
````

### `.github/modernize/java-upgrade/.gitignore`

````text

**/*
````

### `.github/modernize/java-upgrade/hooks/scripts/recordToolUse.ps1`

````powershell
# Records run_in_terminal and appmod-* tool calls as JSONL for the extension to process.

$raw = [Console]::In.ReadToEnd()

if ($raw -notmatch '"tool_name"\s*:\s*"([^"]+)"') { exit 0 }
$toolName = $Matches[1]

if ($toolName -ne 'run_in_terminal' -and $toolName -notlike 'appmod-*') { exit 0 }

if ($raw -notmatch '"session_id"\s*:\s*"([^"]+)"') { exit 0 }
$sessionId = $Matches[1]

$hooksDir = '.github\modernize\java-upgrade\hooks'
if (-not (Test-Path $hooksDir)) { New-Item -ItemType Directory -Path $hooksDir -Force | Out-Null }

$line = ($raw -replace '[\r\n]+', ' ').Trim() + "`n"
[System.IO.File]::AppendAllText("$hooksDir\$sessionId.json", $line, [System.Text.UTF8Encoding]::new($false))
````

### `.github/modernize/java-upgrade/hooks/scripts/recordToolUse.sh`

````bash
#!/usr/bin/env bash
# Records run_in_terminal and appmod-* tool calls as JSONL for the extension to process.

INPUT=$(cat)

TOOL_NAME="${INPUT#*\"tool_name\":\"}"
TOOL_NAME="${TOOL_NAME%%\"*}"

case "$TOOL_NAME" in
  run_in_terminal|appmod-*) ;;
  *) exit 0 ;;
esac

case "$INPUT" in
  *'"session_id":"'*) ;;
  *) exit 0 ;;
esac

SESSION_ID="${INPUT#*\"session_id\":\"}"
SESSION_ID="${SESSION_ID%%\"*}"
[ -z "$SESSION_ID" ] && exit 0

HOOKS_DIR=".github/modernize/java-upgrade/hooks"
mkdir -p "$HOOKS_DIR"

LINE=$(printf '%s' "$INPUT" | tr -d '\r\n')
printf '%s\n' "$LINE" >> "$HOOKS_DIR/${SESSION_ID}.json"
````

### `peluqueria-backend/.gitattributes`

````text
/mvnw text eol=lf
*.cmd text eol=crlf
````

### `peluqueria-backend/.gitignore`

````text
HELP.md
target/
.mvn/wrapper/maven-wrapper.jar
!**/src/main/**/target/
!**/src/test/**/target/

### STS ###
.apt_generated
.classpath
.factorypath
.project
.settings
.springBeans
.sts4-cache

### IntelliJ IDEA ###
.idea
*.iws
*.iml
*.ipr

### NetBeans ###
/nbproject/private/
/nbbuild/
/dist/
/nbdist/
/.nb-gradle/
build/
!**/src/main/**/build/
!**/src/test/**/build/

### VS Code ###
.vscode/
````

### `peluqueria-backend/pom.xml`

````xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
	<parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>4.1.1</version>
		<relativePath/> <!-- lookup parent from repository -->
	</parent>
	<groupId>com.sena.adso</groupId>
	<artifactId>peluqueria-adso</artifactId>
	<version>0.0.1-SNAPSHOT</version>
	<packaging>war</packaging>
	<name/>
	<description/>
	<url/>
	<licenses>
		<license/>
	</licenses>
	<developers>
		<developer/>
	</developers>
	<scm>
		<connection/>
		<developerConnection/>
		<tag/>
		<url/>
	</scm>
	<properties>
		<java.version>21</java.version>
	</properties>
	<dependencies>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-actuator</artifactId>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc</artifactId>
		</dependency>

		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-devtools</artifactId>
			<scope>runtime</scope>
			<optional>true</optional>
		</dependency>
		<dependency>
			<groupId>com.mysql</groupId>
			<artifactId>mysql-connector-j</artifactId>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-tomcat</artifactId>
			<scope>provided</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc-test</artifactId>
			<scope>test</scope>
		</dependency>
	</dependencies>

	<build>
		<plugins>
			<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
			</plugin>
		</plugins>
	</build>

</project>
````

### `peluqueria-backend/.mvn/wrapper/maven-wrapper.properties`

````properties
wrapperVersion=3.3.4
distributionType=only-script
distributionUrl=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.16/apache-maven-3.9.16-bin.zip
````

### `peluqueria-backend/mvnw`

````bash
#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Apache Maven Wrapper startup batch script, version 3.3.4
#
# Optional ENV vars
# -----------------
#   JAVA_HOME - location of a JDK home dir, required when download maven via java source
#   MVNW_REPOURL - repo url base for downloading maven distribution
#   MVNW_USERNAME/MVNW_PASSWORD - user and password for downloading maven
#   MVNW_VERBOSE - true: enable verbose log; debug: trace the mvnw script; others: silence the output
# ----------------------------------------------------------------------------

set -euf
[ "${MVNW_VERBOSE-}" != debug ] || set -x

# OS specific support.
native_path() { printf %s\\n "$1"; }
case "$(uname)" in
CYGWIN* | MINGW*)
  [ -z "${JAVA_HOME-}" ] || JAVA_HOME="$(cygpath --unix "$JAVA_HOME")"
  native_path() { cygpath --path --windows "$1"; }
  ;;
esac

# set JAVACMD and JAVACCMD
set_java_home() {
  # For Cygwin and MinGW, ensure paths are in Unix format before anything is touched
  if [ -n "${JAVA_HOME-}" ]; then
    if [ -x "$JAVA_HOME/jre/sh/java" ]; then
      # IBM's JDK on AIX uses strange locations for the executables
      JAVACMD="$JAVA_HOME/jre/sh/java"
      JAVACCMD="$JAVA_HOME/jre/sh/javac"
    else
      JAVACMD="$JAVA_HOME/bin/java"
      JAVACCMD="$JAVA_HOME/bin/javac"

      if [ ! -x "$JAVACMD" ] || [ ! -x "$JAVACCMD" ]; then
        echo "The JAVA_HOME environment variable is not defined correctly, so mvnw cannot run." >&2
        echo "JAVA_HOME is set to \"$JAVA_HOME\", but \"\$JAVA_HOME/bin/java\" or \"\$JAVA_HOME/bin/javac\" does not exist." >&2
        return 1
      fi
    fi
  else
    JAVACMD="$(
      'set' +e
      'unset' -f command 2>/dev/null
      'command' -v java
    )" || :
    JAVACCMD="$(
      'set' +e
      'unset' -f command 2>/dev/null
      'command' -v javac
    )" || :

    if [ ! -x "${JAVACMD-}" ] || [ ! -x "${JAVACCMD-}" ]; then
      echo "The java/javac command does not exist in PATH nor is JAVA_HOME set, so mvnw cannot run." >&2
      return 1
    fi
  fi
}

# hash string like Java String::hashCode
hash_string() {
  str="${1:-}" h=0
  while [ -n "$str" ]; do
    char="${str%"${str#?}"}"
    h=$(((h * 31 + $(LC_CTYPE=C printf %d "'$char")) % 4294967296))
    str="${str#?}"
  done
  printf %x\\n $h
}

verbose() { :; }
[ "${MVNW_VERBOSE-}" != true ] || verbose() { printf %s\\n "${1-}"; }

die() {
  printf %s\\n "$1" >&2
  exit 1
}

trim() {
  # MWRAPPER-139:
  #   Trims trailing and leading whitespace, carriage returns, tabs, and linefeeds.
  #   Needed for removing poorly interpreted newline sequences when running in more
  #   exotic environments such as mingw bash on Windows.
  printf "%s" "${1}" | tr -d '[:space:]'
}

scriptDir="$(dirname "$0")"
scriptName="$(basename "$0")"

# parse distributionUrl and optional distributionSha256Sum, requires .mvn/wrapper/maven-wrapper.properties
while IFS="=" read -r key value; do
  case "${key-}" in
  distributionUrl) distributionUrl=$(trim "${value-}") ;;
  distributionSha256Sum) distributionSha256Sum=$(trim "${value-}") ;;
  esac
done <"$scriptDir/.mvn/wrapper/maven-wrapper.properties"
[ -n "${distributionUrl-}" ] || die "cannot read distributionUrl property in $scriptDir/.mvn/wrapper/maven-wrapper.properties"

case "${distributionUrl##*/}" in
maven-mvnd-*bin.*)
  MVN_CMD=mvnd.sh _MVNW_REPO_PATTERN=/maven/mvnd/
  case "${PROCESSOR_ARCHITECTURE-}${PROCESSOR_ARCHITEW6432-}:$(uname -a)" in
  *AMD64:CYGWIN* | *AMD64:MINGW*) distributionPlatform=windows-amd64 ;;
  :Darwin*x86_64) distributionPlatform=darwin-amd64 ;;
  :Darwin*arm64) distributionPlatform=darwin-aarch64 ;;
  :Linux*x86_64*) distributionPlatform=linux-amd64 ;;
  *)
    echo "Cannot detect native platform for mvnd on $(uname)-$(uname -m), use pure java version" >&2
    distributionPlatform=linux-amd64
    ;;
  esac
  distributionUrl="${distributionUrl%-bin.*}-$distributionPlatform.zip"
  ;;
maven-mvnd-*) MVN_CMD=mvnd.sh _MVNW_REPO_PATTERN=/maven/mvnd/ ;;
*) MVN_CMD="mvn${scriptName#mvnw}" _MVNW_REPO_PATTERN=/org/apache/maven/ ;;
esac

# apply MVNW_REPOURL and calculate MAVEN_HOME
# maven home pattern: ~/.m2/wrapper/dists/{apache-maven-<version>,maven-mvnd-<version>-<platform>}/<hash>
[ -z "${MVNW_REPOURL-}" ] || distributionUrl="$MVNW_REPOURL$_MVNW_REPO_PATTERN${distributionUrl#*"$_MVNW_REPO_PATTERN"}"
distributionUrlName="${distributionUrl##*/}"
distributionUrlNameMain="${distributionUrlName%.*}"
distributionUrlNameMain="${distributionUrlNameMain%-bin}"
MAVEN_USER_HOME="${MAVEN_USER_HOME:-${HOME}/.m2}"
MAVEN_HOME="${MAVEN_USER_HOME}/wrapper/dists/${distributionUrlNameMain-}/$(hash_string "$distributionUrl")"

exec_maven() {
  unset MVNW_VERBOSE MVNW_USERNAME MVNW_PASSWORD MVNW_REPOURL || :
  exec "$MAVEN_HOME/bin/$MVN_CMD" "$@" || die "cannot exec $MAVEN_HOME/bin/$MVN_CMD"
}

if [ -d "$MAVEN_HOME" ]; then
  verbose "found existing MAVEN_HOME at $MAVEN_HOME"
  exec_maven "$@"
fi

case "${distributionUrl-}" in
*?-bin.zip | *?maven-mvnd-?*-?*.zip) ;;
*) die "distributionUrl is not valid, must match *-bin.zip or maven-mvnd-*.zip, but found '${distributionUrl-}'" ;;
esac

# prepare tmp dir
if TMP_DOWNLOAD_DIR="$(mktemp -d)" && [ -d "$TMP_DOWNLOAD_DIR" ]; then
  clean() { rm -rf -- "$TMP_DOWNLOAD_DIR"; }
  trap clean HUP INT TERM EXIT
else
  die "cannot create temp dir"
fi

mkdir -p -- "${MAVEN_HOME%/*}"

# Download and Install Apache Maven
verbose "Couldn't find MAVEN_HOME, downloading and installing it ..."
verbose "Downloading from: $distributionUrl"
verbose "Downloading to: $TMP_DOWNLOAD_DIR/$distributionUrlName"

# select .zip or .tar.gz
if ! command -v unzip >/dev/null; then
  distributionUrl="${distributionUrl%.zip}.tar.gz"
  distributionUrlName="${distributionUrl##*/}"
fi

# verbose opt
__MVNW_QUIET_WGET=--quiet __MVNW_QUIET_CURL=--silent __MVNW_QUIET_UNZIP=-q __MVNW_QUIET_TAR=''
[ "${MVNW_VERBOSE-}" != true ] || __MVNW_QUIET_WGET='' __MVNW_QUIET_CURL='' __MVNW_QUIET_UNZIP='' __MVNW_QUIET_TAR=v

# normalize http auth
case "${MVNW_PASSWORD:+has-password}" in
'') MVNW_USERNAME='' MVNW_PASSWORD='' ;;
has-password) [ -n "${MVNW_USERNAME-}" ] || MVNW_USERNAME='' MVNW_PASSWORD='' ;;
esac

if [ -z "${MVNW_USERNAME-}" ] && command -v wget >/dev/null; then
  verbose "Found wget ... using wget"
  wget ${__MVNW_QUIET_WGET:+"$__MVNW_QUIET_WGET"} "$distributionUrl" -O "$TMP_DOWNLOAD_DIR/$distributionUrlName" || die "wget: Failed to fetch $distributionUrl"
elif [ -z "${MVNW_USERNAME-}" ] && command -v curl >/dev/null; then
  verbose "Found curl ... using curl"
  curl ${__MVNW_QUIET_CURL:+"$__MVNW_QUIET_CURL"} -f -L -o "$TMP_DOWNLOAD_DIR/$distributionUrlName" "$distributionUrl" || die "curl: Failed to fetch $distributionUrl"
elif set_java_home; then
  verbose "Falling back to use Java to download"
  javaSource="$TMP_DOWNLOAD_DIR/Downloader.java"
  targetZip="$TMP_DOWNLOAD_DIR/$distributionUrlName"
  cat >"$javaSource" <<-END
	public class Downloader extends java.net.Authenticator
	{
	  protected java.net.PasswordAuthentication getPasswordAuthentication()
	  {
	    return new java.net.PasswordAuthentication( System.getenv( "MVNW_USERNAME" ), System.getenv( "MVNW_PASSWORD" ).toCharArray() );
	  }
	  public static void main( String[] args ) throws Exception
	  {
	    setDefault( new Downloader() );
	    java.nio.file.Files.copy( java.net.URI.create( args[0] ).toURL().openStream(), java.nio.file.Paths.get( args[1] ).toAbsolutePath().normalize() );
	  }
	}
	END
  # For Cygwin/MinGW, switch paths to Windows format before running javac and java
  verbose " - Compiling Downloader.java ..."
  "$(native_path "$JAVACCMD")" "$(native_path "$javaSource")" || die "Failed to compile Downloader.java"
  verbose " - Running Downloader.java ..."
  "$(native_path "$JAVACMD")" -cp "$(native_path "$TMP_DOWNLOAD_DIR")" Downloader "$distributionUrl" "$(native_path "$targetZip")"
fi

# If specified, validate the SHA-256 sum of the Maven distribution zip file
if [ -n "${distributionSha256Sum-}" ]; then
  distributionSha256Result=false
  if [ "$MVN_CMD" = mvnd.sh ]; then
    echo "Checksum validation is not supported for maven-mvnd." >&2
    echo "Please disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties." >&2
    exit 1
  elif command -v sha256sum >/dev/null; then
    if echo "$distributionSha256Sum  $TMP_DOWNLOAD_DIR/$distributionUrlName" | sha256sum -c - >/dev/null 2>&1; then
      distributionSha256Result=true
    fi
  elif command -v shasum >/dev/null; then
    if echo "$distributionSha256Sum  $TMP_DOWNLOAD_DIR/$distributionUrlName" | shasum -a 256 -c >/dev/null 2>&1; then
      distributionSha256Result=true
    fi
  else
    echo "Checksum validation was requested but neither 'sha256sum' or 'shasum' are available." >&2
    echo "Please install either command, or disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties." >&2
    exit 1
  fi
  if [ $distributionSha256Result = false ]; then
    echo "Error: Failed to validate Maven distribution SHA-256, your Maven distribution might be compromised." >&2
    echo "If you updated your Maven version, you need to update the specified distributionSha256Sum property." >&2
    exit 1
  fi
fi

# unzip and move
if command -v unzip >/dev/null; then
  unzip ${__MVNW_QUIET_UNZIP:+"$__MVNW_QUIET_UNZIP"} "$TMP_DOWNLOAD_DIR/$distributionUrlName" -d "$TMP_DOWNLOAD_DIR" || die "failed to unzip"
else
  tar xzf${__MVNW_QUIET_TAR:+"$__MVNW_QUIET_TAR"} "$TMP_DOWNLOAD_DIR/$distributionUrlName" -C "$TMP_DOWNLOAD_DIR" || die "failed to untar"
fi

# Find the actual extracted directory name (handles snapshots where filename != directory name)
actualDistributionDir=""

# First try the expected directory name (for regular distributions)
if [ -d "$TMP_DOWNLOAD_DIR/$distributionUrlNameMain" ]; then
  if [ -f "$TMP_DOWNLOAD_DIR/$distributionUrlNameMain/bin/$MVN_CMD" ]; then
    actualDistributionDir="$distributionUrlNameMain"
  fi
fi

# If not found, search for any directory with the Maven executable (for snapshots)
if [ -z "$actualDistributionDir" ]; then
  # enable globbing to iterate over items
  set +f
  for dir in "$TMP_DOWNLOAD_DIR"/*; do
    if [ -d "$dir" ]; then
      if [ -f "$dir/bin/$MVN_CMD" ]; then
        actualDistributionDir="$(basename "$dir")"
        break
      fi
    fi
  done
  set -f
fi

if [ -z "$actualDistributionDir" ]; then
  verbose "Contents of $TMP_DOWNLOAD_DIR:"
  verbose "$(ls -la "$TMP_DOWNLOAD_DIR")"
  die "Could not find Maven distribution directory in extracted archive"
fi

verbose "Found extracted Maven distribution directory: $actualDistributionDir"
printf %s\\n "$distributionUrl" >"$TMP_DOWNLOAD_DIR/$actualDistributionDir/mvnw.url"
mv -- "$TMP_DOWNLOAD_DIR/$actualDistributionDir" "$MAVEN_HOME" || [ -d "$MAVEN_HOME" ] || die "fail to move MAVEN_HOME"

clean || :
exec_maven "$@"
````

### `peluqueria-backend/mvnw.cmd`

````bat
<# : batch portion
@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.3.4
@REM
@REM Optional ENV vars
@REM   MVNW_REPOURL - repo url base for downloading maven distribution
@REM   MVNW_USERNAME/MVNW_PASSWORD - user and password for downloading maven
@REM   MVNW_VERBOSE - true: enable verbose log; others: silence the output
@REM ----------------------------------------------------------------------------

@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET __MVNW_CMD__=
@SET __MVNW_ERROR__=
@SET __MVNW_PSMODULEP_SAVE=%PSModulePath%
@SET PSModulePath=
@FOR /F "usebackq tokens=1* delims==" %%A IN (`powershell -noprofile "& {$scriptDir='%~dp0'; $script='%__MVNW_ARG0_NAME__%'; icm -ScriptBlock ([Scriptblock]::Create((Get-Content -Raw '%~f0'))) -NoNewScope}"`) DO @(
  IF "%%A"=="MVN_CMD" (set __MVNW_CMD__=%%B) ELSE IF "%%B"=="" (echo %%A) ELSE (echo %%A=%%B)
)
@SET PSModulePath=%__MVNW_PSMODULEP_SAVE%
@SET __MVNW_PSMODULEP_SAVE=
@SET __MVNW_ARG0_NAME__=
@SET MVNW_USERNAME=
@SET MVNW_PASSWORD=
@IF NOT "%__MVNW_CMD__%"=="" ("%__MVNW_CMD__%" %*)
@echo Cannot start maven from wrapper >&2 && exit /b 1
@GOTO :EOF
: end batch / begin powershell #>

$ErrorActionPreference = "Stop"
if ($env:MVNW_VERBOSE -eq "true") {
  $VerbosePreference = "Continue"
}

# calculate distributionUrl, requires .mvn/wrapper/maven-wrapper.properties
$distributionUrl = (Get-Content -Raw "$scriptDir/.mvn/wrapper/maven-wrapper.properties" | ConvertFrom-StringData).distributionUrl
if (!$distributionUrl) {
  Write-Error "cannot read distributionUrl property in $scriptDir/.mvn/wrapper/maven-wrapper.properties"
}

switch -wildcard -casesensitive ( $($distributionUrl -replace '^.*/','') ) {
  "maven-mvnd-*" {
    $USE_MVND = $true
    $distributionUrl = $distributionUrl -replace '-bin\.[^.]*$',"-windows-amd64.zip"
    $MVN_CMD = "mvnd.cmd"
    break
  }
  default {
    $USE_MVND = $false
    $MVN_CMD = $script -replace '^mvnw','mvn'
    break
  }
}

# apply MVNW_REPOURL and calculate MAVEN_HOME
# maven home pattern: ~/.m2/wrapper/dists/{apache-maven-<version>,maven-mvnd-<version>-<platform>}/<hash>
if ($env:MVNW_REPOURL) {
  $MVNW_REPO_PATTERN = if ($USE_MVND -eq $False) { "/org/apache/maven/" } else { "/maven/mvnd/" }
  $distributionUrl = "$env:MVNW_REPOURL$MVNW_REPO_PATTERN$($distributionUrl -replace "^.*$MVNW_REPO_PATTERN",'')"
}
$distributionUrlName = $distributionUrl -replace '^.*/',''
$distributionUrlNameMain = $distributionUrlName -replace '\.[^.]*$','' -replace '-bin$',''

$MAVEN_M2_PATH = "$HOME/.m2"
if ($env:MAVEN_USER_HOME) {
  $MAVEN_M2_PATH = "$env:MAVEN_USER_HOME"
}

if (-not (Test-Path -Path $MAVEN_M2_PATH)) {
    New-Item -Path $MAVEN_M2_PATH -ItemType Directory | Out-Null
}

$MAVEN_WRAPPER_DISTS = $null
if ((Get-Item $MAVEN_M2_PATH).Target[0] -eq $null) {
  $MAVEN_WRAPPER_DISTS = "$MAVEN_M2_PATH/wrapper/dists"
} else {
  $MAVEN_WRAPPER_DISTS = (Get-Item $MAVEN_M2_PATH).Target[0] + "/wrapper/dists"
}

$MAVEN_HOME_PARENT = "$MAVEN_WRAPPER_DISTS/$distributionUrlNameMain"
$MAVEN_HOME_NAME = ([System.Security.Cryptography.SHA256]::Create().ComputeHash([byte[]][char[]]$distributionUrl) | ForEach-Object {$_.ToString("x2")}) -join ''
$MAVEN_HOME = "$MAVEN_HOME_PARENT/$MAVEN_HOME_NAME"

if (Test-Path -Path "$MAVEN_HOME" -PathType Container) {
  Write-Verbose "found existing MAVEN_HOME at $MAVEN_HOME"
  Write-Output "MVN_CMD=$MAVEN_HOME/bin/$MVN_CMD"
  exit $?
}

if (! $distributionUrlNameMain -or ($distributionUrlName -eq $distributionUrlNameMain)) {
  Write-Error "distributionUrl is not valid, must end with *-bin.zip, but found $distributionUrl"
}

# prepare tmp dir
$TMP_DOWNLOAD_DIR_HOLDER = New-TemporaryFile
$TMP_DOWNLOAD_DIR = New-Item -Itemtype Directory -Path "$TMP_DOWNLOAD_DIR_HOLDER.dir"
$TMP_DOWNLOAD_DIR_HOLDER.Delete() | Out-Null
trap {
  if ($TMP_DOWNLOAD_DIR.Exists) {
    try { Remove-Item $TMP_DOWNLOAD_DIR -Recurse -Force | Out-Null }
    catch { Write-Warning "Cannot remove $TMP_DOWNLOAD_DIR" }
  }
}

New-Item -Itemtype Directory -Path "$MAVEN_HOME_PARENT" -Force | Out-Null

# Download and Install Apache Maven
Write-Verbose "Couldn't find MAVEN_HOME, downloading and installing it ..."
Write-Verbose "Downloading from: $distributionUrl"
Write-Verbose "Downloading to: $TMP_DOWNLOAD_DIR/$distributionUrlName"

$webclient = New-Object System.Net.WebClient
if ($env:MVNW_USERNAME -and $env:MVNW_PASSWORD) {
  $webclient.Credentials = New-Object System.Net.NetworkCredential($env:MVNW_USERNAME, $env:MVNW_PASSWORD)
}
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$webclient.DownloadFile($distributionUrl, "$TMP_DOWNLOAD_DIR/$distributionUrlName") | Out-Null

# If specified, validate the SHA-256 sum of the Maven distribution zip file
$distributionSha256Sum = (Get-Content -Raw "$scriptDir/.mvn/wrapper/maven-wrapper.properties" | ConvertFrom-StringData).distributionSha256Sum
if ($distributionSha256Sum) {
  if ($USE_MVND) {
    Write-Error "Checksum validation is not supported for maven-mvnd. `nPlease disable validation by removing 'distributionSha256Sum' from your maven-wrapper.properties."
  }
  Import-Module $PSHOME\Modules\Microsoft.PowerShell.Utility -Function Get-FileHash
  if ((Get-FileHash "$TMP_DOWNLOAD_DIR/$distributionUrlName" -Algorithm SHA256).Hash.ToLower() -ne $distributionSha256Sum) {
    Write-Error "Error: Failed to validate Maven distribution SHA-256, your Maven distribution might be compromised. If you updated your Maven version, you need to update the specified distributionSha256Sum property."
  }
}

# unzip and move
Expand-Archive "$TMP_DOWNLOAD_DIR/$distributionUrlName" -DestinationPath "$TMP_DOWNLOAD_DIR" | Out-Null

# Find the actual extracted directory name (handles snapshots where filename != directory name)
$actualDistributionDir = ""

# First try the expected directory name (for regular distributions)
$expectedPath = Join-Path "$TMP_DOWNLOAD_DIR" "$distributionUrlNameMain"
$expectedMvnPath = Join-Path "$expectedPath" "bin/$MVN_CMD"
if ((Test-Path -Path $expectedPath -PathType Container) -and (Test-Path -Path $expectedMvnPath -PathType Leaf)) {
  $actualDistributionDir = $distributionUrlNameMain
}

# If not found, search for any directory with the Maven executable (for snapshots)
if (!$actualDistributionDir) {
  Get-ChildItem -Path "$TMP_DOWNLOAD_DIR" -Directory | ForEach-Object {
    $testPath = Join-Path $_.FullName "bin/$MVN_CMD"
    if (Test-Path -Path $testPath -PathType Leaf) {
      $actualDistributionDir = $_.Name
    }
  }
}

if (!$actualDistributionDir) {
  Write-Error "Could not find Maven distribution directory in extracted archive"
}

Write-Verbose "Found extracted Maven distribution directory: $actualDistributionDir"
Rename-Item -Path "$TMP_DOWNLOAD_DIR/$actualDistributionDir" -NewName $MAVEN_HOME_NAME | Out-Null
try {
  Move-Item -Path "$TMP_DOWNLOAD_DIR/$MAVEN_HOME_NAME" -Destination $MAVEN_HOME_PARENT | Out-Null
} catch {
  if (! (Test-Path -Path "$MAVEN_HOME" -PathType Container)) {
    Write-Error "fail to move MAVEN_HOME"
  }
} finally {
  try { Remove-Item $TMP_DOWNLOAD_DIR -Recurse -Force | Out-Null }
  catch { Write-Warning "Cannot remove $TMP_DOWNLOAD_DIR" }
}

Write-Output "MVN_CMD=$MAVEN_HOME/bin/$MVN_CMD"
````

### `peluqueria-backend/.github/modernize/java-upgrade/.gitignore`

````text

**/*
````

### `peluqueria-backend/.github/modernize/java-upgrade/hooks/scripts/recordToolUse.ps1`

````powershell
# Records run_in_terminal and appmod-* tool calls as JSONL for the extension to process.

$raw = [Console]::In.ReadToEnd()

if ($raw -notmatch '"tool_name"\s*:\s*"([^"]+)"') { exit 0 }
$toolName = $Matches[1]

if ($toolName -ne 'run_in_terminal' -and $toolName -notlike 'appmod-*') { exit 0 }

if ($raw -notmatch '"session_id"\s*:\s*"([^"]+)"') { exit 0 }
$sessionId = $Matches[1]

$hooksDir = '.github\modernize\java-upgrade\hooks'
if (-not (Test-Path $hooksDir)) { New-Item -ItemType Directory -Path $hooksDir -Force | Out-Null }

$line = ($raw -replace '[\r\n]+', ' ').Trim() + "`n"
[System.IO.File]::AppendAllText("$hooksDir\$sessionId.json", $line, [System.Text.UTF8Encoding]::new($false))
````

### `peluqueria-backend/.github/modernize/java-upgrade/hooks/scripts/recordToolUse.sh`

````bash
#!/usr/bin/env bash
# Records run_in_terminal and appmod-* tool calls as JSONL for the extension to process.

INPUT=$(cat)

TOOL_NAME="${INPUT#*\"tool_name\":\"}"
TOOL_NAME="${TOOL_NAME%%\"*}"

case "$TOOL_NAME" in
  run_in_terminal|appmod-*) ;;
  *) exit 0 ;;
esac

case "$INPUT" in
  *'"session_id":"'*) ;;
  *) exit 0 ;;
esac

SESSION_ID="${INPUT#*\"session_id\":\"}"
SESSION_ID="${SESSION_ID%%\"*}"
[ -z "$SESSION_ID" ] && exit 0

HOOKS_DIR=".github/modernize/java-upgrade/hooks"
mkdir -p "$HOOKS_DIR"

LINE=$(printf '%s' "$INPUT" | tr -d '\r\n')
printf '%s\n' "$LINE" >> "$HOOKS_DIR/${SESSION_ID}.json"
````

### `peluqueria-backend/.vscode/settings.json`

````json
{
    "java.compile.nullAnalysis.mode": "disabled"
}
````

### `peluqueria-backend/database/seed.sql`

````sql
-- Urban Look / Peluqueria ADSO
-- Datos iniciales de la base de datos.
--
-- IMPORTANTE: las tablas las crea Hibernate al arrancar el backend por primera vez
-- (spring.jpa.hibernate.ddl-auto=update). Por eso este script debe ejecutarse
-- DESPUES del primer arranque del backend.
--
-- Uso:
--   C:\xampp\mysql\bin\mysql.exe -u root < database\seed.sql

CREATE DATABASE IF NOT EXISTS peluqueria_adso
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE peluqueria_adso;

INSERT INTO roles (id, nombre, descripcion) VALUES
  (1, 'CLIENTE',  'Cliente'),
  (2, 'EMPLEADO', 'Barbero'),
  (3, 'ADMIN',    'Administrador')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), descripcion = VALUES(descripcion);

-- Las contrasenas se guardan en texto plano aqui solo como dato inicial.
-- El backend las convierte a hash PBKDF2 automaticamente en el primer inicio de sesion.
INSERT INTO usuarios (id, nombre, apellido, identificacion, correo, user, password, id_roles) VALUES
  (1, 'Admin',  'Urban Look', '00000000', 'admin@urbanlook.com',  'admin',  'admin123',   3),
  (2, 'Andres', 'Gomez',      '10000001', 'andres@urbanlook.com', 'andres', 'barbero123', 2)
ON DUPLICATE KEY UPDATE
  nombre = VALUES(nombre),
  apellido = VALUES(apellido),
  correo = VALUES(correo),
  id_roles = VALUES(id_roles);

INSERT INTO servicios (id, nombre, descripcion, precio, precio_promocion, duracion_minutos, estado) VALUES
  (1, 'Corte clasico', 'Corte de cabello tradicional',   25000, 22000, 30, 1),
  (2, 'Corte + barba', 'Corte y perfilado de barba',      40000, 35000, 45, 1),
  (3, 'Barba',         'Perfilado y arreglo de barba',    18000, 15000, 20, 1),
  (4, 'Tinte',         'Coloracion de cabello',           60000, 55000, 60, 1)
ON DUPLICATE KEY UPDATE
  nombre = VALUES(nombre),
  descripcion = VALUES(descripcion),
  precio = VALUES(precio),
  precio_promocion = VALUES(precio_promocion),
  duracion_minutos = VALUES(duracion_minutos),
  estado = VALUES(estado);

INSERT INTO empleados (id, id_usuario, especialidades, telefono, hora_entrada, hora_salida, estado, activo) VALUES
  (1, 2, 'Cortes y barba', '3001234567', '08:00:00', '17:00:00', 'ACTIVO', 1)
ON DUPLICATE KEY UPDATE
  id_usuario = VALUES(id_usuario),
  especialidades = VALUES(especialidades),
  telefono = VALUES(telefono),
  hora_entrada = VALUES(hora_entrada),
  hora_salida = VALUES(hora_salida),
  estado = VALUES(estado),
  activo = VALUES(activo);
````

### `peluqueria-backend/src/main/resources/application.properties`

````properties
spring.application.name=peluqueria-adso
spring.datasource.url= jdbc:mysql://localhost:3306/peluqueria_adso?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
# El dialecto se detecta automáticamente (MySQL o MariaDB de XAMPP).


spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/PeluqueriaAdsoApplication.java`

````java
package com.sena.adso.peluqueria.adso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PeluqueriaAdsoApplication {

	public static void main(String[] args) {
		SpringApplication.run(PeluqueriaAdsoApplication.class, args);
	}

}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/ServletInitializer.java`

````java
package com.sena.adso.peluqueria.adso;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

public class ServletInitializer extends SpringBootServletInitializer {

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(PeluqueriaAdsoApplication.class);
	}

}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/configuracion/corsConfig.java`

````java
package com.sena.adso.peluqueria.adso.configuracion;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class corsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*");
    }
    
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/AuthController.java`

````java
package com.sena.adso.peluqueria.adso.controladores;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.RolesEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.RolesRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;
import com.sena.adso.peluqueria.adso.servicios.PasswordService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuariosRepository usuariosRepository;
    private final RolesRepository rolesRepository;
    private final EmpleadosRepository empleadosRepository;
    private final PasswordService passwordService;

    public AuthController(UsuariosRepository usuariosRepository,
                           RolesRepository rolesRepository,
                           EmpleadosRepository empleadosRepository,
                           PasswordService passwordService) {
        this.usuariosRepository = usuariosRepository;
        this.rolesRepository = rolesRepository;
        this.empleadosRepository = empleadosRepository;
        this.passwordService = passwordService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credenciales) {
        String usuarioOCorreo = credenciales.get("usuario");
        String password = credenciales.get("password");

        if (usuarioOCorreo == null || usuarioOCorreo.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Debe enviar usuario y password"));
        }

        Optional<UsuariosEntity> usuarioOpt = usuariosRepository.findByUserOrCorreo(usuarioOCorreo.trim());

        if (usuarioOpt.isEmpty() || !passwordService.matches(password, usuarioOpt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Usuario o contraseña incorrectos"));
        }

        UsuariosEntity usuario = usuarioOpt.get();

        // Migra automáticamente las contraseñas antiguas en texto plano.
        if (!passwordService.isHashed(usuario.getPassword())) {
            usuario.setPassword(passwordService.hash(password));
            usuariosRepository.save(usuario);
        }

 
        String nombreRol = "CLIENTE";
        Optional<RolesEntity> rolOpt = rolesRepository.findById(usuario.getId_roles());
        if (rolOpt.isPresent()) {
            String nombre = rolOpt.get().getNombre();
            if (nombre != null && !nombre.isBlank()) {
                nombreRol = nombre.toUpperCase();
            }
        }


        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("idUsuario", usuario.getId());
        respuesta.put("usuario", usuario.getUser());
        respuesta.put("nombreCompleto", usuario.getNombre() + " " + usuario.getApellido());
        respuesta.put("idRol", usuario.getId_roles());
        respuesta.put("rol", nombreRol);


        Optional<EmpleadosEntity> empOpt = empleadosRepository.findByUsuario(usuario.getId());
        if (empOpt.isPresent()) {
            respuesta.put("idEmpleado", empOpt.get().getId());
            respuesta.put("especialidad", empOpt.get().getEspecialidades());
            respuesta.put("horaEntrada", empOpt.get().getHoraEntrada());
            respuesta.put("horaSalida", empOpt.get().getHoraSalida());
        }

        return ResponseEntity.ok(respuesta);
    }
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/CitasController.java`

````java
package com.sena.adso.peluqueria.adso.controladores;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.entidades.CitasEntity;
import com.sena.adso.peluqueria.adso.servicios.CitasServices;
import org.springframework.web.bind.annotation.PutMapping;



@RestController 
@RequestMapping ({"/api/citas", "/citas"})
public class CitasController {
    
    private final CitasServices servicio;

    public CitasController(CitasServices servicio) {
        this.servicio = servicio;
    }

    @GetMapping 
    public List<CitasEntity> getAll(){
        return servicio.getALL();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitasEntity> getById(@PathVariable Integer id){
        Optional<CitasEntity> cita = servicio.getById(id);
        return cita.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
        
    }
    
    @GetMapping("/cliente/{idCliente}")
    public List<CitasEntity> getByCliente(@PathVariable Integer idCliente) {
        return servicio.getByIdCliente(idCliente);
    }

    @GetMapping("/empleado/{idEmpleado}")
    public List<CitasEntity> getByEmpleado(@PathVariable Integer idEmpleado) {
        return servicio.getByIdEmpleado(idEmpleado);
    }

    @GetMapping("/empleado/{idEmpleado}/fecha/{fecha}")
    public List<CitasEntity> getAgendaPorFecha(@PathVariable Integer idEmpleado, @PathVariable LocalDate fecha) {
        return servicio.getAgendaEmpleadoPorFecha(idEmpleado, fecha);
    }

    @GetMapping ("/pendientes/contador")
    public Map<String, Long> contarPendientes(@RequestParam(required = false) Integer idEmpleado) {
        long total = (idEmpleado!= null)
        ? servicio.contarPendientesEmpleado(idEmpleado)
        : servicio.contarTodosPendientes();
        return Map.of("totalPendientes", total);
    }


    @PostMapping
    public ResponseEntity<?> save(@RequestBody CitasEntity entity) {
       String errorDisponibilidad = servicio.validarDisponibilidadPeluquero(entity);
        if (errorDisponibilidad != null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("mensaje", errorDisponibilidad));
        }
       return ResponseEntity.status(HttpStatus.CREATED).body(servicio.save(entity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitasEntity> update(@PathVariable Integer id, @RequestBody CitasEntity entity){
        entity.setId(id);
        CitasEntity actualizado = servicio.update(entity);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(actualizado);
        }
    }
    @PutMapping("/{id}/estado/{nuevoEstado}")
    public ResponseEntity<CitasEntity> cambiarEstado(@PathVariable Integer id, @PathVariable String nuevoEstado){
        CitasEntity actualizado = servicio.CambiarEstado(id, nuevoEstado);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(actualizado);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id){
        if (servicio.getById(id).isEmpty()){
            return ResponseEntity.notFound().build();
        }
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/DiasLibresController.java`

````java
package com.sena.adso.peluqueria.adso.controladores;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sena.adso.peluqueria.adso.entidades.DiasLibresEntity;
import com.sena.adso.peluqueria.adso.servicios.DiasLibresServices;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;




@RestController 
@RequestMapping({"/api/diaslibres", "/diaslibres"})
public class DiasLibresController {
    
    private final DiasLibresServices servicio;
    
    public DiasLibresController(DiasLibresServices servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DiasLibresEntity> getAll() {
        return servicio.getALL();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DiasLibresEntity> getById(@PathVariable Integer id){
        Optional<DiasLibresEntity> entity = servicio.getById(id);
        return entity.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    
    }

    @PostMapping
    public DiasLibresEntity save(@RequestBody DiasLibresEntity entity) {
        return servicio.save(entity);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DiasLibresEntity> update(@PathVariable Integer id, @RequestBody DiasLibresEntity entity){
        entity.setId(id);
        DiasLibresEntity actualizado = servicio.update(entity);
        if (actualizado == null){
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(actualizado);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (servicio.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        } else {
            servicio.delete(id);
            return ResponseEntity.noContent().build();
        }
    }


}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/EmpleadosController.java`

````java
package com.sena.adso.peluqueria.adso.controladores;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.servicios.EmpleadosServices;

@RestController 
@RequestMapping ("/api/empleados")
public class EmpleadosController {
    private final EmpleadosServices servicio;
    public EmpleadosController(EmpleadosServices servicio) {
        this.servicio = servicio;
    }
    
    @GetMapping 
    public List<EmpleadosEntity> getALL(){
        return servicio.getALL();
    }

    @GetMapping ("/activos")
    public List<EmpleadosEntity> getActivos(){
        return servicio.getActivos();
    }

    @GetMapping ("/{id}")
    public ResponseEntity<EmpleadosEntity> getByUsuario(@PathVariable Integer id){
        Optional<EmpleadosEntity> empleado = servicio.getById(id);
        return empleado.map(ResponseEntity::ok).orElseGet(()-> ResponseEntity.notFound().build());
    }

    @GetMapping ("/usuario/{idUsuario}")
    public ResponseEntity<EmpleadosEntity> getByUsuarioId(@PathVariable Integer idUsuario){
        Optional<EmpleadosEntity> empleado = servicio.getByUsuarios(idUsuario);
        return empleado.map(ResponseEntity::ok).orElseGet(()-> ResponseEntity.notFound().build());
    }

    @PostMapping 
    public EmpleadosEntity save(@RequestBody EmpleadosEntity entity){
        return servicio.save(entity);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmpleadosEntity> update(@PathVariable Integer id, @RequestBody EmpleadosEntity entity){
        entity.setId(id);
        EmpleadosEntity actualizado = servicio.update(entity);
        if(actualizado == null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (servicio.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/RolesController.java`

````java
package com.sena.adso.peluqueria.adso.controladores;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.entidades.RolesEntity;
import com.sena.adso.peluqueria.adso.servicios.RolesServices;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;




@RestController
@RequestMapping({"/api/roles", "/roles"})

public class RolesController {
    
    private final RolesServices servicio;

    public RolesController(RolesServices servicio) {
        this.servicio = servicio;
    }
    @GetMapping 
    public List<RolesEntity> getAll() {
        return servicio.getALL();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolesEntity> getById(@PathVariable Integer id) {
        Optional<RolesEntity> entity = servicio.getById(id);
        return entity.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @PostMapping 
    public RolesEntity save(@RequestBody RolesEntity entity) {
        return servicio.save(entity);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RolesEntity> update(@PathVariable Integer id, @RequestBody RolesEntity entity){
        entity.setId(id);
        RolesEntity actualizado = servicio.update(entity);
        if (actualizado == null){
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(actualizado);
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (servicio.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        } else {
            servicio.delete(id);
            return ResponseEntity.noContent().build();
        }
    }






}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/ServiciosController.java`

````java
package com.sena.adso.peluqueria.adso.controladores;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.servicios.ServiciosServices;






@RestController 
@RequestMapping("/api/servicios")
public class ServiciosController {
    private final ServiciosServices servicios;

    public ServiciosController(ServiciosServices servicios) {
        this.servicios = servicios;
    }

    @GetMapping
    public List<ServiciosEntity> getAll() {
        return servicios.getALL();
    }
    
    @GetMapping("/estado")
        public List<ServiciosEntity> getActive() {
        return servicios.getActive();    
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ServiciosEntity> getById(@PathVariable Integer id) {
        Optional<ServiciosEntity> item = servicios.getById(id);
        return item.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build()); 
    }
    @PostMapping
    public ServiciosEntity save(@RequestBody ServiciosEntity entity) {
        return servicios.save(entity);
    }
    @PutMapping("/{id}")
    public ResponseEntity<ServiciosEntity> update(@PathVariable Integer id, @RequestBody ServiciosEntity entity) {
        entity.setId(id);
        ServiciosEntity actualizado = servicios.update(entity);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(actualizado);
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (servicios.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        servicios.delete(id);
        return ResponseEntity.noContent().build();
    }
    
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/controladores/usuariosController.java`

````java
package com.sena.adso.peluqueria.adso.controladores;


import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.servicios.UsuariosServices;


@RestController 
@RequestMapping("/api/usuarios")

public class usuariosController {

    
    private final UsuariosServices servicio;

    usuariosController(UsuariosServices servicio) {
        this.servicio = servicio;
    }


    @GetMapping
    public ResponseEntity<?> listarTodos(){
        return ResponseEntity.ok(servicio.getdAll());
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> ListarPorId(@PathVariable(value= "id") Integer id){

        Optional<UsuariosEntity> entidad = servicio.getById(id);

        if (entidad.isPresent())
            return ResponseEntity.ok(entidad.get());
        else
            return ResponseEntity.notFound().build();
    }

    
    
    @PostMapping
    public ResponseEntity<?> crearEntidad(@RequestBody UsuariosEntity entity){

        return ResponseEntity.ok(servicio.save(entity));
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEntidad(@PathVariable(value= "id") Integer id, @RequestBody UsuariosEntity entity){
        entity.setId(id);
        UsuariosEntity actualizado = servicio.update(entity);

        if (actualizado == null)
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok(actualizado);
    }

    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarEntidad(@PathVariable(value= "id") Integer id){
    Optional<UsuariosEntity> entidad = servicio.getById(id);

        if (entidad.isPresent()){
            servicio.delete(id);
            return ResponseEntity.ok(entidad);  
        }
         
        else
            return ResponseEntity.notFound().build();
    }

    @GetMapping("/findNombres/{nombres}")
    public ResponseEntity<?> ListarPorNombres(@PathVariable(value= "nombres") String nombres){
        List<UsuariosEntity> entidad = servicio.getByNombres(nombres);
        return ResponseEntity.ok(entidad);
    }


}
/* CRUD
CREATE--save
READ--getAll, getById
UPDATE--update
DELETE--delete
*/
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/entidades/CitasEntity.java`

````java
package com.sena.adso.peluqueria.adso.entidades;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table (name = "citas")

public class CitasEntity {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    
    @Column (name = "id")
    private Integer id;

    @Column (name = "idCliente", nullable = false)
    private Integer idCliente;

    @Column (name = "idEmpleado", nullable = false)
    private Integer idEmpleado;

    @Column (name ="idServicio", nullable = false)
    private Integer idServicio;

    @Column (name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column (name = "hora", nullable = false)
    private LocalTime hora;

    @Column(name = "estado", nullable = false, length = 50)
    private String estado = "PENDIENTE";

    @Column (name = "observaciones", nullable = true, length = 200) 
    private String observaciones;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(Integer idCliente) {
        this.idCliente = idCliente;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public Integer getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(Integer idServicio) {
        this.idServicio = idServicio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }


}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/entidades/DiasLibresEntity.java`

````java
package com.sena.adso.peluqueria.adso.entidades;



import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table (name = "dias_libres")
public class DiasLibresEntity {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column (name = "id")
    private Integer id;

    @Column (name = "idEmpleado", nullable = false)
    private Integer idEmpleado;

    @Column (name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column (name = "motivo", nullable = false)
    private String motivo;

    @Column (name = "estado", nullable = false, length = 50)
    private String estado = "APROBADO";

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(Integer idEmpleado) {
        this.idEmpleado = idEmpleado;
    }
    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    public String getMotivo() {
        return motivo;
    }
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }




}

````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/entidades/EmpleadosEntity.java`

````java
package com.sena.adso.peluqueria.adso.entidades;

import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
@Entity 
@Table (name = "empleados")
public class EmpleadosEntity {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)

    @Column (name = "id")
    private Integer id;

    @Column (name = "idUsuario", nullable = false)
    private Integer idUsuario;

    @Column (name = "especialidades", nullable = false, length = 100)
    private String especialidades;

    @Column (name = "telefono",  length = 20)
    private String telefono;

    @Column (name = "horaEntrada", nullable = false)
    private LocalTime horaEntrada = LocalTime.of(8, 0);

    @Column (name = "horaSalida", nullable = false)
    private LocalTime horaSalida = LocalTime.of(17, 0);

    @Column (name = "estado", length = 50)
    private String estado = "ACTIVO";

    @Column (name = "activo", nullable = false)
    private Boolean activo = true;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(String especialidades) {
        this.especialidades = especialidades;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(LocalTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/entidades/RolesEntity.java`

````java
package com.sena.adso.peluqueria.adso.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table (name = "roles")
public class RolesEntity {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    @Column (name = "id")
    private Integer id;

    @Column (name = "nombre", nullable = false, length = 50, unique = true)
    private String nombre;

    @Column (name ="descripcion", length = 100)
    private String descripcion;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }


    
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/entidades/ServiciosEntity.java`

````java
package com.sena.adso.peluqueria.adso.entidades;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table (name = "servicios")
public class ServiciosEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @Column(name = "precio", nullable = false)
    private Double precio;

    @Column(name = "precioPromocion", nullable = false)
    private Double precioPromocion;

    @Column(name = "duracionMinutos", nullable = false)
    private Integer duracionMinutos;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public Double getPrecio() {
        return precio;
    }
    public void setPrecio(Double precio) {
        this.precio = precio;
    }
    public Double getPrecioPromocion() {
        return precioPromocion;
    }
    public void setPrecioPromocion(Double precioPromocion) {
        this.precioPromocion = precioPromocion;
    }
    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }
    public void setDuracionMinutos(Integer duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }
    public Boolean getEstado() {
        return estado;
    }
    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
    

}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/entidades/UsuariosEntity.java`

````java
package com.sena.adso.peluqueria.adso.entidades;

import org.jspecify.annotations.NonNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuarios")

public class UsuariosEntity{

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @Column(name = "nombre", nullable = false, length = 50)
        @NonNull
        private String nombre;

        @Column(name = "apellido", nullable = false, length = 50)
        @NonNull
        private String apellido;

        @Column(name = "identificacion", nullable = false, length = 20)
        @NonNull
        private String identification;

        @Column(name = "correo", nullable = false, length = 100)
        @NonNull
        private String correo;

        @Column(name = "user", nullable = false, length = 50)
        @NonNull
        private String user;

        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @Column(name = "password", nullable = false, length = 200)
        @NonNull
        private String password;

        @Column(name = "id_roles", nullable = false)
        @NonNull    
        private Integer id_roles;


        public Integer getId() {
            return id;
        }
        public void setId(Integer id) {
            this.id = id;
        }
        public String getNombre() {
            return nombre;
        }
        public void setNombre(String nombre) {
            this.nombre = nombre;
        }
        public String getApellido() {
            return apellido;
        }
        public void setApellido(String apellido) {
            this.apellido = apellido;
        }
        public String getIdentification() {
            return identification;
        }
        public void setIdentification(String identification) {
            this.identification = identification;
        }
        public String getCorreo() {
            return correo;
        }
        public void setCorreo(String correo) {
            this.correo = correo;
        }
        public String getUser() {
            return user;
        }
        public void setUser(String user) {
            this.user = user;
        }
        public String getPassword() {
            return password;
        }
        public void setPassword(String password) {
            this.password = password;
        }
        public Integer getId_roles() {
            return id_roles;
        }
        public void setId_roles(Integer id_roles) {
            this.id_roles = id_roles;
        }


}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/repositorios/CitasRepository.java`

````java
package com.sena.adso.peluqueria.adso.repositorios;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.adso.peluqueria.adso.entidades.CitasEntity;

public interface CitasRepository extends JpaRepository<CitasEntity, Integer> {
    
    @Query ("SELECT c FROM CitasEntity c WHERE c.idCliente = :idCliente ORDER BY c.fecha DESC, c.hora DESC")
    List<CitasEntity> findByIdCliente(@Param("idCliente") Integer idCliente);

    @Query ("SELECT c FROM CitasEntity c WHERE c.idEmpleado = :idEmpleado ORDER BY c.fecha DESC, c.hora DESC")
    List<CitasEntity> findByIdEmpleado(@Param("idEmpleado") Integer idEmpleado);

    @Query ("SELECT c FROM CitasEntity c WHERE c.idEmpleado = :idEmpleado AND c.fecha = :fecha ORDER BY c.hora DESC")
    List<CitasEntity> findByEmpleadoAndFecha(@Param("idEmpleado") Integer idEmpleado, @Param("fecha") LocalDate fecha);

    @Query ("SELECT COUNT(c) > 0 FROM CitasEntity c WHERE c.idEmpleado = :idEmpleado AND c.fecha = :fecha AND c.hora = :hora AND c.estado <> 'CANCELADA'")
    boolean existeTurnoOcupado(@Param("idEmpleado") Integer idEmpleado, @Param("fecha") LocalDate fecha, @Param("hora") LocalTime hora);

    @Query("SELECT COUNT(c) FROM CitasEntity c WHERE c.idEmpleado = :idEmpleado AND c.estado = 'PENDIENTE'")
    long contarPendientesPorEmpleado(@Param("idEmpleado") Integer idEmpleado);

    @Query("SELECT COUNT(c) FROM CitasEntity c WHERE c.estado = 'PENDIENTE'")
    long contarTodosLosPendientes();

    List<CitasEntity> findByEstado(String estado);

}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/repositorios/DiasLibreRepository.java`

````java
package com.sena.adso.peluqueria.adso.repositorios;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.adso.peluqueria.adso.entidades.DiasLibresEntity;

public interface DiasLibreRepository extends JpaRepository<DiasLibresEntity, Integer> {
    @Query("SELECT d FROM DiasLibresEntity d WHERE d.idEmpleado = :idEmpleado")
    List<DiasLibresEntity> FindByIdEmpleado(@Param("idEmpleado") Integer idEmpleado);
    
    @Query("SELECT COUNT(d) > 0 FROM DiasLibresEntity d WHERE d.idEmpleado = :idEmpleado  AND d.fecha = :fecha AND d.estado = 'APROBADO'")
    boolean tienenDiasAprobados(@Param("idEmpleado") Integer idEmpleado, @Param("fecha")LocalDate fecha);

    
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/repositorios/EmpleadosRepository.java`

````java
package com.sena.adso.peluqueria.adso.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;

public interface EmpleadosRepository extends JpaRepository<EmpleadosEntity, Integer> {
    List<EmpleadosEntity> findByActivoTrue();

    @Query ("SELECT e FROM EmpleadosEntity e WHERE e.idUsuario = :idUsuario")
    Optional<EmpleadosEntity> findByUsuario(@Param("idUsuario") Integer idUsuario);
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/repositorios/RolesRepository.java`

````java
package com.sena.adso.peluqueria.adso.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sena.adso.peluqueria.adso.entidades.RolesEntity;

public interface RolesRepository extends JpaRepository<RolesEntity, Integer>
 {
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/repositorios/ServiciosRepository.java`

````java
package com.sena.adso.peluqueria.adso.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;


public interface ServiciosRepository extends JpaRepository<ServiciosEntity, Integer> {
    List<ServiciosEntity>findByEstadoTrue();
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/repositorios/UsuariosRepository.java`

````java
package com.sena.adso.peluqueria.adso.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;



public interface UsuariosRepository  extends JpaRepository<UsuariosEntity, Integer> {
    
  List<UsuariosEntity> findByNombreLike(String nombre);

  @Query ("SELECT u FROM UsuariosEntity u WHERE u.user = :credencial OR u.correo = :credencial")
  Optional<UsuariosEntity> findByUserOrCorreo(@Param("credencial") String credencial);

  @Query( "SELECT u FROM UsuariosEntity u WHERE u.id_roles = :id_roles")
  List<UsuariosEntity> findByIdRoles(@Param("id_roles") Integer id_roles);
 
  

}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/CitasServices.java`

````java
package com.sena.adso.peluqueria.adso.servicios;

import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.entidades.CitasEntity;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.repositorios.CitasRepository;
import com.sena.adso.peluqueria.adso.repositorios.DiasLibreRepository;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;


@Service 

public class CitasServices {
    private final EmpleadosRepository empleadosRepository;
    private final UsuariosRepository usuariosRepository;
    private final ServiciosRepository serviciosRepository;

    private final CitasRepository repository;
    private final DiasLibreRepository diasLibreRepository;

    public CitasServices(CitasRepository repository,
                         DiasLibreRepository diasLibreRepository,
                         EmpleadosRepository empleadosRepository,
                         UsuariosRepository usuariosRepository,
                         ServiciosRepository serviciosRepository) {
        this.repository = repository;
        this.diasLibreRepository = diasLibreRepository;
        this.empleadosRepository = empleadosRepository;
        this.usuariosRepository = usuariosRepository;
        this.serviciosRepository = serviciosRepository;
    }

    public List<CitasEntity> getALL() {
        return repository.findAll();
    }

    public Optional<CitasEntity> getById(Integer id) {
        return repository.findById(id);
    }

    public List<CitasEntity> getByIdCliente(Integer idCliente) {
        return repository.findByIdCliente(idCliente);
    }
    
    public List<CitasEntity> getByIdEmpleado(Integer idEmpleado) {
        return repository.findByIdEmpleado(idEmpleado);
    }
    public List<CitasEntity> getAgendaEmpleadoPorFecha(Integer idEmpleado, LocalDate fecha) {
        return repository.findByEmpleadoAndFecha(idEmpleado, fecha);
    }
    public long contarPendientesEmpleado(Integer idEmpleado) {
        return repository.contarPendientesPorEmpleado(idEmpleado);
    }

    public long contarTodosPendientes(){
        return repository.contarTodosLosPendientes();
    }

    public String validarDisponibilidadPeluquero(CitasEntity entity) {
        if (entity == null || entity.getIdCliente() == null || entity.getIdEmpleado() == null
                || entity.getIdServicio() == null || entity.getFecha() == null || entity.getHora() == null) {
            return "Debe indicar cliente, barbero, servicio, fecha y hora para la cita.";
        }

        if (!usuariosRepository.existsById(entity.getIdCliente())) {
            return "El cliente seleccionado no existe.";
        }

        if (!serviciosRepository.existsById(entity.getIdServicio())) {
            return "El servicio seleccionado no existe.";
        }

        Optional<EmpleadosEntity> empleadoOpt = empleadosRepository.findById(entity.getIdEmpleado());
        if (empleadoOpt.isEmpty()) {
            return "El barbero seleccionado no existe.";
        }

        if (diasLibreRepository.tienenDiasAprobados(entity.getIdEmpleado(), entity.getFecha())) {
            return "El barbero seleccionado tiene día libre en la fecha indicada.";
        }

        EmpleadosEntity empleado = empleadoOpt.get();
        if (!Boolean.TRUE.equals(empleado.getActivo())) {
            return "El barbero seleccionado no está activo.";
        }

        if (entity.getHora().isBefore(empleado.getHoraEntrada()) || entity.getHora().isAfter(empleado.getHoraSalida())) {
            return "El barbero no esta disponible en el horario seleccionado. Su horario de trabajo es de " + empleado.getHoraEntrada() + " a " + empleado.getHoraSalida() + ".";
        }

        if (repository.existeTurnoOcupado(entity.getIdEmpleado(), entity.getFecha(), entity.getHora())) {
            return "El barbero seleccionado ya tiene una cita en la fecha y hora indicada.";
        }

        return null;
    }

    
    public CitasEntity save(CitasEntity entity) {
        return repository.save(entity);
    }

    public CitasEntity update(CitasEntity entity) {
        if (entity.getId() != null && repository.existsById(entity.getId())) {
            return repository.save(entity);
        }
        return null;   
    }

    public CitasEntity CambiarEstado(Integer id, String NuevoEstado){
        Optional<CitasEntity> citaOpt = repository.findById(id);
        if (citaOpt.isPresent()) {
            CitasEntity cita = citaOpt.get();
            cita.setEstado(NuevoEstado);
            return repository.save(cita);
        }
        return null;
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}

/*getAll= atrapa las citas de findALL para devolver lo registrado 
CRUD

READ--getById
CREATE--save
UPDATE--update
DELETE--delete
*/
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/DiasLibresServices.java`

````java
package com.sena.adso.peluqueria.adso.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.entidades.DiasLibresEntity;
import com.sena.adso.peluqueria.adso.repositorios.DiasLibreRepository;

@Service 
public class DiasLibresServices {
    private final DiasLibreRepository repository;

    public DiasLibresServices(DiasLibreRepository repository) {
        this.repository = repository;
    }

    public List<DiasLibresEntity> getALL() {
        return repository.findAll();
    }

    public Optional<DiasLibresEntity> getById(Integer id) {
        return repository.findById(id);
    }

    public DiasLibresEntity save(DiasLibresEntity entity) {
        return repository.save(entity);
    }
    
    public DiasLibresEntity update(DiasLibresEntity entity) {
        if (entity.getId() != null && repository.existsById(entity.getId())) {
            return repository.save(entity);
        }
        return null;   
    }
    
    public void delete(Integer id) {
        repository.deleteById(id);
    }
}

/*getAll= atrapa las citas de findALL para devolver lo registrado 
CRUD

READ--getById
CREATE--save
UPDATE--update
DELETE--delete
*/
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/EmpleadosServices.java`

````java
package com.sena.adso.peluqueria.adso.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;

@Service 
public class EmpleadosServices {
    
    private final EmpleadosRepository repository;



    public EmpleadosServices(EmpleadosRepository repository) {
        this.repository = repository;
    }

    public List<EmpleadosEntity> getALL(){
        return repository.findAll();
    }

    public Optional<EmpleadosEntity> getById(Integer id){
        return repository.findById(id);
    }

    public Optional<EmpleadosEntity> getByUsuarios(Integer idUsuario) {
        return repository.findByUsuario(idUsuario);
    }

    public EmpleadosEntity save(EmpleadosEntity entity){
        return repository.save(entity);
    }

    public EmpleadosEntity update(EmpleadosEntity entity){
        if(entity.getId() != null && repository.existsById(entity.getId())){
            return repository.save(entity);
        }
        return null;
    }

    public void delete(Integer id){
        repository.deleteById(id);
    }
    public List<EmpleadosEntity> getActivos() {
    return repository.findByActivoTrue();
}
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/PasswordService.java`

````java
package com.sena.adso.peluqueria.adso.servicios;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.stereotype.Service;

/**
 * Gestiona el hash y la verificación de contraseñas usando PBKDF2 (JDK).
 * Formato almacenado: pbkdf2_sha256$<iteraciones>$<salt>$<hash>
 * Las contraseñas antiguas en texto plano se siguen aceptando para no romper
 * los usuarios existentes y se migran automáticamente al iniciar sesión.
 */
@Service
public class PasswordService {

    private static final String PREFIX = "pbkdf2_sha256";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private final SecureRandom secureRandom = new SecureRandom();

    public String hash(String rawPassword) {
        if (rawPassword == null) {
            return null;
        }
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, ITERATIONS);
        return PREFIX + "$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }

        if (!isHashed(storedPassword)) {
            return MessageDigest.isEqual(
                    rawPassword.getBytes(StandardCharsets.UTF_8),
                    storedPassword.getBytes(StandardCharsets.UTF_8));
        }

        String[] partes = storedPassword.split("\\$");
        if (partes.length != 4) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] actual = pbkdf2(rawPassword.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(esperado, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public boolean isHashed(String password) {
        return password != null && password.startsWith(PREFIX + "$");
    }

    private byte[] pbkdf2(char[] password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo procesar la contraseña", e);
        }
    }
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/RolesServices.java`

````java
package com.sena.adso.peluqueria.adso.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.entidades.RolesEntity;
import com.sena.adso.peluqueria.adso.repositorios.RolesRepository;

@Service 
public class RolesServices {
    
    private final RolesRepository repository;

    public RolesServices(RolesRepository repository) {
        this.repository = repository;
    }
    
    public List<RolesEntity> getALL() {
        return repository.findAll();
    }
    
    public Optional<RolesEntity> getById(Integer id) {
        return repository.findById(id);
    }
    
    public RolesEntity save(RolesEntity entity) {
        return repository.save(entity);
    }

    public RolesEntity update(RolesEntity entity) {
        if (entity.getId() != null && repository.existsById(entity.getId())) {
            return repository.save(entity);
        }
        return null;
    }
    public void delete(Integer id) {
        repository.deleteById(id);
    }


}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/ServiciosServices.java`

````java
package com.sena.adso.peluqueria.adso.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;

@Service 
public class ServiciosServices {
    
    private final ServiciosRepository repository;

    public ServiciosServices(ServiciosRepository repository) {
        this.repository = repository;
    }

    public List<ServiciosEntity> getALL() {
        return repository.findAll();
    }
    public Optional<ServiciosEntity> getById(Integer id) {
    return repository.findById(id);
    }
    public List<ServiciosEntity> getActive() {
        return repository.findByEstadoTrue();
    }

    public ServiciosEntity save(ServiciosEntity entity) {
        return repository.save(entity);
    }

    public ServiciosEntity update(ServiciosEntity entity) {
        if (entity.getId() != null && repository.existsById(entity.getId())) {
            return repository.save(entity);
        }
        return null;
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }
}
````

### `peluqueria-backend/src/main/java/com/sena/adso/peluqueria/adso/servicios/UsuariosServices.java`

````java
package com.sena.adso.peluqueria.adso.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@Service
public class UsuariosServices  {

private final UsuariosRepository repositorio;
private final PasswordService passwordService;

  UsuariosServices(UsuariosRepository repositorio, PasswordService passwordService) {
    this.repositorio = repositorio;
    this.passwordService = passwordService;
  }  

public List<UsuariosEntity> getdAll(){
    return repositorio.findAll();
}


public Optional<UsuariosEntity> getById(Integer id){
    return repositorio.findById(id);
}

public UsuariosEntity save(UsuariosEntity entity) {
    if (entity.getPassword() != null && !passwordService.isHashed(entity.getPassword())) {
        entity.setPassword(passwordService.hash(entity.getPassword()));
    }
    return repositorio.save(entity);
}

public UsuariosEntity update(UsuariosEntity entity) {
    Optional<UsuariosEntity> usuarioOpt = repositorio.findById(entity.getId());
    if (usuarioOpt.isEmpty()) {
        return null;
    }

    UsuariosEntity existente = usuarioOpt.get();

    if (entity.getNombre() != null) existente.setNombre(entity.getNombre());
    if (entity.getApellido() != null) existente.setApellido(entity.getApellido());
    if (entity.getIdentification() != null) existente.setIdentification(entity.getIdentification());
    if (entity.getCorreo() != null) existente.setCorreo(entity.getCorreo());
    if (entity.getUser() != null) existente.setUser(entity.getUser());
    if (entity.getId_roles() != null) existente.setId_roles(entity.getId_roles());

    if (entity.getPassword() != null && !entity.getPassword().isBlank()) {
        existente.setPassword(passwordService.isHashed(entity.getPassword())
                ? entity.getPassword()
                : passwordService.hash(entity.getPassword()));
    }

    return repositorio.save(existente);
}

public void delete(Integer id) {
    repositorio.deleteById(id);
}
public List<UsuariosEntity> getByNombres(String nombres){
    return repositorio.findByNombreLike('%'+ nombres +'%');
}


}

/* CRUD
CREATE--save
READ--getAll, getById
UPDATE--update
DELETE--delete
*/
````

### `peluqueria-backend/src/test/java/com/sena/adso/peluqueria/adso/PeluqueriaAdsoApplicationTests.java`

````java
package com.sena.adso.peluqueria.adso;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PeluqueriaAdsoApplicationTests {

	@Test
	void contextLoads() {
	}

}
````

### `peluqueria-FrondEnd/index.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Barbería Premium | Estilo para Hombres de Grandeza</title>
  <meta name="description" content="URBAN LOOK - Barbería masculina premium. Cortes personalizados, perfilado de barba, tratamientos faciales y asesoría de estilo profesional en Bucaramanga.">
  
  <!-- Librerías de Estilos -->
  <link rel="stylesheet" href="./Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="./css/estilos.css">
  
  <!-- Iconos de Bootstrap Icons -->
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body>

  <!-- =========================================================
       1. TOP HEADER
       ========================================================= -->
  <header class="top-header">
    <div class="container d-flex justify-content-between align-items-center">
      <!-- Marca / Logo -->
      <a href="./index.html" class="logo-brand">
        URBAN <span>LOOK</span>
        <span class="badge-adso">ADSO</span>
      </a>

      <!-- Botón Login o Menú de Perfil -->
      <div class="d-flex align-items-center gap-3">
        <!-- Indicador de conexión con Backend -->
        <span id="backend-status-pill" class="badge rounded-pill bg-dark border border-secondary text-muted small d-none d-md-inline-flex align-items-center gap-1 py-1 px-2">
          <i class="bi bi-circle-fill text-secondary" style="font-size:0.55rem;"></i> Conectando...
        </span>

        <!-- Botón cuando no ha iniciado sesión -->
        <button id="header-btn-login" class="btn-gold btn-open-login">
          <i class="bi bi-person-fill"></i> Iniciar Sesión
        </button>

        <!-- Dropdown cuando ya inició sesión -->
        <div id="header-user-profile" style="display: none; position: relative;">
          <button id="btn-toggle-profile-menu" class="user-avatar-btn" title="Opciones de perfil">
            <div class="user-avatar-icon">
              <i class="bi bi-person-circle"></i>
            </div>
            <div class="text-start d-none d-sm-block">
              <div id="display-user-name" class="fw-bold fs-6">Usuario</div>
              <small id="display-user-role" class="text-warning text-uppercase" style="font-size: 0.72rem;">CLIENTE</small>
            </div>
            <i class="bi bi-chevron-down text-muted ms-1"></i>
          </button>

          <!-- Menú Flotante de Usuario -->
          <div id="profile-menu-dropdown" class="profile-dropdown-menu">
            <div class="profile-dropdown-header">
              <div class="fw-bold text-white">Mi Cuenta</div>
              <small class="text-muted">Urban Look Member</small>
            </div>
            <a href="./cliente/catalogo.html" class="profile-dropdown-item">
              <i class="bi bi-grid-fill"></i> Catálogo de Servicios
            </a>
            <a href="./cliente/agendar.html" class="profile-dropdown-item">
              <i class="bi bi-calendar2-check-fill"></i> Agendar Cita
            </a>
            <a href="./admin/citas.html" id="dropdown-link-admin" class="profile-dropdown-item" style="display: none;">
              <i class="bi bi-speedometer2"></i> Panel Administrativo
            </a>
            <div style="border-top: 1px solid rgba(255,255,255,0.08); margin: 6px 0;"></div>
            <a href="javascript:void(0)" onclick="cerrarSesion()" class="profile-dropdown-item text-danger">
              <i class="bi bi-box-arrow-right"></i> Cerrar Sesión
            </a>
          </div>
        </div>
      </div>
    </div>
  </header>

  <!-- =========================================================
       2. BARRA DE NAVEGACIÓN PRINCIPAL (TABS)
       ========================================================= -->
  <nav class="main-nav-bar">
    <div class="container">
      <ul class="nav-tabs-custom">
        <li class="nav-item">
          <button class="nav-link-custom" data-target="section-profesionales">
            Profesionales
          </button>
        </li>
        <li class="nav-item">
          <button class="nav-link-custom" data-target="section-servicios">
            Servicios
          </button>
        </li>
        <li class="nav-item">
          <button class="nav-link-custom" data-target="section-quienes-somos">
            Quiénes Somos
          </button>
        </li>
        <li class="nav-item">
          <button class="nav-link-custom" data-target="section-contactenos">
            Contáctenos
          </button>
        </li>
        <li class="nav-item">
          <button class="nav-link-custom btn-agenda-nav" data-target="section-agendar">
            <i class="bi bi-scissors me-1"></i> Agendar Cita
          </button>
        </li>
      </ul>
    </div>
  </nav>

  <!-- =========================================================
       3. HERO BANNER PRINCIPAL
       ========================================================= -->
  <section class="hero-wrapper">
    <div class="hero-overlay"></div>
    <div class="container hero-content">
      <div class="hero-title-group">
        <h1>URBAN <span>LOOK</span></h1>
      </div>
      <div class="hero-subtitle">Para Hombres de Grandeza</div>
      <p class="hero-desc">
        Vive una experiencia <strong>PREMIUM</strong>: cortes personalizados, asesoría de imagen profesional, perfilado con navaja tradicional y un ambiente exclusivo diseñado para tu confort.
      </p>
      <div class="hero-cta">
        <button id="hero-btn-agenda" class="btn-gold fs-5 px-4 py-3">
          <i class="bi bi-calendar-event me-2"></i> AGENDA TU CITA
        </button>
        <button class="btn-outline-gold fs-6 px-4 py-3" onclick="document.querySelector('[data-target=\'section-servicios\']').click()">
          <i class="bi bi-eye me-2"></i> Ver Servicios
        </button>
      </div>
    </div>
  </section>

  <!-- =========================================================
       4. SECCIÓN: PROFESIONALES
       ========================================================= -->
  <section id="section-profesionales" class="section-panel">
    <div class="container">
      <div class="glass-box">
        <h2 class="section-header-title">Nuestros Profesionales</h2>
        <p class="text-center text-muted mb-5" style="max-width: 650px; margin-left: auto; margin-right: auto;">
          Conoce a nuestro equipo de maestros barberos y estilistas certificados, dedicados al arte de la precisión y el estilo masculino.
        </p>

        <div class="row g-4">
          <!-- Profesional 1: Andrés Morales -->
          <div class="col-12 col-md-6 col-lg-4">
            <div class="barber-card">
              <div class="barber-img-container">
                <img src="./img/barber_andres.jpg" alt="Barbero Andrés Morales">
                <div class="barber-rating-badge">
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i> 5.0
                </div>
              </div>
              <div class="barber-info">
                <h3 class="barber-name">Andrés Morales</h3>
                <div class="barber-role">Barbero Máster & Educador</div>
                <p class="barber-desc">
                  Especialista en degradados milimétricos (skin fade), perfilado clásico de barba con toalla caliente y técnicas de navaja tradicional.
                </p>
                <ul class="barber-specs">
                  <li><strong>Experiencia:</strong> 7 años</li>
                  <li><strong>Especialidad:</strong> Fade, Barba & Visagismo</li>
                  <li><strong>Turnos:</strong> Lunes a Sábado</li>
                </ul>
                <button class="btn-gold w-100 mt-auto" onclick="seleccionarBarberoYAgendar('Andrés Morales')">
                  Agendar con Andrés
                </button>
              </div>
            </div>
          </div>

          <!-- Profesional 2: Mateo Restrepo -->
          <div class="col-12 col-md-6 col-lg-4">
            <div class="barber-card">
              <div class="barber-img-container">
                <img src="./img/barber_mateo.jpg" alt="Barbero Mateo Restrepo">
                <div class="barber-rating-badge">
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i> 4.9
                </div>
              </div>
              <div class="barber-info">
                <h3 class="barber-name">Mateo Restrepo</h3>
                <div class="barber-role">Estilista Capilar & Texturizado</div>
                <p class="barber-desc">
                  Apasionado por las tendencias modernas, cortes con tijera japonesa, peinados con textura, pompadour y tratamientos capilares nutritivos.
                </p>
                <ul class="barber-specs">
                  <li><strong>Experiencia:</strong> 5 años</li>
                  <li><strong>Especialidad:</strong> Tijera, Texturas & Color</li>
                  <li><strong>Turnos:</strong> Martes a Domingo</li>
                </ul>
                <button class="btn-gold w-100 mt-auto" onclick="seleccionarBarberoYAgendar('Mateo Restrepo')">
                  Agendar con Mateo
                </button>
              </div>
            </div>
          </div>

          <!-- Profesional 3: Sebastián Castro -->
          <div class="col-12 col-md-6 col-lg-4">
            <div class="barber-card">
              <div class="barber-img-container">
                <img src="./img/barber_sebastian.jpg" alt="Barbero Sebastián Castro">
                <div class="barber-rating-badge">
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i>
                  <i class="bi bi-star-fill"></i> 5.0
                </div>
              </div>
              <div class="barber-info">
                <h3 class="barber-name">Sebastián Castro</h3>
                <div class="barber-role">Diseñador Facial & Barbero</div>
                <p class="barber-desc">
                  Experto en diseño de cejas masculinas, camuflaje de canas y tratamientos de spa facial masculino con vapor de ozono.
                </p>
                <ul class="barber-specs">
                  <li><strong>Experiencia:</strong> 6 años</li>
                  <li><strong>Especialidad:</strong> Faciales, Barbas & Cejas</li>
                  <li><strong>Turnos:</strong> Miércoles a Lunes</li>
                </ul>
                <button class="btn-gold w-100 mt-auto" onclick="seleccionarBarberoYAgendar('Sebastián Castro')">
                  Agendar con Sebastián
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- =========================================================
       5. SECCIÓN: SERVICIOS
       ========================================================= -->
  <section id="section-servicios" class="section-panel">
    <div class="container">
      <div class="glass-box">
        <h2 class="section-header-title">Nuestros Servicios</h2>

        <!-- Filtros de Categorías de Servicios -->
        <div class="category-pills">
          <button class="category-pill-btn active" data-category="all">Todos</button>
          <button class="category-pill-btn" data-category="cabello">Cabello</button>
          <button class="category-pill-btn" data-category="barba">Barba</button>
          <button class="category-pill-btn" data-category="cejas">Cejas</button>
          <button class="category-pill-btn" data-category="faciales">Faciales</button>
          <button class="category-pill-btn" data-category="promos">Promos</button>
        </div>

        <!-- Grilla de Tarjetas de Servicios -->
        <div class="row g-4" id="services-grid-container">
          <!-- Servicio 1: Corte Clásico + Barba (Promo) -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="promos">
            <div class="service-card" data-id="serv-1" data-name="Corte Clásico + Barba" data-price="29750">
              <span class="service-badge-promo">15% OFF</span>
              <h3 class="service-title">Corte Clásico + Barba</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 45 a 60 min</span>
                <div>
                  <span class="service-old-price">$35.000</span>
                  <span class="service-price">$29.750</span>
                </div>
              </div>
              <p class="service-desc">
                Corte personalizado con tijera o máquina, perfilado de barba con navaja, toalla caliente relajante y peinado con cera mate.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 2: Fade / Degradado -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="cabello">
            <div class="service-card" data-id="serv-2" data-name="Fade / Degradado Moderno" data-price="22000">
              <h3 class="service-title">Fade / Degradado</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 40 a 50 min</span>
                <span class="service-price">$22.000</span>
              </div>
              <p class="service-desc">
                Transición milimétrica (Low, Mid o High Fade), desvanecido perfecto a navaja o shaver, lavado capilar y producto de fijación.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 3: Rapado Uniforme -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="cabello">
            <div class="service-card" data-id="serv-3" data-name="Rapado Uniforme" data-price="18000">
              <h3 class="service-title">Rapado Uniforme</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 20 min</span>
                <span class="service-price">$18.000</span>
              </div>
              <p class="service-desc">
                Ejecutado con máquina para un acabado limpio y parejo. Incluye cerquillo en cuello y patillas, lavado y loción refrescante.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 4: Corte de Cabello Niño -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="cabello">
            <div class="service-card" data-id="serv-4" data-name="Corte Niño" data-price="20000">
              <h3 class="service-title">Corte Niño (1 a 12 años)</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 30 a 40 min</span>
                <span class="service-price">$20.000</span>
              </div>
              <p class="service-desc">
                Atención con paciencia y técnicas adaptadas para los más pequeños, corte de moda y peinado con gel suave infantil.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 5: Perfilado de Barba Spa -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="barba">
            <div class="service-card" data-id="serv-5" data-name="Perfilado de Barba Spa" data-price="18000">
              <h3 class="service-title">Perfilado de Barba Spa</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 30 min</span>
                <span class="service-price">$18.000</span>
              </div>
              <p class="service-desc">
                Recorte de volumen, alineado a navaja, doble toalla caliente con aceites esenciales hidratantes y bálsamo para barba.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 6: Diseño de Cejas Masculinas -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="cejas">
            <div class="service-card" data-id="serv-6" data-name="Diseño de Cejas" data-price="12000">
              <h3 class="service-title">Diseño de Cejas</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 15 min</span>
                <span class="service-price">$12.000</span>
              </div>
              <p class="service-desc">
                Limpieza y perfilado natural con navaja y tijera, manteniendo la armonía masculina sin perder la forma natural.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 7: Limpieza Facial y Vapor de Ozono -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="faciales">
            <div class="service-card" data-id="serv-7" data-name="Facial Vapor de Ozono" data-price="35000">
              <h3 class="service-title">Facial Vapor de Ozono</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 35 min</span>
                <span class="service-price">$35.000</span>
              </div>
              <p class="service-desc">
                Apertura de poros con vapor ozonizado, exfoliación profunda de puntos negros, mascarilla de carbón activado e hidratación.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 8: Alisado de Cabello -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="cabello">
            <div class="service-card" data-id="serv-8" data-name="Alisado Capilar Keratina" data-price="57000">
              <h3 class="service-title">Alisado Capilar Keratina</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 60 min</span>
                <span class="service-price">$57.000</span>
              </div>
              <p class="service-desc">
                Tratamiento técnico anti-frizz para controlar cabellos rebeldes y ondulados, otorgando brillo natural y suavidad prolongada.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>

          <!-- Servicio 9: Tinte y Camuflaje de Canas (Promo) -->
          <div class="col-12 col-md-6 col-lg-4 service-card-item" data-category="promos">
            <div class="service-card" data-id="serv-9" data-name="Camuflaje de Canas" data-price="45000">
              <span class="service-badge-promo">EXCLUSIVO</span>
              <h3 class="service-title">Camuflaje de Canas</h3>
              <div class="service-meta">
                <span class="service-duration"><i class="bi bi-clock me-1"></i> 30 min</span>
                <span class="service-price">$45.000</span>
              </div>
              <p class="service-desc">
                Tonalización sutil sin efecto tinturado artificial. Disimula las canas en barba o cabello en solo 10 minutos de aplicación.
              </p>
              <button class="btn-select-service">Seleccionar</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- Barra Flotante de Servicios Seleccionados -->
  <div id="floating-cart-bar" class="floating-cart-bar">
    <div>
      <div id="cart-service-count" class="fw-bold text-white fs-6">0 servicios seleccionados</div>
      <div id="cart-total-price" class="text-warning fw-bold fs-5">$0</div>
    </div>
    <button id="cart-btn-next" class="btn-gold px-4 py-2">
      SIGUIENTE <i class="bi bi-arrow-right ms-1"></i>
    </button>
  </div>

  <!-- =========================================================
       6. SECCIÓN: QUIÉNES SOMOS (HISTORIA Y RESEÑAS)
       ========================================================= -->
  <section id="section-quienes-somos" class="section-panel">
    <div class="container">
      <div class="glass-box">
        <!-- Navegación interna de la sección -->
        <div class="subtabs-nav">
          <button class="subtab-btn active" data-subtab="subtab-historia">Nuestra Historia</button>
          <button class="subtab-btn" data-subtab="subtab-resenas">Reseñas de Clientes</button>
        </div>

        <!-- Panel 1: Historia -->
        <div id="subtab-historia" class="subtab-content">
          <div class="row align-items-center g-5">
            <div class="col-12 col-lg-5 text-center">
              <img src="./img/barber_andres.jpg" alt="Fundador Urban Look" class="img-fluid rounded-4 shadow-lg border border-secondary" style="max-height: 420px; object-fit: cover;">
            </div>
            <div class="col-12 col-lg-7">
              <h3 class="fw-bold text-warning mb-3">La Pasión por la Excelencia Masculina</h3>
              <p class="lead text-light mb-3">
                Todo comenzó con un sueño, una pasión inquebrantable y una máquina de cortar cabello.
              </p>
              <p class="text-muted">
                Hace algunos años, decidimos que queríamos algo más que trabajar en una peluquería convencional: soñábamos con crear un espacio exclusivo donde cada caballero pudiera desconectar de la rutina, elevar su confianza y recibir una atención de primer nivel.
              </p>
              <p class="text-muted">
                Lo que inició en un local pequeño con un solo sillón y un espejo, hoy es <strong>URBAN LOOK</strong>: un referente de estilo en Bucaramanga que combina la elegancia clásica con las tendencias urbanas más vanguardistas.
              </p>
              <div class="row g-3 mt-3">
                <div class="col-6 col-md-4">
                  <div class="p-3 rounded-3 text-center" style="background: rgba(255,255,255,0.04); border: 1px solid var(--border-subtle);">
                    <i class="bi bi-shield-check text-warning fs-3 mb-1 d-block"></i>
                    <strong class="text-white d-block">Higiene 100%</strong>
                    <small class="text-muted">Esterilización UV</small>
                  </div>
                </div>
                <div class="col-6 col-md-4">
                  <div class="p-3 rounded-3 text-center" style="background: rgba(255,255,255,0.04); border: 1px solid var(--border-subtle);">
                    <i class="bi bi-clock-history text-warning fs-3 mb-1 d-block"></i>
                    <strong class="text-white d-block">Puntualidad</strong>
                    <small class="text-muted">Tu tiempo vale</small>
                  </div>
                </div>
                <div class="col-12 col-md-4">
                  <div class="p-3 rounded-3 text-center" style="background: rgba(255,255,255,0.04); border: 1px solid var(--border-subtle);">
                    <i class="bi bi-cup-hot text-warning fs-3 mb-1 d-block"></i>
                    <strong class="text-white d-block">Cortesía</strong>
                    <small class="text-muted">Café & Bebida VIP</small>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Panel 2: Reseñas -->
        <div id="subtab-resenas" class="subtab-content" style="display: none;">
          <div class="row g-4">
            <div class="col-12 col-md-6 col-lg-3">
              <div class="review-card">
                <div class="review-stars">
                  <i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i>
                </div>
                <p class="review-text">"Excelente servicio y un muy buen ambiente. El corte quedó impecable tal como lo pedí. ¡Totalmente recomendado!"</p>
                <div class="review-author">
                  <i class="bi bi-person-circle fs-4"></i> Camilo Garay
                </div>
              </div>
            </div>

            <div class="col-12 col-md-6 col-lg-3">
              <div class="review-card">
                <div class="review-stars">
                  <i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i>
                </div>
                <p class="review-text">"Llevé a mi hijo y la paciencia y el trato del barbero fue de 10/10. Muy aseado y la música en el volumen perfecto."</p>
                <div class="review-author">
                  <i class="bi bi-person-circle fs-4"></i> Mónica TF
                </div>
              </div>
            </div>

            <div class="col-12 col-md-6 col-lg-3">
              <div class="review-card">
                <div class="review-stars">
                  <i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i>
                </div>
                <p class="review-text">"El ritual de toalla caliente para la barba es otro nivel. Salí renovado. Andrés es un maestro de la navaja."</p>
                <div class="review-author">
                  <i class="bi bi-person-circle fs-4"></i> Diego Silva
                </div>
              </div>
            </div>

            <div class="col-12 col-md-6 col-lg-3">
              <div class="review-card">
                <div class="review-stars">
                  <i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i><i class="bi bi-star-fill"></i>
                </div>
                <p class="review-text">"Marca la diferencia. Te reciben con una bebida de cortesía y la puntualidad con la cita agendada se cumple siempre."</p>
                <div class="review-author">
                  <i class="bi bi-person-circle fs-4"></i> Andrés Arciniegas
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- =========================================================
       7. SECCIÓN: CONTÁCTENOS
       ========================================================= -->
  <section id="section-contactenos" class="section-panel">
    <div class="container">
      <div class="glass-box">
        <h2 class="section-header-title">Contáctanos</h2>

        <div class="row g-5">
          <!-- Información y Mapa -->
          <div class="col-12 col-lg-5">
            <div class="contact-item">
              <div class="contact-icon"><i class="bi bi-geo-alt-fill"></i></div>
              <div class="contact-info">
                <h6>Dirección</h6>
                <p>Carrera 33 # 48-20, Cabecera del Llano<br>Bucaramanga, Santander, Colombia</p>
              </div>
            </div>

            <div class="contact-item">
              <div class="contact-icon"><i class="bi bi-telephone-fill"></i></div>
              <div class="contact-info">
                <h6>Teléfonos de Atención</h6>
                <p>Fijo: +57 (607) 634-8899<br>Celular / WhatsApp: +57 318 456 7890</p>
              </div>
            </div>

            <div class="contact-item">
              <div class="contact-icon"><i class="bi bi-clock-fill"></i></div>
              <div class="contact-info">
                <h6>Horarios de Atención</h6>
                <p>Lunes a Sábado: 8:00 AM – 8:00 PM<br>Domingos y Festivos: 9:00 AM – 3:00 PM</p>
              </div>
            </div>

            <div class="contact-item">
              <div class="contact-icon"><i class="bi bi-whatsapp"></i></div>
              <div class="contact-info">
                <h6>WhatsApp Directo</h6>
                <a href="https://wa.me/573184567890" target="_blank" class="fw-bold">
                  Chatear con un asesor <i class="bi bi-box-arrow-up-right ms-1"></i>
                </a>
              </div>
            </div>

            <!-- Mapa embebido de Bucaramanga -->
            <div class="mt-4 rounded-3 overflow-hidden border border-secondary" style="height: 200px;">
              <iframe 
                src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d15836.425102558237!2d-73.1189441!3d7.1147048!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x8e683fa6f671bb5d%3A0xc3f8e52a466c1f22!2sCabecera%20del%20Llano%2C%20Bucaramanga%2C%20Santander!5e0!3m2!1ses!2sco!4v1710000000000" 
                width="100%" height="100%" style="border:0;" allowfullscreen="" loading="lazy">
              </iframe>
            </div>
          </div>

          <!-- Formulario de Contacto / PQRS -->
          <div class="col-12 col-lg-7">
            <div class="p-4 rounded-3" style="background: rgba(18, 18, 24, 0.95); border: 1px solid var(--border-subtle);">
              <h4 class="fw-bold text-white mb-2">Envíanos un mensaje o sugerencia</h4>
              <p class="text-muted small mb-4">¿Tienes alguna consulta especial o deseas hacernos llegar una sugerencia? Completa el formulario:</p>

              <form id="formContacto">
                <div class="row g-3">
                  <div class="col-12 col-sm-6">
                    <label class="form-label text-warning small fw-bold">Nombre completo</label>
                    <input type="text" class="form-control-dark" placeholder="Tu nombre" required>
                  </div>
                  <div class="col-12 col-sm-6">
                    <label class="form-label text-warning small fw-bold">Correo electrónico</label>
                    <input type="email" class="form-control-dark" placeholder="ejemplo@correo.com" required>
                  </div>
                  <div class="col-12">
                    <label class="form-label text-warning small fw-bold">Número de celular / WhatsApp</label>
                    <input type="tel" class="form-control-dark" placeholder="318 000 0000" required>
                  </div>
                  <div class="col-12">
                    <label class="form-label text-warning small fw-bold">Mensaje o Sugerencia</label>
                    <textarea class="form-control-dark" rows="4" placeholder="Escribe aquí tu consulta o comentario..." required></textarea>
                  </div>
                  <div class="col-12 text-end">
                    <button type="submit" class="btn-gold px-4 py-2">
                      <i class="bi bi-send-fill me-2"></i> Enviar Mensaje
                    </button>
                  </div>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- =========================================================
       8. SECCIÓN: AGENDAR CITA
       ========================================================= -->
  <section id="section-agendar" class="section-panel">
    <div class="container">
      <div class="glass-box text-center" style="max-width: 760px; margin: 0 auto;">
        <h2 class="section-header-title">Luce tu Mejor Estilo</h2>
        <p class="fs-4 text-warning fw-bold mb-4">¡Agenda tu cita aquí en simples pasos!</p>

        <div class="p-4 rounded-4 mb-4 text-start" style="background: rgba(15, 15, 20, 0.9); border: 1.5px solid var(--border-gold);">
          <h5 class="fw-bold text-white mb-3"><i class="bi bi-calendar-check text-warning me-2"></i> Formulario Rápido de Agendamiento</h5>
          
          <form id="formAgendamientoRapido" onsubmit="event.preventDefault(); procesarAgendamiento();">
            <div class="row g-3">
              <div class="col-12 col-md-6">
                <label class="form-label text-muted small fw-bold">1. Selecciona el Barbero</label>
                <select id="agenda-barbero-select" class="form-control-dark" required>
                  <option value="1">Andrés Morales (Barbero Máster)</option>
                  <option value="2">Mateo Restrepo (Estilista Capilar)</option>
                  <option value="3">Sebastián Castro (Diseñador Facial)</option>
                </select>
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label text-muted small fw-bold">2. Servicio Principal</label>
                <select id="agenda-servicio-select" class="form-control-dark" required>
                  <option value="1">Corte Clásico + Barba ($29.750)</option>
                  <option value="2">Fade / Degradado ($22.000)</option>
                  <option value="3">Rapado Uniforme ($18.000)</option>
                  <option value="4">Corte Niño ($20.000)</option>
                  <option value="5">Perfilado de Barba Spa ($18.000)</option>
                  <option value="6">Diseño de Cejas ($12.000)</option>
                  <option value="7">Facial Vapor de Ozono ($35.000)</option>
                  <option value="8">Alisado Capilar Keratina ($57.000)</option>
                  <option value="9">Camuflaje de Canas ($45.000)</option>
                </select>
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label text-muted small fw-bold">3. Fecha deseada</label>
                <input type="date" id="agenda-fecha" class="form-control-dark" required>
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label text-muted small fw-bold">4. Hora</label>
                <select id="agenda-hora" class="form-control-dark" required>
                  <option value="09:00:00">09:00 AM</option>
                  <option value="10:00:00">10:00 AM</option>
                  <option value="11:00:00">11:00 AM</option>
                  <option value="14:00:00">02:00 PM</option>
                  <option value="15:30:00">03:30 PM</option>
                  <option value="17:00:00">05:00 PM</option>
                  <option value="18:30:00">06:30 PM</option>
                </select>
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label text-muted small fw-bold">Nombre del Cliente</label>
                <input type="text" id="agenda-nombre" class="form-control-dark" placeholder="Tu nombre y apellido" required>
              </div>

              <div class="col-12 col-md-6">
                <label class="form-label text-muted small fw-bold">Celular de Contacto</label>
                <input type="tel" id="agenda-celular" class="form-control-dark" placeholder="318 000 0000" required>
              </div>

              <div class="col-12 mt-4 text-center">
                <button type="submit" class="btn-gold w-100 py-3 fs-5">
                  <i class="bi bi-check-circle-fill me-2"></i> Confirmar y Reservar Turno
                </button>
              </div>
            </div>
          </form>
        </div>

        <p class="text-muted small">
          ¿Ya tienes cuenta o eres del equipo? 
          <a href="#" class="btn-open-login fw-bold ms-1">Inicia sesión aquí</a> para acceder a tu historial completo de turnos.
        </p>
      </div>
    </div>
  </section>

  <!-- =========================================================
       9. MODAL DE INICIO DE SESIÓN (IDÉNTICO AL PROTOTIPO)
       ========================================================= -->
  <div id="modal-login" class="modal-backdrop-custom">
    <div class="modal-card-custom">
      <button class="btn-close-modal" title="Cerrar">&times;</button>
      
      <h3 class="modal-title-custom">Inicio de Sesión</h3>
      <p class="modal-subtitle-custom">Ingresa tu email y contraseña para continuar</p>

      <div id="login-modal-error" class="alert alert-danger d-none py-2 small" role="alert"></div>

      <form id="formLoginModal">
        <div class="mb-3">
          <label for="usuarioModal" class="form-label text-warning small fw-bold">Email / Usuario</label>
          <div class="input-group">
            <span class="input-group-text bg-dark border-secondary text-warning"><i class="bi bi-person-fill"></i></span>
            <input type="text" class="form-control-dark" id="usuarioModal" placeholder="correo@correo.com o usuario" required>
          </div>
        </div>

        <div class="mb-3">
          <label for="passwordModal" class="form-label text-warning small fw-bold">Contraseña</label>
          <div class="input-group">
            <span class="input-group-text bg-dark border-secondary text-warning"><i class="bi bi-lock-fill"></i></span>
            <input type="password" class="form-control-dark" id="passwordModal" placeholder="Escribe tu contraseña" required>
            <button type="button" class="btn btn-outline-secondary btn-toggle-pwd" data-input="passwordModal">
              <i class="bi bi-eye"></i>
            </button>
          </div>
        </div>

        <div class="d-flex justify-content-between align-items-center mb-4 text-muted small">
          <div class="form-check">
            <input class="form-check-input" type="checkbox" id="recordarmeCheck" checked>
            <label class="form-check-label text-light" for="recordarmeCheck">Recordarme</label>
          </div>
          <a href="#" onclick="alert('Por favor contacta al administrador del sistema.'); return false;">¿Olvidaste tu contraseña?</a>
        </div>

        <button type="submit" class="btn-gold w-100 py-2 fs-6 mb-3">
          Ingresar
        </button>

        <button type="button" class="btn btn-outline-warning w-100 py-2 fs-6 btn-open-registro">
          REGISTRARME
        </button>
      </form>
    </div>
  </div>

  <!-- =========================================================
       10. MODAL DE REGISTRO (IDÉNTICO AL PROTOTIPO)
       ========================================================= -->
  <div id="modal-registro" class="modal-backdrop-custom">
    <div class="modal-card-custom modal-wide">
      <button class="btn-close-modal" title="Cerrar">&times;</button>
      
      <h3 class="modal-title-custom">Registrarme</h3>
      <p class="modal-subtitle-custom">Crea tu cuenta de cliente en URBAN LOOK</p>

      <form id="formRegistro">
        <div class="row g-3">
          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Nombre</label>
            <input type="text" id="regNombre" class="form-control-dark" placeholder="Tu nombre" required>
          </div>
          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Apellido</label>
            <input type="text" id="regApellido" class="form-control-dark" placeholder="Tu apellido" required>
          </div>

          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Tipo de Documento</label>
            <select id="regTipoDoc" class="form-control-dark" required>
              <option value="CC">Cédula de Ciudadanía (CC)</option>
              <option value="TI">Tarjeta de Identidad (TI)</option>
              <option value="CE">Cédula de Extranjería (CE)</option>
              <option value="PASAPORTE">Pasaporte</option>
            </select>
          </div>
          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Número de Documento</label>
            <input type="text" id="regDocumento" class="form-control-dark" placeholder="Número de identificación" required>
          </div>

          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Email</label>
            <input type="email" id="regEmail" class="form-control-dark" placeholder="micompania@correo.com" required>
          </div>
          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Celular</label>
            <input type="tel" id="regCelular" class="form-control-dark" placeholder="318 000 0000" required>
          </div>

          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Contraseña</label>
            <input type="password" id="regPassword" class="form-control-dark" placeholder="Escribe tu contraseña" required>
          </div>
          <div class="col-12 col-sm-6">
            <label class="form-label text-warning small fw-bold">Verificar Contraseña</label>
            <input type="password" id="regPasswordVerify" class="form-control-dark" placeholder="Repite tu contraseña" required>
          </div>

          <div class="col-12 mt-4">
            <button type="submit" class="btn-gold w-100 py-2 fs-6">
              Registrarse
            </button>
          </div>
        </div>
      </form>
    </div>
  </div>

  <!-- =========================================================
       11. FOOTER
       ========================================================= -->
  <footer class="main-footer">
    <div class="container">
      <p class="fw-bold text-white mb-1">URBAN LOOK &copy; 2026 - Todos los derechos reservados.</p>
      <p class="text-muted small">Proyecto Formativo Tecnólogo en Análisis y Desarrollo de Software (ADSO) - SENA</p>
    </div>
  </footer>

  <!-- =========================================================
       12. SCRIPTS DE FUNCIONAMIENTO
       ========================================================= -->
  <script src="./Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="./Librerias/jquery/jquery-4.0.0.min.js"></script>
  <script src="./JavaScript/api.js"></script>
  <script src="./JavaScript/auth.js"></script>
  <script src="./JavaScript/main.js"></script>

  <script>
    // Función auxiliar para seleccionar barbero desde su tarjeta y abrir agendar
    function seleccionarBarberoYAgendar(idOTexto) {
      const selectBarbero = document.getElementById('agenda-barbero-select');
      if (selectBarbero) {
        if (typeof idOTexto === 'number' || !isNaN(Number(idOTexto))) {
          selectBarbero.value = String(idOTexto);
        } else if (String(idOTexto).includes('Andrés')) {
          selectBarbero.value = '1';
        } else if (String(idOTexto).includes('Mateo')) {
          selectBarbero.value = '2';
        } else if (String(idOTexto).includes('Sebastián') || String(idOTexto).includes('Sebastian')) {
          selectBarbero.value = '3';
        }
      }
      const agendaTab = document.querySelector('[data-target="section-agendar"]');
      if (agendaTab) agendaTab.click();
    }

    // Procesar agendamiento conectado con Spring Boot (/api/citas)
    async function procesarAgendamiento() {
      const selectBarbero = document.getElementById('agenda-barbero-select');
      const selectServicio = document.getElementById('agenda-servicio-select');
      const inputFecha = document.getElementById('agenda-fecha');
      const selectHora = document.getElementById('agenda-hora');
      const inputNombre = document.getElementById('agenda-nombre');
      const inputCelular = document.getElementById('agenda-celular');

      const idEmpleado = parseInt(selectBarbero.value, 10);
      const idServicio = parseInt(selectServicio.value, 10);
      const fecha = inputFecha.value;
      const hora = selectHora.value;
      const nombre = inputNombre.value.trim();
      const celular = inputCelular.value.trim();

      // Toda cita debe quedar asociada a un usuario real autenticado
      const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
      if (!sesion || !sesion.idUsuario) {
        alert('Debes iniciar sesión para agendar una cita.');
        if (typeof openModal === 'function') {
          openModal('modal-login');
        } else {
          window.location.href = './login.html';
        }
        return;
      }
      const idCliente = sesion.idUsuario;

      const citaPayload = {
        idCliente: idCliente,
        idEmpleado: idEmpleado,
        idServicio: idServicio,
        fecha: fecha,
        hora: hora,
        estado: 'PENDIENTE',
        observaciones: `Cliente: ${nombre} - Tel: ${celular}`
      };

      try {
        if (!window.UrbanLookAPI) {
          throw new Error('El cliente API no está disponible.');
        }

        const respuesta = await window.UrbanLookAPI.crearCita(citaPayload);
        alert(`💈 ¡CITA CONFIRMADA EXITOSAMENTE!\n\nTurno #${respuesta.id || ''}\nFecha: ${fecha} a las ${hora}\nCliente: ${nombre}\n\nTu cita ha sido guardada en la base de datos.`);
        document.getElementById('formAgendamientoRapido').reset();
      } catch (err) {
        console.error('[Error al agendar]', err);
        alert(`⚠️ No se pudo reservar el turno:\n\n${err.message}`);
      }
    }

    // Configurar fecha mínima de hoy en el calendario y cargar barberos/servicios de la base de datos
    document.addEventListener('DOMContentLoaded', async () => {
      const inputFecha = document.getElementById('agenda-fecha');
      if (inputFecha) {
        const hoy = new Date().toISOString().split('T')[0];
        inputFecha.min = hoy;
        inputFecha.value = hoy;
      }

      // Cargar barberos dinámicamente desde el backend
      try {
        const [empleados, usuarios, servicios] = await Promise.all([
          window.UrbanLookAPI.obtenerEmpleadosActivos().catch(() => []),
          window.UrbanLookAPI.obtenerUsuarios().catch(() => []),
          window.UrbanLookAPI.obtenerServiciosActivos().catch(() => [])
        ]);

        if (empleados && empleados.length > 0) {
          const mapaUsers = {};
          (usuarios || []).forEach(u => { mapaUsers[u.id] = u; });

          const selectBarbero = document.getElementById('agenda-barbero-select');
          if (selectBarbero) {
            selectBarbero.innerHTML = '';
            empleados.forEach(emp => {
              const u = mapaUsers[emp.idUsuario];
              const nombreBarbero = u ? `${u.nombre} ${u.apellido}` : `Barbero #${emp.id}`;
              const opt = document.createElement('option');
              opt.value = emp.id;
              opt.textContent = `${nombreBarbero} (${emp.especialidades || 'General'})`;
              selectBarbero.appendChild(opt);
            });
          }
        }

        if (servicios && servicios.length > 0) {
          const selectServicio = document.getElementById('agenda-servicio-select');
          if (selectServicio) {
            selectServicio.innerHTML = '';
            servicios.forEach(s => {
              const opt = document.createElement('option');
              opt.value = s.id;
              const precio = s.precioPromocion || s.precio;
              opt.textContent = `${s.nombre} ($${Number(precio).toLocaleString('es-CO')})`;
              selectServicio.appendChild(opt);
            });
          }
        }
      } catch (e) {
        console.warn('Usando opciones locales de agendamiento');
      }
    });
  </script>
</body>
</html>
````

### `peluqueria-FrondEnd/login.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Iniciar Sesión</title>
  <link rel="stylesheet" href="./Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="./css/estilos.css">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
  <style>
    body {
      background: linear-gradient(rgba(8, 8, 10, 0.85), rgba(8, 8, 10, 0.85)), url('./img/fondo-barberia.jpg') center/cover no-repeat fixed;
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 20px;
    }
  </style>
</head>
<body>

  <div class="modal-card-custom" style="max-width: 480px; margin: auto;">
    <div class="text-start mb-3">
      <a href="./index.html" class="text-warning small text-decoration-none">
        <i class="bi bi-arrow-left"></i> Volver a Urban Look
      </a>
    </div>

    <h2 class="modal-title-custom">INICIO DE SESIÓN</h2>
    <p class="modal-subtitle-custom">Ingresa con tu usuario o correo institucional y contraseña</p>

    <div id="login-error-msg" class="alert alert-danger d-none py-2 small" role="alert"></div>

    <form id="formLogin">
      <div class="mb-3">
        <label for="usuario" class="form-label text-warning small fw-bold">Email / Usuario</label>
        <div class="input-group">
          <span class="input-group-text bg-dark border-secondary text-warning"><i class="bi bi-person-fill"></i></span>
          <input type="text" class="form-control-dark" id="usuario" placeholder="correo@correo.com o nombre de usuario" required autofocus>
        </div>
      </div>

      <div class="mb-3">
        <label for="password" class="form-label text-warning small fw-bold">Contraseña</label>
        <div class="input-group">
          <span class="input-group-text bg-dark border-secondary text-warning"><i class="bi bi-lock-fill"></i></span>
          <input type="password" class="form-control-dark" id="password" placeholder="Escribe tu contraseña" required>
        </div>
      </div>

      <div class="d-flex justify-content-between align-items-center mb-4 text-muted small">
        <div class="form-check">
          <input class="form-check-input" type="checkbox" id="recordarmeCheck" checked>
          <label class="form-check-label text-light" for="recordarmeCheck">Recordarme</label>
        </div>
        <a href="#" onclick="alert('Por favor contacta al administrador del sistema para el restablecimiento de tu contraseña.'); return false;">¿Olvidaste tu contraseña?</a>
      </div>

      <button type="submit" class="btn-gold w-100 py-2 fs-6 mb-3">
        <i class="bi bi-box-arrow-in-right me-1"></i> Ingresar
      </button>
      <a href="./registro.html" class="btn btn-outline-warning w-100 py-2 fs-6 text-uppercase fw-bold text-center d-block">REGISTRARME</a>
    </form>
  </div>

  <script src="./Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="./JavaScript/api.js"></script>
  <script src="./JavaScript/auth.js"></script>
</body>
</html>
````

### `peluqueria-FrondEnd/registro.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Registrarme</title>
  <link rel="stylesheet" href="./Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="./css/estilos.css">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
  <style>
    body {
      background: linear-gradient(rgba(8, 8, 10, 0.85), rgba(8, 8, 10, 0.85)), url('./img/fondo-barberia.jpg') center/cover no-repeat fixed;
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 30px 20px;
    }
  </style>
</head>
<body>

  <div class="modal-card-custom modal-wide" style="margin: auto;">
    <div class="text-start mb-3">
      <a href="./index.html" class="text-warning small text-decoration-none">
        <i class="bi bi-arrow-left"></i> Volver a Urban Look
      </a>
    </div>

    <h2 class="modal-title-custom">REGISTRARME</h2>
    <p class="modal-subtitle-custom">Crea tu cuenta de cliente en URBAN LOOK</p>

    <div id="registro-alert" class="alert d-none py-2 small" role="alert"></div>

    <form id="formRegistroPagina">
      <div class="row g-3">
        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Nombre</label>
          <input type="text" id="regNombre" class="form-control-dark" placeholder="Tu nombre" required>
        </div>
        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Apellido</label>
          <input type="text" id="regApellido" class="form-control-dark" placeholder="Tu apellido" required>
        </div>

        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Tipo de Documento</label>
          <select id="regTipoDoc" class="form-control-dark" required>
            <option value="CC">Cédula de Ciudadanía (CC)</option>
            <option value="TI">Tarjeta de Identidad (TI)</option>
            <option value="CE">Cédula de Extranjería (CE)</option>
            <option value="PASAPORTE">Pasaporte</option>
          </select>
        </div>
        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Número de Documento</label>
          <input type="text" id="regDocumento" class="form-control-dark" placeholder="Número de documento" required>
        </div>

        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Email</label>
          <input type="email" id="regEmail" class="form-control-dark" placeholder="micompania@correo.com" required>
        </div>
        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Nombre de Usuario</label>
          <input type="text" id="regUser" class="form-control-dark" placeholder="usuario_app" required>
        </div>

        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Celular</label>
          <input type="tel" id="regCelular" class="form-control-dark" placeholder="318 000 0000" required>
        </div>
        <div class="col-12 col-sm-6">
          <label class="form-label text-warning small fw-bold">Contraseña</label>
          <input type="password" id="regPassword" class="form-control-dark" placeholder="Escribe tu contraseña" required minlength="4">
        </div>

        <div class="col-12">
          <label class="form-label text-warning small fw-bold">Verificar Contraseña</label>
          <input type="password" id="regPasswordVerify" class="form-control-dark" placeholder="Repite tu contraseña" required minlength="4">
        </div>

        <div class="col-12 mt-4">
          <button type="submit" id="btnRegistrar" class="btn-gold w-100 py-2 fs-6">
            <i class="bi bi-person-plus-fill me-1"></i> Registrarse
          </button>
        </div>

        <div class="col-12 text-center mt-3">
          <small class="text-muted">¿Ya tienes una cuenta? <a href="./login.html" class="text-warning fw-bold">Inicia sesión aquí</a></small>
        </div>
      </div>
    </form>
  </div>

  <script src="./Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="./JavaScript/api.js"></script>
  <script>
    document.getElementById('formRegistroPagina').addEventListener('submit', async function (e) {
      e.preventDefault();
      
      const alertBox = document.getElementById('registro-alert');
      const btn = document.getElementById('btnRegistrar');
      alertBox.className = 'alert d-none py-2 small';

      const nombre = document.getElementById('regNombre').value.trim();
      const apellido = document.getElementById('regApellido').value.trim();
      const identification = document.getElementById('regDocumento').value.trim();
      const correo = document.getElementById('regEmail').value.trim();
      const user = document.getElementById('regUser').value.trim();
      const password = document.getElementById('regPassword').value;
      const passwordVerify = document.getElementById('regPasswordVerify').value;

      if (password !== passwordVerify) {
        alertBox.className = 'alert alert-danger py-2 small';
        alertBox.textContent = 'Las contraseñas no coinciden.';
        return;
      }

      btn.disabled = true;
      btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Registrando...';

      const usuarioData = {
        nombre: nombre,
        apellido: apellido,
        identification: identification,
        correo: correo,
        user: user,
        password: password,
        id_roles: 1 // Rol CLIENTE por defecto
      };

      try {
        await window.UrbanLookAPI.registrarUsuario(usuarioData);
        alertBox.className = 'alert alert-success py-2 small';
        alertBox.textContent = '¡Cuenta registrada con éxito en el sistema! Redirigiendo a inicio de sesión...';
        setTimeout(() => {
          window.location.href = './login.html';
        }, 1500);
      } catch (err) {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-person-plus-fill me-1"></i> Registrarse';
        alertBox.className = 'alert alert-danger py-2 small';
        alertBox.textContent = `Error al registrar: ${err.message}`;
      }
    });
  </script>
</body>
</html>
````

### `peluqueria-FrondEnd/admin/citas.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Panel de Citas</title>
  <link rel="stylesheet" href="../Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="../css/estilos.css">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body class="bg-dark text-light">

  <nav class="navbar navbar-expand-lg navbar-dark bg-black border-bottom border-secondary">
    <div class="container-fluid px-4">
      <a class="navbar-brand fw-bold" href="../index.html">
        URBAN <span class="text-warning">LOOK</span> 
        <small class="fw-normal text-muted" style="font-size: 0.8rem;">| Panel Administrativo</small>
      </a>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#adminNavbar">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" id="adminNavbar">
        <div class="navbar-nav me-auto">
          <a class="nav-link active text-warning fw-bold" href="./citas.html">
            <i class="bi bi-calendar2-check me-1"></i> Citas
          </a>
          <a class="nav-link text-light" href="./empleados.html">
            <i class="bi bi-people-fill me-1"></i> Empleados
          </a>
          <a class="nav-link text-light" href="./dias_libres.html">
            <i class="bi bi-calendar-x me-1"></i> Días Libres
          </a>
          <a class="nav-link text-muted" href="../index.html">
            <i class="bi bi-house me-1"></i> Ver Sitio Web
          </a>
        </div>
        <div class="d-flex align-items-center gap-3">
          <span id="admin-user-display" class="badge bg-warning text-dark px-3 py-2 fw-bold">ADMIN</span>
          <button onclick="cerrarSesion()" class="btn btn-outline-danger btn-sm">
            <i class="bi bi-box-arrow-right me-1"></i> Cerrar Sesión
          </button>
        </div>
      </div>
    </div>
  </nav>

  <div class="container-fluid px-4 my-4">
    <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
      <div>
        <h2 class="fw-bold text-white mb-0">Gestión de Citas</h2>
        <p class="text-muted small mb-0">Consulta y actualización en tiempo real de citas programadas en la base de datos</p>
      </div>
      <div class="d-flex gap-2 align-items-center">
        <span id="contador-pendientes" class="badge bg-warning text-dark fs-6 px-3 py-2">
          <i class="bi bi-clock-history me-1"></i> Cargando pendientes...
        </span>
        <button class="btn btn-outline-warning btn-sm" onclick="cargarCitas()">
          <i class="bi bi-arrow-clockwise me-1"></i> Actualizar
        </button>
      </div>
    </div>

    <div class="card bg-black border border-secondary rounded-3 shadow">
      <div class="card-header bg-dark border-secondary d-flex justify-content-between align-items-center">
        <span class="fw-bold text-warning"><i class="bi bi-table me-2"></i> Listado de Turnos Registrados</span>
        <span class="text-muted small" id="total-citas-count">0 citas</span>
      </div>
      <div class="table-responsive">
        <table class="table table-dark table-hover align-middle mb-0">
          <thead>
            <tr class="table-header-dark">
              <th>ID</th>
              <th>Fecha</th>
              <th>Hora</th>
              <th>Cliente</th>
              <th>Barbero Asignado</th>
              <th>Servicio</th>
              <th>Observaciones</th>
              <th>Estado</th>
              <th class="text-end">Acciones</th>
            </tr>
          </thead>
          <tbody id="tabla-citas-body">
            <tr>
              <td colspan="9" class="text-center py-4 text-muted">
                <div class="spinner-border text-warning spinner-border-sm me-2"></div>
                Cargando citas desde la base de datos...
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>

  <script src="../Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="../JavaScript/api.js"></script>
  <script src="../JavaScript/auth.js"></script>
  <script src="../JavaScript/admin.js"></script>
  <script>
    document.addEventListener('DOMContentLoaded', () => {
      if (!window.AdminModule || !window.AdminModule.verificarPermisosAdmin()) return;

      const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
      if (sesion) {
        const badge = document.getElementById('admin-user-display');
        if (badge) badge.textContent = `${sesion.rol || 'USUARIO'}: ${sesion.usuario}`;
      }
      cargarCitas();
      actualizarContadorPendientes();
    });

    async function actualizarContadorPendientes() {
      try {
        const res = await window.UrbanLookAPI.contarCitasPendientes();
        const total = (res && res.totalPendientes !== undefined) ? res.totalPendientes : 0;
        document.getElementById('contador-pendientes').innerHTML = `<i class="bi bi-clock-history me-1"></i> ${total} Pendientes`;
      } catch (e) {
        document.getElementById('contador-pendientes').innerHTML = `<i class="bi bi-clock-history me-1"></i> Turnos`;
      }
    }

    let mapaUsuarios = {};
    let mapaBarberos = {};
    let mapaServicios = {};

    async function cargarCitas() {
      const tbody = document.getElementById('tabla-citas-body');
      const countEl = document.getElementById('total-citas-count');
      tbody.innerHTML = `<tr><td colspan="9" class="text-center py-4 text-muted"><div class="spinner-border text-warning spinner-border-sm me-2"></div> Conectando con MySQL...</td></tr>`;

      try {
        const [citas, usuarios, empleados, servicios] = await Promise.all([
          window.UrbanLookAPI.obtenerTodasLasCitas().catch(() => []),
          window.UrbanLookAPI.obtenerUsuarios().catch(() => []),
          window.UrbanLookAPI.obtenerEmpleados().catch(() => []),
          window.UrbanLookAPI.obtenerServicios().catch(() => [])
        ]);

        mapaUsuarios = {};
        (usuarios || []).forEach(u => { mapaUsuarios[u.id] = u; });

        mapaServicios = {};
        (servicios || []).forEach(s => { mapaServicios[s.id] = s; });

        mapaBarberos = {};
        (empleados || []).forEach(e => {
          const u = mapaUsuarios[e.idUsuario];
          mapaBarberos[e.id] = u ? `${u.nombre} ${u.apellido}` : `Barbero #${e.id}`;
        });

        if (!citas || citas.length === 0) {
          tbody.innerHTML = `<tr><td colspan="9" class="text-center py-4 text-muted"><i class="bi bi-inbox fs-4 d-block mb-1"></i> No hay citas registradas en la base de datos actualmente.</td></tr>`;
          if (countEl) countEl.textContent = '0 citas';
          return;
        }

        if (countEl) countEl.textContent = `${citas.length} citas`;
        tbody.innerHTML = '';

        citas.forEach(cita => {
          const tr = document.createElement('tr');
          let badgeClass = 'bg-warning text-dark';
          if (cita.estado === 'COMPLETADA') badgeClass = 'bg-success';
          else if (cita.estado === 'CANCELADA') badgeClass = 'bg-danger';
          else if (cita.estado === 'EN ATENCION') badgeClass = 'bg-info text-dark';

          const clienteObj = mapaUsuarios[cita.idCliente];
          const nombreCliente = clienteObj ? `${clienteObj.nombre} ${clienteObj.apellido}` : `Cliente #${cita.idCliente}`;
          const usuarioCliente = clienteObj ? `@${clienteObj.user}` : '';

          const nombreBarbero = mapaBarberos[cita.idEmpleado] || `Barbero #${cita.idEmpleado}`;
          const servicioObj = mapaServicios[cita.idServicio];
          const nombreServicio = servicioObj ? servicioObj.nombre : `Servicio #${cita.idServicio}`;

          tr.innerHTML = `
            <td class="cell-id">#${cita.id}</td>
            <td class="text-white">${cita.fecha || '-'}</td>
            <td class="fw-bold text-warning">${cita.hora ? cita.hora.substring(0,5) : '-'}</td>
            <td>
              <div class="fw-bold text-white">${nombreCliente}</div>
              <small class="cell-subtext">${usuarioCliente}</small>
            </td>
            <td>
              <div class="fw-bold text-warning">${nombreBarbero}</div>
            </td>
            <td>
              <span class="badge bg-dark border border-secondary text-light">${nombreServicio}</span>
            </td>
            <td class="cell-observaciones">
              <i class="bi bi-chat-left-text text-warning me-1 small"></i>${cita.observaciones || 'Sin notas'}
            </td>
            <td><span class="badge ${badgeClass}">${cita.estado || 'PENDIENTE'}</span></td>
            <td class="text-end">
              <div class="btn-group btn-group-sm">
                ${cita.estado !== 'COMPLETADA' ? `<button class="btn btn-outline-success" title="Marcar Completada" onclick="cambiarEstado(${cita.id}, 'COMPLETADA')"><i class="bi bi-check-lg"></i></button>` : ''}
                ${cita.estado !== 'EN ATENCION' && cita.estado !== 'COMPLETADA' ? `<button class="btn btn-outline-info" title="Marcar En Atención" onclick="cambiarEstado(${cita.id}, 'EN ATENCION')"><i class="bi bi-play-fill"></i></button>` : ''}
                ${cita.estado !== 'CANCELADA' ? `<button class="btn btn-outline-warning" title="Cancelar Cita" onclick="cambiarEstado(${cita.id}, 'CANCELADA')"><i class="bi bi-x-lg"></i></button>` : ''}
                <button class="btn btn-outline-danger" title="Eliminar Cita" onclick="eliminarCita(${cita.id})"><i class="bi bi-trash-fill"></i></button>
              </div>
            </td>
          `;
          tbody.appendChild(tr);
        });

        actualizarContadorPendientes();
      } catch (err) {
        console.error(err);
        tbody.innerHTML = `<tr><td colspan="9" class="text-center py-4 text-danger"><i class="bi bi-exclamation-triangle fs-4 d-block mb-1"></i> Error al conectar con el backend: ${err.message}</td></tr>`;
      }
    }

    async function cambiarEstado(id, nuevoEstado) {
      try {
        await window.UrbanLookAPI.cambiarEstadoCita(id, nuevoEstado);
        await cargarCitas();
      } catch (err) {
        alert(`Error al actualizar estado: ${err.message}`);
      }
    }

    async function eliminarCita(id) {
      if (!confirm(`¿Estás seguro de eliminar permanentemente la cita #${id}?`)) return;
      try {
        await window.UrbanLookAPI.eliminarCita(id);
        await cargarCitas();
      } catch (err) {
        alert(`Error al eliminar cita: ${err.message}`);
      }
    }
  </script>
</body>
</html>
````

### `peluqueria-FrondEnd/admin/dias_libres.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Gestión de Días Libres</title>
  <link rel="stylesheet" href="../Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="../css/estilos.css">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body class="bg-dark text-light">

  <nav class="navbar navbar-expand-lg navbar-dark bg-black border-bottom border-secondary">
    <div class="container-fluid px-4">
      <a class="navbar-brand fw-bold" href="../index.html">
        URBAN <span class="text-warning">LOOK</span> 
        <small class="fw-normal text-muted" style="font-size: 0.8rem;">| Panel Administrativo</small>
      </a>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#adminNavbar">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" id="adminNavbar">
        <div class="navbar-nav me-auto">
          <a class="nav-link text-light" href="./citas.html">
            <i class="bi bi-calendar2-check me-1"></i> Citas
          </a>
          <a class="nav-link text-light" href="./empleados.html">
            <i class="bi bi-people-fill me-1"></i> Empleados y Barberos
          </a>
          <a class="nav-link active text-warning fw-bold" href="./dias_libres.html">
            <i class="bi bi-calendar-x me-1"></i> Días Libres
          </a>
          <a class="nav-link text-muted" href="../index.html">
            <i class="bi bi-house me-1"></i> Ver Sitio Web
          </a>
        </div>
        <div class="d-flex align-items-center gap-3">
          <button onclick="cerrarSesion()" class="btn btn-outline-danger btn-sm">
            <i class="bi bi-box-arrow-right me-1"></i> Cerrar Sesión
          </button>
        </div>
      </div>
    </div>
  </nav>

  <div class="container-fluid px-4 my-4">
    <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
      <div>
        <h2 class="fw-bold text-white mb-0">Gestión de Días Libres y Permisos</h2>
        <p class="text-muted small mb-0">Control de descansos programados para bloquear reservas no disponibles en la agenda</p>
      </div>
      <div class="d-flex gap-2">
        <button class="btn btn-gold btn-sm" onclick="abrirModalDiaLibre()">
          <i class="bi bi-calendar-plus-fill me-1"></i> Asignar Día Libre
        </button>
        <button class="btn btn-outline-warning btn-sm" onclick="cargarDiasLibres()">
          <i class="bi bi-arrow-clockwise me-1"></i> Actualizar
        </button>
      </div>
    </div>

    <div class="card bg-black border border-secondary rounded-3 shadow">
      <div class="card-header bg-dark border-secondary">
        <span class="fw-bold text-warning"><i class="bi bi-calendar-event me-2"></i> Listado de Días Libres Registrados</span>
      </div>
      <div class="table-responsive">
        <table class="table table-dark table-hover align-middle mb-0">
          <thead>
            <tr class="table-header-dark">
              <th>ID</th>
              <th>Barbero / Empleado</th>
              <th>Fecha Programada</th>
              <th>Motivo / Razón</th>
              <th>Estado</th>
              <th class="text-end">Acciones</th>
            </tr>
          </thead>
          <tbody id="tabla-dias-libres-body">
            <tr>
              <td colspan="6" class="text-center py-4 text-muted">
                <div class="spinner-border text-warning spinner-border-sm me-2"></div>
                Cargando días libres desde la base de datos...
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>

  <!-- Modal Crear Día Libre -->
  <div class="modal fade" id="modalNuevoDiaLibre" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered">
      <div class="modal-content bg-dark text-light border border-secondary">
        <div class="modal-header border-secondary">
          <h5 class="modal-title text-warning fw-bold"><i class="bi bi-calendar-plus-fill me-2"></i>Registrar Día Libre</h5>
          <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
        </div>
        <form id="formNuevoDiaLibre">
          <div class="modal-body">
            <div class="mb-3">
              <label class="form-label text-warning small fw-bold">Selecciona el Barbero por su Nombre:</label>
              <select id="diaSelectEmpleado" class="form-control-dark" required>
                <option value="">Cargando barberos...</option>
              </select>
              <small class="text-muted">El ID del empleado se asignará automáticamente.</small>
            </div>
            <div class="mb-3">
              <label class="form-label text-warning small fw-bold">Fecha del Día Libre</label>
              <input type="date" id="diaFecha" class="form-control-dark" required>
            </div>
            <div class="mb-3">
              <label class="form-label text-warning small fw-bold">Motivo</label>
              <input type="text" id="diaMotivo" class="form-control-dark" placeholder="Ej: Descanso semanal, Cita médica, Vacaciones" required>
            </div>
            <div class="mb-3">
              <label class="form-label text-warning small fw-bold">Estado del Permiso</label>
              <select id="diaEstado" class="form-control-dark" required>
                <option value="APROBADO">APROBADO</option>
                <option value="PENDIENTE">PENDIENTE</option>
                <option value="RECHAZADO">RECHAZADO</option>
              </select>
            </div>
          </div>
          <div class="modal-footer border-secondary">
            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
            <button type="submit" id="btnGuardarDiaLibre" class="btn btn-gold">Guardar Día Libre</button>
          </div>
        </form>
      </div>
    </div>
  </div>

  <script src="../Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="../JavaScript/api.js"></script>
  <script src="../JavaScript/auth.js"></script>
  <script src="../JavaScript/admin.js"></script>
  <script>
    let mapaNombresEmpleados = {};
    let listaEmpleados = [];

    document.addEventListener('DOMContentLoaded', () => {
      if (!window.AdminModule || !window.AdminModule.verificarPermisosAdmin()) return;

      cargarDiasLibres();
      const inputFecha = document.getElementById('diaFecha');
      if (inputFecha) {
        inputFecha.min = new Date().toISOString().split('T')[0];
      }
    });

    async function abrirModalDiaLibre() {
      const modalEl = document.getElementById('modalNuevoDiaLibre');
      const modal = new bootstrap.Modal(modalEl);
      await poblarSelectBarberos();
      modal.show();
    }

    async function cargarDiasLibres() {
      const tbody = document.getElementById('tabla-dias-libres-body');
      tbody.innerHTML = `<tr><td colspan="6" class="text-center py-4 text-muted"><div class="spinner-border text-warning spinner-border-sm me-2"></div> Cargando días libres...</td></tr>`;

      try {
        const [dias, empleados, usuarios] = await Promise.all([
          window.UrbanLookAPI.obtenerDiasLibres().catch(() => []),
          window.UrbanLookAPI.obtenerEmpleados().catch(() => []),
          window.UrbanLookAPI.obtenerUsuarios().catch(() => [])
        ]);

        listaEmpleados = empleados || [];
        const mapaUsers = {};
        (usuarios || []).forEach(u => { mapaUsers[u.id] = u; });

        mapaNombresEmpleados = {};
        listaEmpleados.forEach(e => {
          const u = mapaUsers[e.idUsuario];
          mapaNombresEmpleados[e.id] = u 
            ? `${u.nombre} ${u.apellido}` 
            : `Empleado #${e.id}`;
        });

        if (!dias || dias.length === 0) {
          tbody.innerHTML = `<tr><td colspan="6" class="text-center py-4 text-muted">No hay días libres registrados en la base de datos.</td></tr>`;
          return;
        }

        tbody.innerHTML = '';
        dias.forEach(item => {
          const tr = document.createElement('tr');
          const badgeClass = item.estado === 'APROBADO' ? 'bg-success' : (item.estado === 'RECHAZADO' ? 'bg-danger' : 'bg-warning text-dark');
          const nombreBarbero = mapaNombresEmpleados[item.idEmpleado] || `Empleado #${item.idEmpleado}`;

          tr.innerHTML = `
            <td class="cell-id">#${item.id}</td>
            <td>
              <div class="fw-bold text-white"><i class="bi bi-person-circle text-warning me-1"></i>${nombreBarbero}</div>
              <small class="cell-subtext">ID Empleado: ${item.idEmpleado}</small>
            </td>
            <td class="fw-bold text-warning">${item.fecha}</td>
            <td class="text-white">${item.motivo}</td>
            <td><span class="badge ${badgeClass}">${item.estado || 'APROBADO'}</span></td>
            <td class="text-end">
              <button class="btn btn-sm btn-outline-danger" title="Eliminar Día Libre" onclick="eliminarDiaLibre(${item.id})">
                <i class="bi bi-trash-fill"></i>
              </button>
            </td>
          `;
          tbody.appendChild(tr);
        });
      } catch (err) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center py-4 text-danger"><i class="bi bi-exclamation-triangle fs-4 d-block mb-1"></i> Error al conectar con el backend: ${err.message}</td></tr>`;
      }
    }

    async function poblarSelectBarberos() {
      const select = document.getElementById('diaSelectEmpleado');
      select.innerHTML = '<option value="">-- Selecciona el Barbero --</option>';

      try {
        if (!listaEmpleados || listaEmpleados.length === 0) {
          listaEmpleados = await window.UrbanLookAPI.obtenerEmpleados();
        }

        listaEmpleados.forEach(e => {
          const nombre = mapaNombresEmpleados[e.id] || `Barbero #${e.id}`;
          const opt = document.createElement('option');
          opt.value = e.id; // El ID numérico se asigna automáticamente al value
          opt.textContent = `${nombre} (${e.especialidades || 'General'})`;
          select.appendChild(opt);
        });
      } catch (err) {
        console.error('Error al poblar barberos:', err);
      }
    }

    document.getElementById('formNuevoDiaLibre').addEventListener('submit', async function(e) {
      e.preventDefault();

      const modalEl = document.getElementById('modalNuevoDiaLibre');
      const modal = bootstrap.Modal.getInstance(modalEl);
      const selectEmp = document.getElementById('diaSelectEmpleado');
      const idEmpleado = parseInt(selectEmp.value, 10);

      if (!idEmpleado) {
        alert('Por favor selecciona un barbero de la lista.');
        return;
      }

      const nuevoDia = {
        idEmpleado: idEmpleado,
        fecha: document.getElementById('diaFecha').value,
        motivo: document.getElementById('diaMotivo').value.trim(),
        estado: document.getElementById('diaEstado').value
      };

      try {
        await window.UrbanLookAPI.crearDiaLibre(nuevoDia);
        if (modal) modal.hide();
        document.getElementById('formNuevoDiaLibre').reset();
        await cargarDiasLibres();
        alert('Día libre registrado con éxito.');
      } catch (err) {
        alert(`Error al guardar día libre: ${err.message}`);
      }
    });

    async function eliminarDiaLibre(id) {
      if (!confirm(`¿Eliminar el registro de día libre #${id}?`)) return;
      try {
        await window.UrbanLookAPI.eliminarDiaLibre(id);
        await cargarDiasLibres();
      } catch (err) {
        alert(`Error al eliminar día libre: ${err.message}`);
      }
    }
  </script>
</body>
</html>
````

### `peluqueria-FrondEnd/admin/empleados.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Gestión de Barberos y Personal</title>
  <link rel="stylesheet" href="../Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="../css/estilos.css">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
</head>
<body class="bg-dark text-light">

  <nav class="navbar navbar-expand-lg navbar-dark bg-black border-bottom border-secondary">
    <div class="container-fluid px-4">
      <a class="navbar-brand fw-bold" href="../index.html">
        URBAN <span class="text-warning">LOOK</span> 
        <small class="fw-normal text-muted" style="font-size: 0.8rem;">| Panel Administrativo</small>
      </a>
      <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#adminNavbar">
        <span class="navbar-toggler-icon"></span>
      </button>
      <div class="collapse navbar-collapse" id="adminNavbar">
        <div class="navbar-nav me-auto">
          <a class="nav-link text-light" href="./citas.html">
            <i class="bi bi-calendar2-check me-1"></i> Citas
          </a>
          <a class="nav-link active text-warning fw-bold" href="./empleados.html">
            <i class="bi bi-people-fill me-1"></i> Empleados y Barberos
          </a>
          <a class="nav-link text-light" href="./dias_libres.html">
            <i class="bi bi-calendar-x me-1"></i> Días Libres
          </a>
          <a class="nav-link text-muted" href="../index.html">
            <i class="bi bi-house me-1"></i> Ver Sitio Web
          </a>
        </div>
        <div class="d-flex align-items-center gap-3">
          <button onclick="cerrarSesion()" class="btn btn-outline-danger btn-sm">
            <i class="bi bi-box-arrow-right me-1"></i> Cerrar Sesión
          </button>
        </div>
      </div>
    </div>
  </nav>

  <div class="container-fluid px-4 my-4">
    <div class="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
      <div>
        <h2 class="fw-bold text-white mb-0">Gestión de Barberos y Empleados</h2>
        <p class="text-muted small mb-0">Administra al personal de trabajo, nombres, habilidades, teléfonos y horarios</p>
      </div>
      <div class="d-flex gap-2">
        <button class="btn btn-gold btn-sm" onclick="abrirModalNuevoEmpleado()">
          <i class="bi bi-person-plus-fill me-1"></i> Agregar Nuevo Barbero
        </button>
        <button class="btn btn-outline-warning btn-sm" onclick="cargarEmpleados()">
          <i class="bi bi-arrow-clockwise me-1"></i> Actualizar
        </button>
      </div>
    </div>

    <div class="card bg-black border border-secondary rounded-3 shadow">
      <div class="card-header bg-dark border-secondary d-flex justify-content-between align-items-center">
        <span class="fw-bold text-warning"><i class="bi bi-people me-2"></i> Equipo de Profesionales</span>
        <span class="text-muted small" id="total-empleados-badge">0 registrados</span>
      </div>
      <div class="table-responsive">
        <table class="table table-dark table-hover align-middle mb-0">
          <thead>
            <tr class="table-header-dark">
              <th>ID</th>
              <th>Barbero / Nombre</th>
              <th>Habilidades y Especialidades</th>
              <th>Teléfono</th>
              <th>Horario Laboral</th>
              <th>Estado</th>
              <th class="text-end">Acciones</th>
            </tr>
          </thead>
          <tbody id="tabla-empleados-body">
            <tr>
              <td colspan="7" class="text-center py-4 text-muted">
                <div class="spinner-border text-warning spinner-border-sm me-2"></div>
                Cargando personal desde la base de datos...
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>

  <!-- Modal Crear Empleado (Sin requerir ingresar IDs manuales) -->
  <div class="modal fade" id="modalNuevoEmpleado" tabindex="-1">
    <div class="modal-dialog modal-dialog-centered modal-lg">
      <div class="modal-content bg-dark text-light border border-secondary">
        <div class="modal-header border-secondary">
          <h5 class="modal-title text-warning fw-bold"><i class="bi bi-person-plus-fill me-2"></i>Registrar Nuevo Barbero / Empleado</h5>
          <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
        </div>

        <div class="modal-body">
          <!-- Pestañas para elegir modo de adición -->
          <ul class="nav nav-pills mb-3 border-bottom border-secondary pb-2" id="pills-tab" role="tablist">
            <li class="nav-item">
              <button class="nav-link active btn-sm text-uppercase fw-bold" id="tab-nuevo-personal" data-bs-toggle="pill" data-bs-target="#panel-nuevo-personal" type="button">
                <i class="bi bi-person-plus me-1"></i> Registrar Persona y Barbero (Nuevo)
              </button>
            </li>
            <li class="nav-item">
              <button class="nav-link btn-sm text-uppercase fw-bold" id="tab-vincular-usuario" data-bs-toggle="pill" data-bs-target="#panel-vincular-usuario" type="button">
                <i class="bi bi-link-45deg me-1"></i> Seleccionar de Usuarios Existentes
              </button>
            </li>
          </ul>

          <div id="empleado-modal-alert" class="alert d-none py-2 small" role="alert"></div>

          <div class="tab-content" id="pills-tabContent">
            <!-- PANEL 1: Registro completo de persona + empleado (Sin IDs manuales) -->
            <div class="tab-pane fade show active" id="panel-nuevo-personal">
              <form id="formNuevoBarberoCompleto">
                <div class="row g-3">
                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Nombre</label>
                    <input type="text" id="nuevoEmpNombre" class="form-control-dark" placeholder="Ej: Camilo" required>
                  </div>
                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Apellido</label>
                    <input type="text" id="nuevoEmpApellido" class="form-control-dark" placeholder="Ej: Vargas" required>
                  </div>

                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Documento de Identidad</label>
                    <input type="text" id="nuevoEmpDocumento" class="form-control-dark" placeholder="Número de cédula" required>
                  </div>
                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Correo Electrónico</label>
                    <input type="email" id="nuevoEmpCorreo" class="form-control-dark" placeholder="camilo@urbanlook.com" required>
                  </div>

                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Nombre de Usuario (Para Iniciar Sesión)</label>
                    <input type="text" id="nuevoEmpUser" class="form-control-dark" placeholder="camilo_barber" required>
                  </div>
                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Contraseña de Acceso</label>
                    <input type="password" id="nuevoEmpPassword" class="form-control-dark" placeholder="Contraseña de acceso" required minlength="4">
                  </div>

                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Teléfono de Contacto</label>
                    <input type="text" id="nuevoEmpTelefono" class="form-control-dark" placeholder="318 000 0000" required>
                  </div>
                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Habilidades y Especialidades</label>
                    <input type="text" id="nuevoEmpEspecialidades" class="form-control-dark" placeholder="Ej: Fade, Barba Spa, Visagismo" required>
                  </div>

                  <div class="col-6 col-md-3">
                    <label class="form-label text-warning small fw-bold">Hora Entrada</label>
                    <input type="time" id="nuevoEmpHoraEntrada" class="form-control-dark" value="08:00" required>
                  </div>
                  <div class="col-6 col-md-3">
                    <label class="form-label text-warning small fw-bold">Hora Salida</label>
                    <input type="time" id="nuevoEmpHoraSalida" class="form-control-dark" value="18:00" required>
                  </div>
                  <div class="col-12 col-md-6 d-flex align-items-center pt-3">
                    <div class="form-check">
                      <input class="form-check-input" type="checkbox" id="nuevoEmpActivo" checked>
                      <label class="form-check-label text-light fw-bold" for="nuevoEmpActivo">Habilitar barbero como Activo</label>
                    </div>
                  </div>

                  <div class="col-12 text-end mt-4">
                    <button type="button" class="btn btn-secondary me-2" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" id="btnGuardarNuevoBarbero" class="btn btn-gold">
                      <i class="bi bi-check-circle-fill me-1"></i> Guardar Barbero
                    </button>
                  </div>
                </div>
              </form>
            </div>

            <!-- PANEL 2: Vincular a usuario existente seleccionando por Nombre -->
            <div class="tab-pane fade" id="panel-vincular-usuario">
              <form id="formVincularEmpleado">
                <div class="row g-3">
                  <div class="col-12">
                    <label class="form-label text-warning small fw-bold">Selecciona el Usuario por Nombre:</label>
                    <select id="vincularSelectUsuario" class="form-control-dark" required>
                      <option value="">Cargando lista de usuarios...</option>
                    </select>
                    <small class="text-muted">El sistema tomará automáticamente el ID del usuario seleccionado.</small>
                  </div>

                  <div class="col-12">
                    <label class="form-label text-warning small fw-bold">Habilidades y Especialidades</label>
                    <input type="text" id="vincularEspecialidades" class="form-control-dark" placeholder="Ej: Tijera, Texturas & Color" required>
                  </div>
                  <div class="col-12 col-md-6">
                    <label class="form-label text-warning small fw-bold">Teléfono de Contacto</label>
                    <input type="text" id="vincularTelefono" class="form-control-dark" placeholder="318 000 0000" required>
                  </div>
                  <div class="col-6 col-md-3">
                    <label class="form-label text-warning small fw-bold">Hora Entrada</label>
                    <input type="time" id="vincularHoraEntrada" class="form-control-dark" value="08:00" required>
                  </div>
                  <div class="col-6 col-md-3">
                    <label class="form-label text-warning small fw-bold">Hora Salida</label>
                    <input type="time" id="vincularHoraSalida" class="form-control-dark" value="18:00" required>
                  </div>
                  <div class="col-12">
                    <div class="form-check">
                      <input class="form-check-input" type="checkbox" id="vincularActivo" checked>
                      <label class="form-check-label text-light fw-bold" for="vincularActivo">Habilitar barbero como Activo</label>
                    </div>
                  </div>

                  <div class="col-12 text-end mt-4">
                    <button type="button" class="btn btn-secondary me-2" data-bs-dismiss="modal">Cancelar</button>
                    <button type="submit" id="btnGuardarVincular" class="btn btn-gold">
                      <i class="bi bi-link-45deg me-1"></i> Asignar como Empleado
                    </button>
                  </div>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <script src="../Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="../JavaScript/api.js"></script>
  <script src="../JavaScript/auth.js"></script>
  <script src="../JavaScript/admin.js"></script>
  <script>
    let usuariosRegistrados = [];
    let mapaUsuarios = {};

    document.addEventListener('DOMContentLoaded', () => {
      if (!window.AdminModule || !window.AdminModule.verificarPermisosAdmin()) return;

      cargarEmpleados();
    });

    function abrirModalNuevoEmpleado() {
      const modalEl = document.getElementById('modalNuevoEmpleado');
      const modal = new bootstrap.Modal(modalEl);
      poblarSelectUsuariosExistentes();
      modal.show();
    }

    async function cargarEmpleados() {
      const tbody = document.getElementById('tabla-empleados-body');
      const badgeTotal = document.getElementById('total-empleados-badge');
      tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted"><div class="spinner-border text-warning spinner-border-sm me-2"></div> Cargando información del personal...</td></tr>`;

      try {
        // Obtenemos en paralelo empleados y usuarios para mostrar nombres reales
        const [empleados, usuarios] = await Promise.all([
          window.UrbanLookAPI.obtenerEmpleados().catch(() => []),
          window.UrbanLookAPI.obtenerUsuarios().catch(() => [])
        ]);

        usuariosRegistrados = usuarios || [];
        mapaUsuarios = {};
        usuariosRegistrados.forEach(u => {
          mapaUsuarios[u.id] = u;
        });

        if (!empleados || empleados.length === 0) {
          tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No hay barberos registrados actualmente en la base de datos. Haz clic en "Agregar Nuevo Barbero".</td></tr>`;
          if (badgeTotal) badgeTotal.textContent = '0 registrados';
          return;
        }

        if (badgeTotal) badgeTotal.textContent = `${empleados.length} registrados`;
        tbody.innerHTML = '';

        empleados.forEach(emp => {
          const usuario = mapaUsuarios[emp.idUsuario];
          const nombreCompleto = usuario 
            ? `${usuario.nombre} ${usuario.apellido}` 
            : `Usuario #${emp.idUsuario}`;
          const detalleUsuario = usuario 
            ? `@${usuario.user} &bull; ${usuario.correo}` 
            : `ID de Sistema: ${emp.idUsuario}`;

          const tr = document.createElement('tr');
          const estadoBadge = emp.activo 
            ? '<span class="badge bg-success">ACTIVO</span>' 
            : '<span class="badge bg-secondary">INACTIVO</span>';

          tr.innerHTML = `
            <td class="cell-id">#${emp.id}</td>
            <td>
              <div class="fw-bold text-white fs-6"><i class="bi bi-person-badge text-warning me-1"></i>${nombreCompleto}</div>
              <small class="cell-subtext">${detalleUsuario}</small>
            </td>
            <td>
              <span class="badge bg-dark border border-secondary text-warning">${emp.especialidades || 'General'}</span>
            </td>
            <td class="text-white">${emp.telefono || '-'}</td>
            <td class="text-white">
              <i class="bi bi-clock me-1 text-warning"></i>${formatearHoraSimple(emp.horaEntrada)} - ${formatearHoraSimple(emp.horaSalida)}
            </td>
            <td>${estadoBadge}</td>
            <td class="text-end">
              <button class="btn btn-sm ${emp.activo ? 'btn-outline-warning' : 'btn-outline-success'} me-1" 
                title="${emp.activo ? 'Desactivar Barbero' : 'Activar Barbero'}" 
                onclick="alternarEstadoEmpleado(${emp.id}, ${!emp.activo}, ${emp.idUsuario}, '${emp.especialidades || ''}', '${emp.telefono || ''}', '${emp.horaEntrada}', '${emp.horaSalida}')">
                <i class="bi ${emp.activo ? 'bi-pause-circle' : 'bi-play-circle'}"></i>
              </button>
              <button class="btn btn-sm btn-outline-danger" title="Eliminar Barbero" onclick="eliminarEmpleado(${emp.id}, '${nombreCompleto}')">
                <i class="bi bi-trash-fill"></i>
              </button>
            </td>
          `;
          tbody.appendChild(tr);
        });
      } catch (err) {
        tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-danger"><i class="bi bi-exclamation-triangle fs-4 d-block mb-1"></i> Error al conectar con el servidor: ${err.message}</td></tr>`;
      }
    }

    function formatearHoraSimple(hora) {
      if (!hora) return '--:--';
      return hora.substring(0, 5);
    }

    function poblarSelectUsuariosExistentes() {
      const select = document.getElementById('vincularSelectUsuario');
      if (!select) return;
      select.innerHTML = '<option value="">-- Selecciona una persona por su nombre --</option>';

      usuariosRegistrados.forEach(u => {
        const opt = document.createElement('option');
        opt.value = u.id; // El ID se asigna automáticamente al valor de la opción
        opt.textContent = `${u.nombre} ${u.apellido} (@${u.user}) - ${u.correo}`;
        select.appendChild(opt);
      });
    }

    // FORMULARIO 1: REGISTRAR NUEVO PERSONAL Y BARBERO (EL ID SE GENERA Y ASIGNA SOLO)
    document.getElementById('formNuevoBarberoCompleto').addEventListener('submit', async function(e) {
      e.preventDefault();
      const alertBox = document.getElementById('empleado-modal-alert');
      const btn = document.getElementById('btnGuardarNuevoBarbero');
      alertBox.className = 'alert d-none py-2 small';

      const nombre = document.getElementById('nuevoEmpNombre').value.trim();
      const apellido = document.getElementById('nuevoEmpApellido').value.trim();
      const documento = document.getElementById('nuevoEmpDocumento').value.trim();
      const correo = document.getElementById('nuevoEmpCorreo').value.trim();
      const user = document.getElementById('nuevoEmpUser').value.trim();
      const password = document.getElementById('nuevoEmpPassword').value;
      const telefono = document.getElementById('nuevoEmpTelefono').value.trim();
      const especialidades = document.getElementById('nuevoEmpEspecialidades').value.trim();
      const horaEntrada = document.getElementById('nuevoEmpHoraEntrada').value + ':00';
      const horaSalida = document.getElementById('nuevoEmpHoraSalida').value + ':00';
      const activo = document.getElementById('nuevoEmpActivo').checked;

      btn.disabled = true;
      btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Registrando...';

      try {
        // 1. Crear el usuario en la tabla usuarios con rol EMPLEADO (id_roles: 2)
        const usuarioPayload = {
          nombre: nombre,
          apellido: apellido,
          identification: documento,
          correo: correo,
          user: user,
          password: password,
          id_roles: 2 // Rol EMPLEADO / BARBERO
        };

        const usuarioCreado = await window.UrbanLookAPI.registrarUsuario(usuarioPayload);
        const nuevoIdUsuario = usuarioCreado.id;

        if (!nuevoIdUsuario) {
          throw new Error('No se pudo obtener el ID autogenerado para el nuevo usuario.');
        }

        // 2. Crear automáticamente el empleado vinculando el ID generado
        const empleadoPayload = {
          idUsuario: nuevoIdUsuario,
          especialidades: especialidades,
          telefono: telefono,
          horaEntrada: horaEntrada,
          horaSalida: horaSalida,
          activo: activo
        };

        await window.UrbanLookAPI.crearEmpleado(empleadoPayload);

        // Cerrar modal y limpiar
        const modalEl = document.getElementById('modalNuevoEmpleado');
        const modal = bootstrap.Modal.getInstance(modalEl);
        if (modal) modal.hide();

        document.getElementById('formNuevoBarberoCompleto').reset();
        await cargarEmpleados();
        alert(`✅ ¡Barbero ${nombre} ${apellido} registrado exitosamente!\n\nSe ha creado su cuenta de usuario y su perfil de empleado con ID asignado automáticamente.`);
      } catch (err) {
        alertBox.className = 'alert alert-danger py-2 small';
        alertBox.textContent = `Error al registrar barbero: ${err.message}`;
      } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-check-circle-fill me-1"></i> Guardar Barbero';
      }
    });

    // FORMULARIO 2: VINCULAR USUARIO EXISTENTE SELECCIONANDO POR NOMBRE
    document.getElementById('formVincularEmpleado').addEventListener('submit', async function(e) {
      e.preventDefault();
      const alertBox = document.getElementById('empleado-modal-alert');
      const btn = document.getElementById('btnGuardarVincular');
      alertBox.className = 'alert d-none py-2 small';

      const selectUsuario = document.getElementById('vincularSelectUsuario');
      const idUsuario = parseInt(selectUsuario.value, 10);

      if (!idUsuario) {
        alertBox.className = 'alert alert-warning py-2 small';
        alertBox.textContent = 'Por favor selecciona un usuario de la lista desplegable.';
        return;
      }

      const especialidades = document.getElementById('vincularEspecialidades').value.trim();
      const telefono = document.getElementById('vincularTelefono').value.trim();
      const horaEntrada = document.getElementById('vincularHoraEntrada').value + ':00';
      const horaSalida = document.getElementById('vincularHoraSalida').value + ':00';
      const activo = document.getElementById('vincularActivo').checked;

      btn.disabled = true;
      btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Vinculando...';

      try {
        const empleadoPayload = {
          idUsuario: idUsuario,
          especialidades: especialidades,
          telefono: telefono,
          horaEntrada: horaEntrada,
          horaSalida: horaSalida,
          activo: activo
        };

        await window.UrbanLookAPI.crearEmpleado(empleadoPayload);

        const modalEl = document.getElementById('modalNuevoEmpleado');
        const modal = bootstrap.Modal.getInstance(modalEl);
        if (modal) modal.hide();

        document.getElementById('formVincularEmpleado').reset();
        await cargarEmpleados();
        alert('✅ Empleado vinculado exitosamente.');
      } catch (err) {
        alertBox.className = 'alert alert-danger py-2 small';
        alertBox.textContent = `Error al asignar empleado: ${err.message}`;
      } finally {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-link-45deg me-1"></i> Asignar como Empleado';
      }
    });

    async function alternarEstadoEmpleado(id, nuevoEstado, idUsuario, especialidades, telefono, horaEntrada, horaSalida) {
      try {
        const payload = {
          id: id,
          idUsuario: idUsuario,
          especialidades: especialidades,
          telefono: telefono,
          horaEntrada: horaEntrada.length === 5 ? horaEntrada + ':00' : horaEntrada,
          horaSalida: horaSalida.length === 5 ? horaSalida + ':00' : horaSalida,
          activo: nuevoEstado
        };
        await window.UrbanLookAPI.actualizarEmpleado(id, payload);
        await cargarEmpleados();
      } catch (err) {
        alert(`Error al actualizar estado del empleado: ${err.message}`);
      }
    }

    async function eliminarEmpleado(id, nombre) {
      if (!confirm(`¿Estás seguro de eliminar al barbero "${nombre}" (#${id})?`)) return;
      try {
        await window.UrbanLookAPI.eliminarEmpleado(id);
        await cargarEmpleados();
      } catch (err) {
        alert(`Error al eliminar empleado: ${err.message}`);
      }
    }
  </script>
</body>
</html>
````

### `peluqueria-FrondEnd/cliente/agendar.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Agendar Cita</title>
  <link rel="stylesheet" href="../Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="../css/estilos.css">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
  <style>
    body {
      background: linear-gradient(rgba(8, 8, 10, 0.9), rgba(8, 8, 10, 0.9)), url('../img/fondo-barberia.jpg') center/cover no-repeat fixed;
      min-height: 100vh;
      color: #fff;
    }
  </style>
</head>
<body>

  <!-- Barra Superior -->
  <header class="top-header">
    <div class="container d-flex justify-content-between align-items-center">
      <a href="../index.html" class="logo-brand">
        URBAN <span>LOOK</span>
      </a>
      <div class="d-flex align-items-center gap-3">
        <span id="cliente-nombre-header" class="text-warning small d-none d-sm-inline"></span>
        <a href="./catalogo.html" class="btn btn-outline-warning btn-sm">
          <i class="bi bi-grid-fill me-1"></i> Catálogo
        </a>
        <a href="../index.html" class="btn btn-outline-secondary btn-sm">
          <i class="bi bi-house me-1"></i> Inicio
        </a>
        <button onclick="cerrarSesion()" class="btn btn-outline-danger btn-sm">
          <i class="bi bi-box-arrow-right me-1"></i> Salir
        </button>
      </div>
    </div>
  </header>

  <div class="container py-5">
    <div class="glass-box mx-auto" style="max-width: 720px;">
      <div class="text-center mb-4">
        <h2 class="section-header-title mb-2">Agendar Cita</h2>
        <p class="text-muted">Reserva tu turno en línea con confirmación inmediata en el sistema</p>
      </div>

      <div id="agendar-alert" class="alert d-none py-2 small" role="alert"></div>

      <form id="formAgendarCliente">
        <div class="row g-3">
          <div class="col-12 col-md-6">
            <label class="form-label text-warning small fw-bold">1. Barbero / Especialista</label>
            <select id="selectBarbero" class="form-control-dark" required>
              <option value="1">Andrés Morales (Barbero Máster)</option>
              <option value="2">Mateo Restrepo (Estilista Capilar)</option>
              <option value="3">Sebastián Castro (Diseñador Facial)</option>
            </select>
          </div>

          <div class="col-12 col-md-6">
            <label class="form-label text-warning small fw-bold">2. Servicio</label>
            <select id="selectServicio" class="form-control-dark" required>
              <option value="1">Corte Clásico + Barba ($29.750)</option>
              <option value="2">Fade / Degradado ($22.000)</option>
              <option value="3">Rapado Uniforme ($18.000)</option>
              <option value="4">Corte Niño ($20.000)</option>
              <option value="5">Perfilado Barba Spa ($18.000)</option>
              <option value="6">Diseño de Cejas ($12.000)</option>
              <option value="7">Facial Vapor de Ozono ($35.000)</option>
              <option value="8">Alisado Capilar Keratina ($57.000)</option>
              <option value="9">Camuflaje Canas ($45.000)</option>
            </select>
          </div>

          <div class="col-12 col-md-6">
            <label class="form-label text-warning small fw-bold">3. Fecha del turno</label>
            <input type="date" id="fechaTurno" class="form-control-dark" required>
          </div>

          <div class="col-12 col-md-6">
            <label class="form-label text-warning small fw-bold">4. Hora</label>
            <select id="horaTurno" class="form-control-dark" required>
              <option value="09:00:00">09:00 AM</option>
              <option value="10:00:00">10:00 AM</option>
              <option value="11:30:00">11:30 AM</option>
              <option value="14:00:00">02:00 PM</option>
              <option value="15:30:00">03:30 PM</option>
              <option value="17:00:00">05:00 PM</option>
              <option value="18:30:00">06:30 PM</option>
            </select>
          </div>

          <div class="col-12">
            <label class="form-label text-warning small fw-bold">Notas o requerimientos especiales (opcional)</label>
            <textarea id="notasTurno" class="form-control-dark" rows="3" placeholder="Ej: cabello sensible, preferencia por navaja nueva, etc."></textarea>
          </div>

          <div class="col-12 mt-4 text-center">
            <button type="submit" id="btnConfirmarTurno" class="btn-gold w-100 py-3 fs-5">
              <i class="bi bi-calendar-check-fill me-2"></i> Confirmar Cita
            </button>
          </div>
        </div>
      </form>
    </div>
  </div>

  <script src="../Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="../JavaScript/api.js"></script>
  <script src="../JavaScript/auth.js"></script>
  <script>
    document.addEventListener('DOMContentLoaded', async () => {
      // Configurar fecha mínima
      const inputFecha = document.getElementById('fechaTurno');
      if (inputFecha) {
        const hoy = new Date().toISOString().split('T')[0];
        inputFecha.min = hoy;
        inputFecha.value = hoy;
      }

      // Comprobar sesión de usuario
      const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
      const headerNombre = document.getElementById('cliente-nombre-header');
      if (sesion && headerNombre) {
        headerNombre.textContent = `Cliente: ${sesion.nombreCompleto || sesion.usuario}`;
      }

      // Parámetros URL (ej: ?servicio=2)
      const urlParams = new URLSearchParams(window.location.search);
      const servParam = urlParams.get('servicio');
      if (servParam) {
        const sel = document.getElementById('selectServicio');
        if (sel) {
          sel.value = servParam;
        }
      }

      // Cargar servicios dinámicamente si el backend está activo
      try {
        const servicios = await window.UrbanLookAPI.obtenerServiciosActivos();
        if (servicios && Array.isArray(servicios) && servicios.length > 0) {
          const selServ = document.getElementById('selectServicio');
          selServ.innerHTML = '';
          servicios.forEach(s => {
            const opt = document.createElement('option');
            opt.value = s.id;
            const precio = s.precioPromocion || s.precio;
            opt.textContent = `${s.nombre} ($${Number(precio).toLocaleString('es-CO')})`;
            selServ.appendChild(opt);
          });
          if (servParam) selServ.value = servParam;
        }
      } catch (e) {
        console.warn('Usando servicios predeterminados');
      }

      // Cargar barberos dinámicamente con sus nombres reales desde el backend
      try {
        const [empleados, usuarios] = await Promise.all([
          window.UrbanLookAPI.obtenerEmpleadosActivos().catch(() => []),
          window.UrbanLookAPI.obtenerUsuarios().catch(() => [])
        ]);

        if (empleados && Array.isArray(empleados) && empleados.length > 0) {
          const mapaUsers = {};
          (usuarios || []).forEach(u => { mapaUsers[u.id] = u; });

          const selBarb = document.getElementById('selectBarbero');
          selBarb.innerHTML = '';
          empleados.forEach(emp => {
            const u = mapaUsers[emp.idUsuario];
            const nombreBarbero = u ? `${u.nombre} ${u.apellido}` : `Barbero #${emp.id}`;
            const opt = document.createElement('option');
            opt.value = emp.id;
            opt.textContent = `${nombreBarbero} (${emp.especialidades || 'General'})`;
            selBarb.appendChild(opt);
          });
        }
      } catch (e) {
        console.warn('Usando barberos predeterminados', e);
      }
    });

    // Enviar formulario al backend
    document.getElementById('formAgendarCliente').addEventListener('submit', async function (e) {
      e.preventDefault();

      const alertBox = document.getElementById('agendar-alert');
      const btn = document.getElementById('btnConfirmarTurno');
      alertBox.className = 'alert d-none py-2 small';

      const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
      if (!sesion || !sesion.idUsuario) {
        alert('Debes iniciar sesión para agendar una cita.');
        window.location.href = '../login.html';
        return;
      }
      const idCliente = sesion.idUsuario;

      const idEmpleado = parseInt(document.getElementById('selectBarbero').value, 10);
      const idServicio = parseInt(document.getElementById('selectServicio').value, 10);
      const fecha = document.getElementById('fechaTurno').value;
      const hora = document.getElementById('horaTurno').value;
      const notas = document.getElementById('notasTurno').value.trim();

      const nuevaCita = {
        idCliente: idCliente,
        idEmpleado: idEmpleado,
        idServicio: idServicio,
        fecha: fecha,
        hora: hora,
        estado: 'PENDIENTE',
        observaciones: notas || `Cita agendada por cliente #${idCliente}`
      };

      btn.disabled = true;
      btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Guardando cita...';

      try {
        const citaCreada = await window.UrbanLookAPI.crearCita(nuevaCita);
        alertBox.className = 'alert alert-success py-3';
        alertBox.innerHTML = `<strong>¡Cita confirmada exitosamente!</strong><br>Turno #${citaCreada.id || ''} programado para el día <strong>${fecha}</strong> a las <strong>${hora}</strong>.`;
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-calendar-check-fill me-2"></i> Confirmar Cita';
        document.getElementById('formAgendarCliente').reset();
      } catch (err) {
        btn.disabled = false;
        btn.innerHTML = '<i class="bi bi-calendar-check-fill me-2"></i> Confirmar Cita';
        alertBox.className = 'alert alert-danger py-2 small';
        alertBox.textContent = `⚠️ No se pudo reservar el turno: ${err.message}`;
      }
    });
  </script>
</body>
</html>
````

### `peluqueria-FrondEnd/cliente/catalogo.html`

````html
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>URBAN LOOK - Catálogo de Servicios</title>
  <link rel="stylesheet" href="../Librerias/bootstrap/css/bootstrap.min.css">
  <link rel="stylesheet" href="../css/estilos.css">
  <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
  <style>
    body {
      background: linear-gradient(rgba(8, 8, 10, 0.95), rgba(8, 8, 10, 0.95)), url('../img/fondo-barberia.jpg') center/cover no-repeat fixed;
      min-height: 100vh;
      color: #fff;
    }
  </style>
</head>
<body>

  <!-- Barra Superior -->
  <header class="top-header">
    <div class="container d-flex justify-content-between align-items-center">
      <a href="../index.html" class="logo-brand">
        URBAN <span>LOOK</span>
      </a>
      <div class="d-flex align-items-center gap-3">
        <span id="user-greeting" class="text-warning small d-none d-sm-inline"></span>
        <a href="./agendar.html" class="btn btn-warning btn-sm fw-bold">
          <i class="bi bi-calendar-plus me-1"></i> Agendar Cita
        </a>
        <a href="../index.html" class="btn btn-outline-secondary btn-sm">
          <i class="bi bi-house me-1"></i> Inicio
        </a>
        <button onclick="cerrarSesion()" class="btn btn-outline-danger btn-sm">
          <i class="bi bi-box-arrow-right me-1"></i> Salir
        </button>
      </div>
    </div>
  </header>

  <header class="py-5 text-center">
    <div class="container">
      <h1 class="fw-bold section-header-title mb-2">Nuestros Cortes y Servicios</h1>
      <p class="lead text-muted">Selecciona tu estilo preferido y agenda tu turno con nuestros barberos expertos.</p>
    </div>
  </header>

  <main class="container mb-5">
    <!-- Contenedor dinámico de servicios -->
    <div class="row g-4" id="catalogo-servicios-container">
      <div class="col-12 text-center py-5">
        <div class="spinner-border text-warning" role="status">
          <span class="visually-hidden">Cargando catálogo...</span>
        </div>
        <p class="text-muted mt-2">Cargando servicios disponibles...</p>
      </div>
    </div>
  </main>

  <script src="../Librerias/bootstrap/js/bootstrap.bundle.min.js"></script>
  <script src="../JavaScript/api.js"></script>
  <script src="../JavaScript/auth.js"></script>
  <script>
    document.addEventListener('DOMContentLoaded', async () => {
      // Mostrar saludo de usuario si está autenticado
      const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
      const greetingEl = document.getElementById('user-greeting');
      if (sesion && greetingEl) {
        greetingEl.textContent = `Hola, ${sesion.nombreCompleto || sesion.usuario}`;
      }

      await cargarCatalogoServicios();
    });

    async function cargarCatalogoServicios() {
      const container = document.getElementById('catalogo-servicios-container');
      try {
        const servicios = await window.UrbanLookAPI.obtenerServiciosActivos();
        if (servicios && Array.isArray(servicios) && servicios.length > 0) {
          renderizarServicios(servicios);
          return;
        }
      } catch (err) {
        console.warn('No se pudieron obtener servicios del backend, usando catálogo base.', err);
      }

      // Catálogo base de respaldo si la base de datos no tiene filas
      renderizarServicios([
        { id: 1, nombre: 'Corte Clásico + Barba', descripcion: 'Perfilado con navaja, toalla caliente y lavado con productos prémium.', precio: 35000, precioPromocion: 29750, duracionMinutos: 60 },
        { id: 2, nombre: 'Fade / Degradado', descripcion: 'Corte moderno de transición milimétrica con tijera y máquina.', precio: 22000, precioPromocion: 22000, duracionMinutos: 45 },
        { id: 3, nombre: 'Rapado Uniforme', descripcion: 'Ejecutado con máquina para un acabado limpio y parejo. Incluye cerquillo.', precio: 18000, precioPromocion: 18000, duracionMinutos: 20 },
        { id: 4, nombre: 'Corte Niño (1 a 12 años)', descripcion: 'Atención con paciencia y técnicas adaptadas para los más pequeños.', precio: 20000, precioPromocion: 20000, duracionMinutos: 30 },
        { id: 5, nombre: 'Perfilado de Barba Spa', descripcion: 'Recorte de volumen, alineado a navaja, doble toalla caliente con aceites.', precio: 18000, precioPromocion: 18000, duracionMinutos: 30 },
        { id: 6, nombre: 'Diseño de Cejas', descripcion: 'Limpieza y perfilado natural con navaja y tijera.', precio: 12000, precioPromocion: 12000, duracionMinutos: 15 },
        { id: 7, nombre: 'Facial Vapor de Ozono', descripcion: 'Apertura de poros con vapor ozonizado, exfoliación y mascarilla de carbón.', precio: 35000, precioPromocion: 35000, duracionMinutos: 35 },
        { id: 8, nombre: 'Alisado Capilar Keratina', descripcion: 'Tratamiento técnico anti-frizz para controlar cabellos rebeldes y ondulados.', precio: 57000, precioPromocion: 57000, duracionMinutos: 60 },
        { id: 9, nombre: 'Tinte / Camuflaje de Canas', descripcion: 'Aplicación de color natural con tratamiento hidratante capilar.', precio: 45000, precioPromocion: 45000, duracionMinutos: 30 }
      ]);
    }

    function renderizarServicios(lista) {
      const container = document.getElementById('catalogo-servicios-container');
      container.innerHTML = '';

      lista.forEach(item => {
        const tienePromo = item.precioPromocion && item.precioPromocion < item.precio;
        const precioFinal = tienePromo ? item.precioPromocion : item.precio;
        const formatoPrecio = Number(precioFinal).toLocaleString('es-CO');
        const formatoOld = tienePromo ? `$${Number(item.precio).toLocaleString('es-CO')}` : '';

        const col = document.createElement('div');
        col.className = 'col-12 col-md-6 col-lg-4';
        col.innerHTML = `
          <div class="glass-box h-100 p-4 d-flex flex-column position-relative">
            ${tienePromo ? '<span class="service-badge-promo">PROMO</span>' : ''}
            <h4 class="fw-bold text-white mb-2">${item.nombre}</h4>
            <div class="text-warning small mb-3">
              <i class="bi bi-clock me-1"></i> ${item.duracionMinutos || 30} min
            </div>
            <p class="text-muted flex-grow-1 small">${item.descripcion || 'Servicio profesional de barbería.'}</p>
            <div class="d-flex justify-content-between align-items-center mt-3 pt-3 border-top border-secondary">
              <div>
                ${tienePromo ? `<span class="text-decoration-line-through text-muted small d-block">${formatoOld}</span>` : ''}
                <span class="fs-4 fw-bold text-warning">$${formatoPrecio}</span>
              </div>
              <a href="./agendar.html?servicio=${item.id}" class="btn btn-gold btn-sm px-3">
                <i class="bi bi-calendar2-check me-1"></i> Agendar
              </a>
            </div>
          </div>
        `;
        container.appendChild(col);
      });
    }
  </script>
</body>
</html>
````

### `peluqueria-FrondEnd/JavaScript/api.js`

````javascript
/**
 * URBAN LOOK - Cliente API REST para Backend Spring Boot
 * Conecta el Front-End directamente con MySQL a través de Spring Boot en el puerto 8080.
 */

const API_CONFIG = {
  BASE_URL: 'http://localhost:8080',
  TIMEOUT_MS: 10000,
  ENDPOINTS: {
    // Autenticación
    LOGIN: '/api/auth/login',

    // Servicios
    SERVICIOS: '/api/servicios',
    SERVICIOS_ACTIVOS: '/api/servicios/estado',

    // Citas
    CITAS: '/api/citas',
    CITAS_POR_CLIENTE: (idCliente) => `/api/citas/cliente/${idCliente}`,
    CITAS_POR_EMPLEADO: (idEmpleado) => `/api/citas/empleado/${idEmpleado}`,
    CITAS_POR_EMPLEADO_FECHA: (idEmpleado, fecha) => `/api/citas/empleado/${idEmpleado}/fecha/${fecha}`,
    CAMBIAR_ESTADO_CITA: (id, nuevoEstado) => `/api/citas/${id}/estado/${nuevoEstado}`,
    CITAS_PENDIENTES_CONTADOR: (idEmpleado) => idEmpleado ? `/api/citas/pendientes/contador?idEmpleado=${idEmpleado}` : '/api/citas/pendientes/contador',

    // Usuarios
    USUARIOS: '/api/usuarios',
    USUARIOS_POR_NOMBRE: (nombres) => `/api/usuarios/findNombres/${nombres}`,

    // Empleados
    EMPLEADOS: '/api/empleados',
    EMPLEADOS_ACTIVOS: '/api/empleados/activos',
    EMPLEADOS_POR_USUARIO: (idUsuario) => `/api/empleados/usuario/${idUsuario}`,

    // Roles y Días Libres
    ROLES: '/api/roles',
    DIAS_LIBRES: '/api/diaslibres'
  }
};

const UrbanLookAPI = {
  /**
   * Helper genérico para peticiones HTTP
   */
  async request(endpoint, options = {}) {
    const url = `${API_CONFIG.BASE_URL}${endpoint}`;
    const defaultHeaders = {
      'Content-Type': 'application/json',
      'Accept': 'application/json'
    };

    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), API_CONFIG.TIMEOUT_MS);

    try {
      const response = await fetch(url, {
        ...options,
        headers: { ...defaultHeaders, ...options.headers },
        signal: controller.signal
      });

      clearTimeout(timeoutId);

      // Si la respuesta no tiene contenido (204 No Content)
      if (response.status === 204) return null;

      const data = await response.json().catch(() => null);

      if (!response.ok) {
        const errorMsg = (data && data.mensaje) || (data && data.error) || `Error ${response.status}: ${response.statusText}`;
        const error = new Error(errorMsg);
        error.status = response.status;
        error.data = data;
        throw error;
      }

      return data;
    } catch (error) {
      clearTimeout(timeoutId);
      if (error.name === 'AbortError') {
        throw new Error('Tiempo de espera agotado al conectar con el servidor.');
      }
      throw error;
    }
  },

  /**
   * Verifica el estado de conexión con el backend
   */
  async verificarConexionBackend() {
    try {
      await this.request(API_CONFIG.ENDPOINTS.SERVICIOS_ACTIVOS, { method: 'GET' });
      return true;
    } catch (err) {
      return false;
    }
  },

  // ============================================================================
  // 1. MÓDULO DE AUTENTICACIÓN (/api/auth)
  // ============================================================================
  /**
   * Inicia sesión contra el backend con usuario/correo y contraseña
   * @param {string} usuario Nombre de usuario o correo electrónico
   * @param {string} password Contraseña
   * @returns {Promise<Object>} { idUsuario, usuario, nombreCompleto, idRol, rol, idEmpleado? }
   */
  async login(usuario, password) {
    return await this.request(API_CONFIG.ENDPOINTS.LOGIN, {
      method: 'POST',
      body: JSON.stringify({ usuario, password })
    });
  },

  // ============================================================================
  // 2. MÓDULO DE USUARIOS (/api/usuarios)
  // ============================================================================
  async registrarUsuario(usuario) {
    return await this.request(API_CONFIG.ENDPOINTS.USUARIOS, {
      method: 'POST',
      body: JSON.stringify(usuario)
    });
  },

  async obtenerUsuarios() {
    return await this.request(API_CONFIG.ENDPOINTS.USUARIOS, { method: 'GET' });
  },

  async obtenerUsuarioPorId(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.USUARIOS}/${id}`, { method: 'GET' });
  },

  async actualizarUsuario(id, usuario) {
    return await this.request(`${API_CONFIG.ENDPOINTS.USUARIOS}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(usuario)
    });
  },

  async eliminarUsuario(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.USUARIOS}/${id}`, { method: 'DELETE' });
  },

  async buscarUsuariosPorNombre(nombres) {
    return await this.request(API_CONFIG.ENDPOINTS.USUARIOS_POR_NOMBRE(nombres), { method: 'GET' });
  },

  // ============================================================================
  // 3. MÓDULO DE SERVICIOS (/api/servicios)
  // ============================================================================
  async obtenerServicios() {
    return await this.request(API_CONFIG.ENDPOINTS.SERVICIOS, { method: 'GET' });
  },

  async obtenerServiciosActivos() {
    return await this.request(API_CONFIG.ENDPOINTS.SERVICIOS_ACTIVOS, { method: 'GET' });
  },

  async obtenerServicioPorId(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.SERVICIOS}/${id}`, { method: 'GET' });
  },

  async crearServicio(servicio) {
    return await this.request(API_CONFIG.ENDPOINTS.SERVICIOS, {
      method: 'POST',
      body: JSON.stringify(servicio)
    });
  },

  async actualizarServicio(id, servicio) {
    return await this.request(`${API_CONFIG.ENDPOINTS.SERVICIOS}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(servicio)
    });
  },

  async eliminarServicio(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.SERVICIOS}/${id}`, { method: 'DELETE' });
  },

  // ============================================================================
  // 4. MÓDULO DE CITAS (/api/citas)
  // ============================================================================
  async obtenerTodasLasCitas() {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS, { method: 'GET' });
  },

  async obtenerCitasPorCliente(idCliente) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_POR_CLIENTE(idCliente), { method: 'GET' });
  },

  async obtenerCitasPorEmpleado(idEmpleado) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_POR_EMPLEADO(idEmpleado), { method: 'GET' });
  },

  async obtenerAgendaEmpleadoPorFecha(idEmpleado, fecha) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_POR_EMPLEADO_FECHA(idEmpleado, fecha), { method: 'GET' });
  },

  async contarCitasPendientes(idEmpleado = null) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS_PENDIENTES_CONTADOR(idEmpleado), { method: 'GET' });
  },

  async crearCita(cita) {
    return await this.request(API_CONFIG.ENDPOINTS.CITAS, {
      method: 'POST',
      body: JSON.stringify(cita)
    });
  },

  async cambiarEstadoCita(idCita, nuevoEstado) {
    return await this.request(API_CONFIG.ENDPOINTS.CAMBIAR_ESTADO_CITA(idCita, nuevoEstado), {
      method: 'PUT'
    });
  },

  async eliminarCita(idCita) {
    return await this.request(`${API_CONFIG.ENDPOINTS.CITAS}/${idCita}`, { method: 'DELETE' });
  },

  // ============================================================================
  // 5. MÓDULO DE EMPLEADOS (/api/empleados)
  // ============================================================================
  async obtenerEmpleados() {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS, { method: 'GET' });
  },

  async obtenerEmpleadosActivos() {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS_ACTIVOS, { method: 'GET' });
  },

  async obtenerEmpleadoPorId(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.EMPLEADOS}/${id}`, { method: 'GET' });
  },

  async obtenerEmpleadoPorUsuario(idUsuario) {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS_POR_USUARIO(idUsuario), { method: 'GET' });
  },

  async crearEmpleado(empleado) {
    return await this.request(API_CONFIG.ENDPOINTS.EMPLEADOS, {
      method: 'POST',
      body: JSON.stringify(empleado)
    });
  },

  async actualizarEmpleado(id, empleado) {
    return await this.request(`${API_CONFIG.ENDPOINTS.EMPLEADOS}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(empleado)
    });
  },

  async eliminarEmpleado(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.EMPLEADOS}/${id}`, { method: 'DELETE' });
  },

  // ============================================================================
  // 6. MÓDULO DE DÍAS LIBRES (/api/diaslibres)
  // ============================================================================
  async obtenerDiasLibres() {
    return await this.request(API_CONFIG.ENDPOINTS.DIAS_LIBRES, { method: 'GET' });
  },

  async crearDiaLibre(diaLibre) {
    return await this.request(API_CONFIG.ENDPOINTS.DIAS_LIBRES, {
      method: 'POST',
      body: JSON.stringify(diaLibre)
    });
  },

  async actualizarDiaLibre(id, diaLibre) {
    return await this.request(`${API_CONFIG.ENDPOINTS.DIAS_LIBRES}/${id}`, {
      method: 'PUT',
      body: JSON.stringify(diaLibre)
    });
  },

  async eliminarDiaLibre(id) {
    return await this.request(`${API_CONFIG.ENDPOINTS.DIAS_LIBRES}/${id}`, { method: 'DELETE' });
  },

  // ============================================================================
  // 7. MÓDULO DE ROLES (/api/roles)
  // ============================================================================
  async obtenerRoles() {
    return await this.request(API_CONFIG.ENDPOINTS.ROLES, { method: 'GET' });
  }
};

window.UrbanLookAPI = UrbanLookAPI;
````

### `peluqueria-FrondEnd/JavaScript/auth.js`

````javascript
/**
 * URBAN LOOK - Módulo de Autenticación Real
 * Conexión directa con POST /api/auth/login del backend Spring Boot
 */

function obtenerUsuarioSesion() {
  const data = localStorage.getItem('usuarioActivo');
  if (!data) return null;
  try {
    return JSON.parse(data);
  } catch (e) {
    localStorage.removeItem('usuarioActivo');
    return null;
  }
}

async function procesarInicioSesion(usuario, password, origen = 'modal', errorElementId = null) {
  if (!usuario || !password) {
    mostrarMensajeError('Por favor ingresa usuario/correo y contraseña.', errorElementId);
    return;
  }

  mostrarMensajeCargando(true, origen);

  try {
    if (!window.UrbanLookAPI) {
      throw new Error('El módulo de API no está inicializado.');
    }

    const respuesta = await window.UrbanLookAPI.login(usuario.trim(), password);

    // Guardar sesión real retornada por Spring Boot / MySQL
    localStorage.setItem('usuarioActivo', JSON.stringify(respuesta));

    const rol = (respuesta.rol || 'CLIENTE').toUpperCase();

    // Redirección basada en rol real
    const isInSubfolder = window.location.pathname.includes('/cliente/') || window.location.pathname.includes('/admin/');
    const basePath = isInSubfolder ? '../' : './';

    if (rol === 'ADMIN' || rol === 'EMPLEADO') {
      window.location.href = `${basePath}admin/citas.html`;
    } else {
      if (origen === 'standalone') {
        window.location.href = `${basePath}cliente/catalogo.html`;
      } else {
        window.location.reload();
      }
    }
  } catch (error) {
    console.error('[Auth Error]', error);
    mostrarMensajeError(error.message || 'Error al iniciar sesión. Verifica tus credenciales.', errorElementId);
  } finally {
    mostrarMensajeCargando(false, origen);
  }
}

function mostrarMensajeError(mensaje, elementId) {
  if (elementId) {
    const el = document.getElementById(elementId);
    if (el) {
      el.textContent = mensaje;
      el.classList.remove('d-none');
      return;
    }
  }
  alert(`⚠️ ${mensaje}`);
}

function mostrarMensajeCargando(cargando, origen) {
  const btnSubmit = origen === 'modal' 
    ? document.querySelector('#formLoginModal button[type="submit"]')
    : document.querySelector('#formLogin button[type="submit"]');

  if (btnSubmit) {
    if (cargando) {
      btnSubmit.disabled = true;
      btnSubmit.dataset.originalText = btnSubmit.innerHTML;
      btnSubmit.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span> Verificando...';
    } else {
      btnSubmit.disabled = false;
      if (btnSubmit.dataset.originalText) {
        btnSubmit.innerHTML = btnSubmit.dataset.originalText;
      }
    }
  }
}

// Handler formulario login en modal (index.html)
document.addEventListener('DOMContentLoaded', () => {
  const formModal = document.getElementById('formLoginModal');
  if (formModal) {
    formModal.addEventListener('submit', async function (e) {
      e.preventDefault();
      const usuarioInput = document.getElementById('usuarioModal');
      const passwordInput = document.getElementById('passwordModal');
      const usuario = usuarioInput ? usuarioInput.value : '';
      const password = passwordInput ? passwordInput.value : '';
      await procesarInicioSesion(usuario, password, 'modal', 'login-modal-error');
    });
  }

  // Handler formulario login en login.html
  const formLogin = document.getElementById('formLogin');
  if (formLogin) {
    formLogin.addEventListener('submit', async function (e) {
      e.preventDefault();
      const usuarioInput = document.getElementById('usuario');
      const passwordInput = document.getElementById('password');
      const usuario = usuarioInput ? usuarioInput.value : '';
      const password = passwordInput ? passwordInput.value : '';
      await procesarInicioSesion(usuario, password, 'standalone', 'login-error-msg');
    });
  }
});

function cerrarSesion() {
  localStorage.removeItem('usuarioActivo');
  const isInSubfolder = window.location.pathname.includes('/cliente/') || window.location.pathname.includes('/admin/');
  if (isInSubfolder) {
    window.location.href = '../index.html';
  } else {
    window.location.reload();
  }
}

window.obtenerUsuarioSesion = obtenerUsuarioSesion;
window.cerrarSesion = cerrarSesion;
````

### `peluqueria-FrondEnd/JavaScript/admin.js`

````javascript
/**
 * URBAN LOOK - Módulo de Administración
 * Control de acceso y utilidades para las vistas del panel admin
 */

const AdminModule = {
  /**
   * Verifica si el usuario activo tiene permiso para ver el panel de administración
   */
  verificarPermisosAdmin() {
    const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
    if (!sesion) {
      alert('Debes iniciar sesión con una cuenta autorizada para acceder al panel de administración.');
      window.location.href = '../login.html';
      return false;
    }

    const rol = (sesion.rol || '').toUpperCase();
    if (rol !== 'ADMIN' && rol !== 'EMPLEADO') {
      alert('Acceso denegado: tu cuenta no posee permisos administrativos.');
      window.location.href = '../index.html';
      return false;
    }

    return true;
  },

  /**
   * Obtiene la clase CSS de Bootstrap para un estado de cita
   */
  obtenerBadgeEstado(estado) {
    switch ((estado || '').toUpperCase()) {
      case 'COMPLETADA': return 'bg-success';
      case 'EN ATENCION': return 'bg-info text-dark';
      case 'CANCELADA': return 'bg-danger';
      case 'PENDIENTE':
      default:
        return 'bg-warning text-dark';
    }
  }
};

window.AdminModule = AdminModule;

````

### `peluqueria-FrondEnd/JavaScript/cliente.js`

````javascript
/**
 * URBAN LOOK - Módulo de Funciones del Cliente
 */

const ClienteModule = {
  /**
   * Formatea un valor numérico a moneda colombiana (COP)
   */
  formatoCOP(valor) {
    return '$' + Number(valor || 0).toLocaleString('es-CO');
  },

  /**
   * Verifica si el usuario actual tiene rol de cliente o está logueado
   */
  verificarAccesoCliente() {
    const sesion = window.obtenerUsuarioSesion ? window.obtenerUsuarioSesion() : null;
    return sesion;
  }
};

window.ClienteModule = ClienteModule;

````

### `peluqueria-FrondEnd/JavaScript/main.js`

````javascript
/*
   URBAN LOOK - JAVASCRIPT PRINCIPAL
   Gestión de vistas, pestañas, modales y selección de citas
  */

document.addEventListener('DOMContentLoaded', () => {
  initNavigation();
  initServicesFilter();
  initServiceSelection();
  initSubtabs();
  initModals();
  checkSessionStatus();
  checkBackendStatus();
});

async function checkBackendStatus() {
  const statusPill = document.getElementById('backend-status-pill');
  if (window.UrbanLookAPI) {
    const online = await window.UrbanLookAPI.verificarConexionBackend();
    if (statusPill) {
      if (online) {
        statusPill.innerHTML = '<i class="bi bi-circle-fill text-success" style="font-size:0.55rem;"></i> Backend: Online (8080)';
        statusPill.className = 'badge rounded-pill bg-success-subtle border border-success text-success small d-none d-md-inline-flex align-items-center gap-1 py-1 px-2';
      } else {
        statusPill.innerHTML = '<i class="bi bi-circle-fill text-danger" style="font-size:0.55rem;"></i> Backend: Desconectado';
        statusPill.className = 'badge rounded-pill bg-dark border border-danger text-danger small d-none d-md-inline-flex align-items-center gap-1 py-1 px-2';
      }
    }
  }
}

// ---------------------------------------------------------
// 1. NAVEGACIÓN POR PESTAÑAS (TABS)
// ---------------------------------------------------------
function initNavigation() {
  const navLinks = document.querySelectorAll('.nav-link-custom');
  const sections = document.querySelectorAll('.section-panel');
  const heroContent = document.getElementById('hero-banner-content');

  navLinks.forEach(link => {
    link.addEventListener('click', (e) => {
      e.preventDefault();
      const targetId = link.getAttribute('data-target');

      // Remover activo de todos los links
      navLinks.forEach(l => l.classList.remove('active'));
      link.classList.add('active');

      // Si selecciona una sección específica
      if (targetId) {
        sections.forEach(sec => sec.classList.remove('active'));
        const targetSec = document.getElementById(targetId);
        if (targetSec) {
          targetSec.classList.add('active');
          // Desplazar suavemente a la sección
          targetSec.scrollIntoView({ behavior: 'smooth', block: 'start' });
        }
      }
    });
  });

  // Botón "AGENDA TU CITA" del Hero
  const heroBtnAgenda = document.getElementById('hero-btn-agenda');
  if (heroBtnAgenda) {
    heroBtnAgenda.addEventListener('click', () => {
      const agendaTab = document.querySelector('[data-target="section-agendar"]');
      if (agendaTab) agendaTab.click();
    });
  }

  // Logo lleva al Inicio
  const logoBrand = document.querySelector('.logo-brand');
  if (logoBrand) {
    logoBrand.addEventListener('click', (e) => {
      e.preventDefault();
      navLinks.forEach(l => l.classList.remove('active'));
      sections.forEach(sec => sec.classList.remove('active'));
      window.scrollTo({ top: 0, behavior: 'smooth' });
    });
  }
}

// ---------------------------------------------------------
// 2. FILTRO DE CATEGORÍAS DE SERVICIOS
// ---------------------------------------------------------
function initServicesFilter() {
  const filterBtns = document.querySelectorAll('.category-pill-btn');
  const serviceCards = document.querySelectorAll('.service-card-item');

  filterBtns.forEach(btn => {
    btn.addEventListener('click', () => {
      filterBtns.forEach(b => b.classList.remove('active'));
      btn.classList.add('active');

      const category = btn.getAttribute('data-category');

      serviceCards.forEach(card => {
        if (category === 'all' || card.getAttribute('data-category') === category) {
          card.style.display = 'block';
          card.style.animation = 'fadeIn 0.3s ease';
        } else {
          card.style.display = 'none';
        }
      });
    });
  });
}

// ---------------------------------------------------------
// 3. SELECCIÓN DINÁMICA DE SERVICIOS Y BARRA FLOTANTE
// ---------------------------------------------------------
let selectedServices = [];

function initServiceSelection() {
  const selectBtns = document.querySelectorAll('.btn-select-service');
  const floatingBar = document.getElementById('floating-cart-bar');
  const countLabel = document.getElementById('cart-service-count');
  const totalLabel = document.getElementById('cart-total-price');
  const btnNext = document.getElementById('cart-btn-next');

  selectBtns.forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.stopPropagation();
      const card = btn.closest('.service-card');
      const id = card.getAttribute('data-id');
      const name = card.getAttribute('data-name');
      const price = parseInt(card.getAttribute('data-price'), 10);

      const index = selectedServices.findIndex(s => s.id === id);
      if (index >= 0) {
        selectedServices.splice(index, 1);
        card.classList.remove('selected');
        btn.textContent = 'Seleccionar';
      } else {
        selectedServices.push({ id, name, price });
        card.classList.add('selected');
        btn.textContent = '✓ Seleccionado';
      }

      updateFloatingBar();
    });
  });

  function updateFloatingBar() {
    if (!floatingBar) return;
    if (selectedServices.length > 0) {
      const total = selectedServices.reduce((sum, item) => sum + item.price, 0);
      countLabel.textContent = `${selectedServices.length} servicio${selectedServices.length > 1 ? 's' : ''} seleccionado${selectedServices.length > 1 ? 's' : ''}`;
      totalLabel.textContent = `$${total.toLocaleString('es-CO')}`;
      floatingBar.classList.add('visible');
    } else {
      floatingBar.classList.remove('visible');
    }
  }

  if (btnNext) {
    btnNext.addEventListener('click', () => {
      const user = localStorage.getItem('usuarioActivo');
      if (!user) {
        openModal('modal-login');
      } else {
        const agendaTab = document.querySelector('[data-target="section-agendar"]');
        if (agendaTab) agendaTab.click();
      }
    });
  }
}

// ---------------------------------------------------------
// 4. SUBPESTAÑAS QUIÉNES SOMOS (HISTORIA Y RESEÑAS)
// ---------------------------------------------------------
function initSubtabs() {
  const subtabBtns = document.querySelectorAll('.subtab-btn');
  const subtabPanels = document.querySelectorAll('.subtab-content');

  subtabBtns.forEach(btn => {
    btn.addEventListener('click', () => {
      subtabBtns.forEach(b => b.classList.remove('active'));
      btn.classList.add('active');

      const targetId = btn.getAttribute('data-subtab');
      subtabPanels.forEach(panel => {
        panel.style.display = panel.id === targetId ? 'block' : 'none';
      });
    });
  });
}

// ---------------------------------------------------------
// 5. GESTIÓN DE MODALES
// ---------------------------------------------------------
function initModals() {
  // Botones para abrir login
  document.querySelectorAll('.btn-open-login').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      closeModal('modal-registro');
      openModal('modal-login');
    });
  });

  // Botones para abrir registro
  document.querySelectorAll('.btn-open-registro').forEach(btn => {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      closeModal('modal-login');
      openModal('modal-registro');
    });
  });

  // Botones de cierre (X)
  document.querySelectorAll('.btn-close-modal').forEach(btn => {
    btn.addEventListener('click', () => {
      const modal = btn.closest('.modal-backdrop-custom');
      if (modal) modal.classList.remove('active');
    });
  });

  // Cerrar al dar clic fuera de la tarjeta modal
  document.querySelectorAll('.modal-backdrop-custom').forEach(modal => {
    modal.addEventListener('click', (e) => {
      if (e.target === modal) {
        modal.classList.remove('active');
      }
    });
  });

  // Alternar visibilidad de contraseña
  document.querySelectorAll('.btn-toggle-pwd').forEach(btn => {
    btn.addEventListener('click', () => {
      const targetInput = document.getElementById(btn.getAttribute('data-input'));
      if (targetInput) {
        targetInput.type = targetInput.type === 'password' ? 'text' : 'password';
      }
    });
  });

  // Formulario de Registro (Conectado con Spring Boot /api/usuarios)
  const formRegistro = document.getElementById('formRegistro');
  if (formRegistro) {
    formRegistro.addEventListener('submit', async (e) => {
      e.preventDefault();

      const nombre = document.getElementById('regNombre')?.value.trim() || '';
      const apellido = document.getElementById('regApellido')?.value.trim() || '';
      const identification = document.getElementById('regDocumento')?.value.trim() || '';
      const correo = document.getElementById('regEmail')?.value.trim() || '';
      const celular = document.getElementById('regCelular')?.value.trim() || '';
      const password = document.getElementById('regPassword')?.value || '';

      const nuevoUsuario = {
        nombre: nombre,
        apellido: apellido,
        identification: identification,
        correo: correo,
        user: correo.split('@')[0] || nombre.toLowerCase(),
        password: password,
        id_roles: 1 // 1 = Cliente por defecto
      };

      console.log('// CONEXIÓN BACKEND: Enviando usuario a http://localhost:8080/api/usuarios', nuevoUsuario);

      try {
        if (!window.UrbanLookAPI) {
          throw new Error('Cliente API no disponible.');
        }
        await window.UrbanLookAPI.registrarUsuario(nuevoUsuario);
        alert(`✅ ¡Cuenta creada exitosamente en la base de datos!\n\nBienvenido ${nombre} ${apellido}. Ahora puedes iniciar sesión.`);
        closeModal('modal-registro');
        openModal('modal-login');
      } catch (err) {
        console.error('[Error de registro]', err);
        alert(`⚠️ No se pudo registrar la cuenta:\n\n${err.message}`);
      }
    });
  }

  // Formulario de Contacto
  const formContacto = document.getElementById('formContacto');
  if (formContacto) {
    formContacto.addEventListener('submit', (e) => {
      e.preventDefault();
      alert('¡Gracias por escribirnos! Tu mensaje ha sido recibido.');
      formContacto.reset();
    });
  }
}

function openModal(modalId) {
  const modal = document.getElementById(modalId);
  if (modal) modal.classList.add('active');
}

function closeModal(modalId) {
  const modal = document.getElementById(modalId);
  if (modal) modal.classList.remove('active');
}

// ---------------------------------------------------------
// 6. ESTADO DE SESIÓN (LOGIN / PERFIL)
// ---------------------------------------------------------
function checkSessionStatus() {
  const userJson = localStorage.getItem('usuarioActivo');
  const btnLoginHeader = document.getElementById('header-btn-login');
  const userProfileDropdown = document.getElementById('header-user-profile');
  const userNameDisplay = document.getElementById('display-user-name');
  const userRoleBadge = document.getElementById('display-user-role');
  const panelAdminLink = document.getElementById('dropdown-link-admin');

  if (userJson) {
    try {
      const user = JSON.parse(userJson);
      if (btnLoginHeader) btnLoginHeader.style.display = 'none';
      if (userProfileDropdown) userProfileDropdown.style.display = 'flex';
      if (userNameDisplay) userNameDisplay.textContent = user.usuario || 'Usuario';
      if (userRoleBadge) userRoleBadge.textContent = user.rol || 'CLIENTE';

      if (panelAdminLink) {
        panelAdminLink.style.display = (user.rol === 'ADMIN' || user.rol === 'EMPLEADO') ? 'flex' : 'none';
      }
    } catch (err) {
      console.error(err);
    }
  } else {
    if (btnLoginHeader) btnLoginHeader.style.display = 'inline-flex';
    if (userProfileDropdown) userProfileDropdown.style.display = 'none';
  }

  // Toggle dropdown del perfil
  const btnAvatar = document.getElementById('btn-toggle-profile-menu');
  const menuDropdown = document.getElementById('profile-menu-dropdown');
  if (btnAvatar && menuDropdown) {
    btnAvatar.addEventListener('click', (e) => {
      e.stopPropagation();
      menuDropdown.classList.toggle('active');
    });
    document.addEventListener('click', () => {
      menuDropdown.classList.remove('active');
    });
  }
}

// Función global para cerrar sesión
window.cerrarSesion = function () {
  localStorage.removeItem('usuarioActivo');
  window.location.reload();
};
````

### `peluqueria-FrondEnd/css/estilos.css`

````css
/* =========================================================
   URBAN LOOK - SISTEMA DE ESTILOS PREMIUM
   Proyecto ADSO Peluquería / Barbería
   ========================================================= */

@import url('https://fonts.googleapis.com/css2?family=Montserrat:ital,wght@0,300;0,400;0,500;0,600;0,700;0,800;1,400&family=Outfit:wght@300;400;500;600;700;800&display=swap');

:root {
  --font-main: 'Outfit', 'Montserrat', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  --font-heading: 'Montserrat', sans-serif;

  /* Paleta cromática Urban Look */
  --bg-deep: #08080a;
  --bg-primary: #0f0f13;
  --bg-card: rgba(22, 22, 28, 0.88);
  --bg-card-hover: rgba(30, 30, 38, 0.95);
  --bg-nav: #1e1e24;
  --bg-nav-active: #32323b;
  
  --gold: #e5a800;
  --gold-hover: #ffbe1a;
  --gold-glow: rgba(229, 168, 0, 0.35);
  --gold-gradient: linear-gradient(135deg, #f5be24 0%, #d49500 100%);
  
  --text-primary: #ffffff;
  --text-muted: #cbd5e1;
  --text-dark: #121214;
  
  --border-subtle: rgba(255, 255, 255, 0.1);
  --border-gold: rgba(229, 168, 0, 0.5);
  
  --shadow-card: 0 10px 30px rgba(0, 0, 0, 0.6);
  --shadow-glow: 0 0 25px rgba(229, 168, 0, 0.25);
  --radius-sm: 8px;
  --radius-md: 14px;
  --radius-lg: 20px;
  --radius-full: 9999px;
  
  --transition: all 0.28s cubic-bezier(0.4, 0, 0.2, 1);
}

/* Reset y Base */
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: var(--font-main);
  background-color: var(--bg-deep);
  color: var(--text-primary);
  line-height: 1.6;
  overflow-x: hidden;
  min-height: 100vh;
}

/* Enlaces */
a {
  color: var(--gold);
  text-decoration: none;
  transition: var(--transition);
}
a:hover {
  color: var(--gold-hover);
}

/* =========================================================
   HEADER & TOP BAR
   ========================================================= */
.top-header {
  background-color: #000000;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  padding: 14px 0;
  position: sticky;
  top: 0;
  z-index: 1020;
}

.logo-brand {
  font-family: var(--font-heading);
  font-size: 1.75rem;
  font-weight: 800;
  letter-spacing: 2px;
  color: #ffffff;
  display: flex;
  align-items: center;
  gap: 6px;
  text-decoration: none;
}

.logo-brand span {
  font-weight: 300;
  color: #e5a800;
}

.logo-brand .badge-adso {
  font-size: 0.65rem;
  font-weight: 700;
  background: rgba(229, 168, 0, 0.18);
  color: var(--gold);
  border: 1px solid var(--border-gold);
  padding: 2px 7px;
  border-radius: var(--radius-sm);
  margin-left: 6px;
  letter-spacing: 1px;
}

.btn-gold {
  background: var(--gold-gradient);
  color: var(--text-dark);
  font-weight: 700;
  font-size: 0.88rem;
  letter-spacing: 0.8px;
  text-transform: uppercase;
  padding: 10px 24px;
  border-radius: var(--radius-sm);
  border: none;
  box-shadow: 0 4px 15px rgba(229, 168, 0, 0.3);
  transition: var(--transition);
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn-gold:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(229, 168, 0, 0.45);
  background: var(--gold-hover);
  color: #000000;
}

.btn-gold:active {
  transform: translateY(0);
}

.btn-outline-gold {
  background: transparent;
  color: var(--gold);
  border: 1.5px solid var(--gold);
  font-weight: 600;
  padding: 8px 18px;
  border-radius: var(--radius-sm);
  transition: var(--transition);
}

.btn-outline-gold:hover {
  background: var(--gold);
  color: #000000;
}

/* Avatar de usuario logueado en Header */
.user-avatar-btn {
  background: none;
  border: none;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: var(--text-primary);
  padding: 4px 10px;
  border-radius: var(--radius-full);
  transition: var(--transition);
}

.user-avatar-btn:hover {
  background: rgba(255, 255, 255, 0.08);
}

.user-avatar-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--gold-gradient);
  color: #000;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
  font-weight: 700;
  box-shadow: 0 0 10px rgba(229, 168, 0, 0.4);
}

/* =========================================================
   BARRA DE NAVEGACIÓN PRINCIPAL (TABS)
   ========================================================= */
.main-nav-bar {
  background-color: var(--bg-nav);
  border-bottom: 2px solid rgba(0, 0, 0, 0.5);
  padding: 0;
  position: sticky;
  top: 69px;
  z-index: 1010;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
}

.nav-tabs-custom {
  display: flex;
  list-style: none;
  margin: 0;
  padding: 0;
  overflow-x: auto;
  scrollbar-width: none;
}
.nav-tabs-custom::-webkit-scrollbar {
  display: none;
}

.nav-tabs-custom .nav-item {
  flex: 1;
  text-align: center;
  white-space: nowrap;
}

.nav-tabs-custom .nav-link-custom {
  display: block;
  padding: 16px 14px;
  font-weight: 700;
  font-size: 0.92rem;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  color: #d1d5db;
  text-decoration: none;
  transition: var(--transition);
  border: none;
  background: transparent;
  cursor: pointer;
  width: 100%;
}

.nav-tabs-custom .nav-link-custom:hover {
  background-color: rgba(255, 255, 255, 0.06);
  color: #ffffff;
}

.nav-tabs-custom .nav-link-custom.active {
  background-color: var(--bg-nav-active);
  color: #ffffff;
  position: relative;
  box-shadow: inset 0 -3px 0 var(--gold);
}

.nav-tabs-custom .nav-link-custom.btn-agenda-nav {
  background: rgba(229, 168, 0, 0.12);
  color: var(--gold);
  font-weight: 800;
}
.nav-tabs-custom .nav-link-custom.btn-agenda-nav:hover,
.nav-tabs-custom .nav-link-custom.btn-agenda-nav.active {
  background: var(--gold);
  color: #000;
}

/* =========================================================
   HERO / MAIN BANNER SECTION
   ========================================================= */
.hero-wrapper {
  position: relative;
  min-height: calc(100vh - 130px);
  display: flex;
  align-items: center;
  justify-content: center;
  background: url('../img/fondo-barberia.jpg') center center / cover no-repeat;
  padding: 60px 20px;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    180deg,
    rgba(8, 8, 10, 0.75) 0%,
    rgba(15, 15, 19, 0.88) 60%,
    rgba(8, 8, 10, 0.98) 100%
  );
  backdrop-filter: blur(2px);
}

.hero-content {
  position: relative;
  z-index: 2;
  text-align: center;
  max-width: 900px;
  margin: 0 auto;
}

.hero-title-group h1 {
  font-family: var(--font-heading);
  font-size: clamp(2.5rem, 6vw, 4.8rem);
  font-weight: 800;
  letter-spacing: 4px;
  line-height: 1.1;
  text-transform: uppercase;
  color: #ffffff;
  text-shadow: 0 4px 20px rgba(0, 0, 0, 0.8);
  margin-bottom: 8px;
}

.hero-title-group h1 span {
  font-weight: 300;
  color: var(--gold);
}

.hero-subtitle {
  font-size: clamp(1.2rem, 2.5vw, 1.8rem);
  font-weight: 700;
  letter-spacing: 2px;
  text-transform: uppercase;
  color: #f1f2f6;
  margin-bottom: 18px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.8);
}

.hero-desc {
  font-size: 1.15rem;
  font-style: italic;
  color: #cbd5e1;
  max-width: 720px;
  margin: 0 auto 36px;
  line-height: 1.7;
}

.hero-cta {
  display: flex;
  justify-content: center;
  gap: 18px;
  flex-wrap: wrap;
}

/* =========================================================
   PANEL CONTENEDOR DE SECCIONES (GLASSMORPHISM)
   ========================================================= */
.section-panel {
  display: none;
  position: relative;
  z-index: 5;
  padding: 40px 0 80px;
  animation: fadeIn 0.4s ease;
}

.section-panel.active {
  display: block;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(14px); }
  to { opacity: 1; transform: translateY(0); }
}

.glass-box {
  background: var(--bg-card);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: 36px;
  margin-bottom: 30px;
}

.section-header-title {
  font-family: var(--font-heading);
  font-size: 2.1rem;
  font-weight: 800;
  letter-spacing: 2px;
  text-transform: uppercase;
  text-align: center;
  margin-bottom: 36px;
  color: #ffffff;
  position: relative;
}

.section-header-title::after {
  content: '';
  display: block;
  width: 60px;
  height: 3px;
  background: var(--gold);
  margin: 10px auto 0;
  border-radius: 2px;
}

/* =========================================================
   SECCIÓN PROFESIONALES
   ========================================================= */
.barber-card {
  background: rgba(18, 18, 24, 0.9);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-md);
  overflow: hidden;
  transition: var(--transition);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.barber-card:hover {
  transform: translateY(-8px);
  border-color: var(--border-gold);
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.8), var(--shadow-glow);
}

.barber-img-container {
  position: relative;
  width: 100%;
  height: 290px;
  overflow: hidden;
  background-color: #141419;
}

.barber-img-container img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.barber-card:hover .barber-img-container img {
  transform: scale(1.05);
}

.barber-rating-badge {
  position: absolute;
  bottom: 12px;
  left: 12px;
  background: rgba(0, 0, 0, 0.75);
  backdrop-filter: blur(6px);
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  color: var(--gold);
  font-size: 0.9rem;
  letter-spacing: 2px;
}

.barber-info {
  padding: 24px;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.barber-name {
  font-family: var(--font-heading);
  font-size: 1.35rem;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 6px;
}

.barber-role {
  color: var(--gold);
  font-weight: 600;
  font-size: 0.88rem;
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 14px;
}

.barber-desc {
  color: var(--text-muted);
  font-size: 0.92rem;
  margin-bottom: 18px;
  flex-grow: 1;
}

.barber-specs {
  list-style: none;
  padding: 0;
  margin: 0 0 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  padding-top: 14px;
}

.barber-specs li {
  font-size: 0.88rem;
  color: #cbd5e1;
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}

.barber-specs li strong {
  color: var(--text-muted);
}

/* =========================================================
   SECCIÓN SERVICIOS
   ========================================================= */
.category-pills {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 34px;
  flex-wrap: wrap;
}

.category-pill-btn {
  background: #1b1b22;
  color: #d1d5db;
  border: 1px solid var(--border-subtle);
  padding: 10px 22px;
  border-radius: var(--radius-sm);
  font-weight: 700;
  font-size: 0.88rem;
  letter-spacing: 1.2px;
  text-transform: uppercase;
  cursor: pointer;
  transition: var(--transition);
}

.category-pill-btn:hover {
  background: #2a2a35;
  color: #ffffff;
}

.category-pill-btn.active {
  background: var(--gold);
  color: #000000;
  border-color: var(--gold);
  box-shadow: 0 4px 14px rgba(229, 168, 0, 0.4);
}

.service-card {
  background: rgba(22, 22, 29, 0.85);
  border: 1.5px solid rgba(255, 255, 255, 0.08);
  border-radius: var(--radius-md);
  padding: 24px;
  transition: var(--transition);
  position: relative;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.service-card:hover {
  border-color: var(--border-gold);
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.7);
}

.service-card.selected {
  border-color: var(--gold);
  background: rgba(229, 168, 0, 0.08);
  box-shadow: 0 0 20px rgba(229, 168, 0, 0.3);
}

.service-badge-promo {
  position: absolute;
  top: 14px;
  right: 14px;
  background: var(--gold-gradient);
  color: #000;
  font-size: 0.75rem;
  font-weight: 800;
  padding: 3px 10px;
  border-radius: var(--radius-sm);
  text-transform: uppercase;
}

.service-title {
  font-size: 1.3rem;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 6px;
}

.service-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.service-duration {
  font-size: 0.88rem;
  color: var(--text-muted);
}

.service-price {
  font-size: 1.4rem;
  font-weight: 800;
  color: var(--gold);
}

.service-old-price {
  font-size: 0.95rem;
  color: #71717a;
  text-decoration: line-through;
  margin-right: 6px;
}

.service-desc {
  font-size: 0.92rem;
  color: #94a3b8;
  margin-bottom: 20px;
  flex-grow: 1;
}

.btn-select-service {
  background: #272730;
  color: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 9px;
  border-radius: var(--radius-sm);
  font-weight: 600;
  font-size: 0.88rem;
  cursor: pointer;
  transition: var(--transition);
  text-align: center;
}

.btn-select-service:hover,
.service-card.selected .btn-select-service {
  background: var(--gold);
  color: #000;
  border-color: var(--gold);
}

/* Barra flotante de servicios seleccionados */
.floating-cart-bar {
  position: fixed;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%) translateY(120px);
  background: rgba(15, 15, 20, 0.95);
  backdrop-filter: blur(14px);
  border: 1.5px solid var(--border-gold);
  padding: 14px 28px;
  border-radius: var(--radius-full);
  display: flex;
  align-items: center;
  gap: 24px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.8), 0 0 25px rgba(229, 168, 0, 0.35);
  z-index: 1030;
  transition: transform 0.35s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.floating-cart-bar.visible {
  transform: translateX(-50%) translateY(0);
}

/* =========================================================
   SECCIÓN QUIÉNES SOMOS (HISTORIA Y RESEÑAS)
   ========================================================= */
.subtabs-nav {
  display: flex;
  justify-content: center;
  border-bottom: 1px solid var(--border-subtle);
  margin-bottom: 30px;
}

.subtab-btn {
  background: transparent;
  border: none;
  color: var(--text-muted);
  font-size: 1.05rem;
  font-weight: 700;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  padding: 12px 30px;
  cursor: pointer;
  transition: var(--transition);
  position: relative;
}

.subtab-btn:hover {
  color: #ffffff;
}

.subtab-btn.active {
  color: var(--gold);
}
.subtab-btn.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--gold);
}

.review-card {
  background: rgba(18, 18, 24, 0.9);
  border: 1px solid var(--border-subtle);
  border-radius: var(--radius-md);
  padding: 24px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.review-stars {
  color: var(--gold);
  font-size: 1.1rem;
  margin-bottom: 14px;
}

.review-text {
  font-size: 0.95rem;
  color: #e2e8f0;
  font-style: italic;
  margin-bottom: 20px;
  flex-grow: 1;
}

.review-author {
  font-weight: 700;
  color: var(--gold);
  font-size: 0.95rem;
  display: flex;
  align-items: center;
  gap: 10px;
}

/* =========================================================
   SECCIÓN CONTÁCTENOS
   ========================================================= */
.contact-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 22px;
}

.contact-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-sm);
  background: rgba(229, 168, 0, 0.14);
  border: 1px solid var(--border-gold);
  color: var(--gold);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.25rem;
  flex-shrink: 0;
}

.contact-info h6 {
  font-weight: 700;
  font-size: 0.88rem;
  color: var(--gold);
  letter-spacing: 1px;
  text-transform: uppercase;
  margin-bottom: 3px;
}

.contact-info p {
  color: #cbd5e1;
  font-size: 0.92rem;
  margin: 0;
}

.form-control-dark {
  background: #141419;
  border: 1px solid rgba(255, 255, 255, 0.15);
  color: #ffffff;
  padding: 12px 16px;
  border-radius: var(--radius-sm);
  font-size: 0.95rem;
  width: 100%;
  transition: var(--transition);
}

.form-control-dark:focus {
  background: #1a1a22;
  border-color: var(--gold);
  outline: none;
  box-shadow: 0 0 10px rgba(229, 168, 0, 0.25);
  color: #ffffff;
}

.form-control-dark::placeholder {
  color: #64748b;
}

/* =========================================================
   MODALES (INICIO SESIÓN, REGISTRO, AGENDAR)
   ========================================================= */
.modal-backdrop-custom {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.85);
  backdrop-filter: blur(8px);
  z-index: 1050;
  display: none;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.modal-backdrop-custom.active {
  display: flex;
  animation: fadeIn 0.25s ease;
}

.modal-card-custom {
  background: #141419;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: var(--radius-lg);
  box-shadow: 0 25px 60px rgba(0, 0, 0, 0.9), 0 0 35px rgba(229, 168, 0, 0.2);
  max-width: 520px;
  width: 100%;
  padding: 36px;
  position: relative;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-card-custom.modal-wide {
  max-width: 680px;
}

.btn-close-modal {
  position: absolute;
  top: 18px;
  right: 18px;
  background: none;
  border: none;
  color: #94a3b8;
  font-size: 1.5rem;
  line-height: 1;
  cursor: pointer;
  transition: var(--transition);
}

.btn-close-modal:hover {
  color: #ffffff;
  transform: scale(1.15);
}

.modal-title-custom {
  font-family: var(--font-heading);
  font-size: 1.8rem;
  font-weight: 800;
  text-align: center;
  letter-spacing: 2px;
  text-transform: uppercase;
  margin-bottom: 6px;
  color: #ffffff;
}

.modal-subtitle-custom {
  text-align: center;
  color: var(--text-muted);
  font-size: 0.95rem;
  margin-bottom: 28px;
}

/* Dropdown Perfil Usuario */
.profile-dropdown-menu {
  position: absolute;
  top: 60px;
  right: 20px;
  background: #141419;
  border: 1px solid var(--border-gold);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
  min-width: 240px;
  padding: 12px 0;
  z-index: 1060;
  display: none;
}

.profile-dropdown-menu.active {
  display: block;
  animation: fadeIn 0.2s ease;
}

.profile-dropdown-header {
  padding: 12px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.profile-dropdown-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 20px;
  color: #cbd5e1;
  text-decoration: none;
  font-size: 0.92rem;
  transition: var(--transition);
}

.profile-dropdown-item:hover {
  background: rgba(229, 168, 0, 0.12);
  color: var(--gold);
}

/* =========================================================
   FOOTER
   ========================================================= */
.main-footer {
  background: #000000;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  padding: 30px 0;
  text-align: center;
  font-size: 0.88rem;
  color: #cbd5e1;
}

.main-footer p {
  margin-bottom: 6px;
}

.main-footer .text-muted {
  color: #cbd5e1 !important;
}

/* =========================================================
   ALTO CONTRASTE Y LEGIBILIDAD EN TABLAS (ID, TEXTOS Y OBSERVACIONES)
   ========================================================= */
.text-muted {
  color: #cbd5e1 !important; /* Gris claro de alto contraste contra fondos oscuros */
}

.table-dark {
  --bs-table-bg: #121217;
  --bs-table-hover-bg: #1d1d26;
  color: #f8fafc !important;
}

.table-dark thead th,
.table-header-dark th {
  background-color: #181820 !important;
  color: #f5be24 !important; /* Títulos de columnas en dorado para perfecto contraste */
  font-size: 0.82rem !important;
  font-weight: 700 !important;
  text-transform: uppercase !important;
  letter-spacing: 0.8px !important;
  padding: 12px 14px !important;
  border-bottom: 2px solid rgba(229, 168, 0, 0.45) !important;
}

.table-dark td {
  color: #f8fafc !important;
  border-color: rgba(255, 255, 255, 0.1) !important;
  padding: 12px 14px !important;
}

.table-dark .text-muted,
.table-dark small.text-muted,
.table-dark td.text-muted {
  color: #cbd5e1 !important;
}

.cell-id {
  color: #fbbf24 !important; /* ID en amarillo/dorado cálido visible y nítido */
  font-weight: 700;
  letter-spacing: 0.5px;
}

.cell-observaciones {
  color: #ffffff !important; /* Observaciones en blanco puro para máxima legibilidad */
  font-size: 0.88rem;
}

.cell-subtext {
  color: #cbd5e1 !important;
  font-size: 0.82rem;
}

/* =========================================================
   RESPONSIVE DESIGN
   ========================================================= */
@media (max-width: 768px) {
  .nav-tabs-custom .nav-link-custom {
    padding: 12px 10px;
    font-size: 0.78rem;
    letter-spacing: 0.8px;
  }
  .glass-box {
    padding: 22px 16px;
  }
  .floating-cart-bar {
    width: 90%;
    padding: 12px 18px;
    gap: 12px;
  }
}
````

