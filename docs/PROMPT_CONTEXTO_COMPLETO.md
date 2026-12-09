# PROMPT DE CONTEXTO COMPLETO - URBAN LOOK / PELUQUERIA ADSO

> Documento de contexto para agentes de IA que deben analizar, modificar o explicar este repositorio.
> Fecha de actualización: 2026-12-09.
> Fuente principal: estado real del directorio y del código actual.

---

## 1. Identidad del proyecto

Urban Look es una aplicación web académica ADSO para administrar una peluquería o barbería. Permite:

- Mostrar servicios activos (vitrina y catálogo con buscador, categorías y promociones) y empleados activos con sus servicios asignados.
- Registrar usuarios clientes (forzado a `CLIENTE` en backend).
- Iniciar sesión con usuario o correo y recuperar contraseña en 2 pasos mediante código temporal enviado por Gmail SMTP.
- Agendar citas exclusivamente desde cuentas `CLIENTE` con flujo `Servicio -> Empleado -> Fecha -> Horario` y bloques reales cada 15 minutos.
- Consultar y gestionar citas recibidas desde el panel de `EMPLEADO` (incluyendo horario laboral, calendario mensual de días libres y solicitudes de cambio de servicios/habilidades).
- Administrar citas globales, empleados (alta, vinculación y edición de servicios y horarios), días libres, solicitudes de cambio de habilidades y directorio/creación de cuentas privilegiadas (`EMPLEADO` / `ADMIN`).
- Consultar roles y servicios.
- Controlar acceso visual en frontend (`localStorage`) y validar permisos por rol y propiedad en backend mediante `PermisosService` leyendo el encabezado `X-Usuario-Id`.

El proyecto tiene tres piezas independientes:

1. **Frontend estático**: HTML, CSS, JavaScript vanilla, Bootstrap local, jQuery `4.0.0` local y Bootstrap Icons `1.11.3` vía CDN.
2. **Servidor frontend Node.js**: `server.js`, puerto `3000`.
3. **API backend Spring Boot**: Java, Spring MVC, Spring Data JPA, Spring Mail, MySQL, puerto `8080`.

No es una aplicación monolítica ni una SPA: cada vista es una página HTML independiente y varias páginas mantienen lógica en bloques `<script>` internos además de los módulos en `JavaScript/`.

---

## 2. Información verificada del repositorio

- Ruta: `C:\Users\Usuario\Desktop\peluqueria adso`
- Repositorio: `DuwanParraL/Proyecto_ADSO_Peluqueria`
- Remoto: `origin` (`https://github.com/DuwanParraL/Proyecto_ADSO_Peluqueria.git`)
- Rama actual: `main` (también existen `remotes/origin/main` y `remotes/origin/copilot/explanation-of-the-project-code`)
- HEAD confirmado más reciente: `590672f299644612c178bd6fb86260d199400ba9`
- Mensaje del HEAD: `actualizacion, cambios en registro, añadido recuperación de clave, administrador será el unico que puede crear cuentas de admin y empleado, los roles son más estrictos, admin y empleados no pueden registrar citas, tendrán control en los servicios que ofrecen, añadido tiempo de almuerzo y cambios en agendación, horarios establecidos claros, servicios anclados a cada profesional`
- Autor: Duwan Parra
- Fecha del HEAD: `2026-12-07`

Cambios vigentes confirmados en el código actual (respecto a versiones anteriores del repositorio):

- El backend escucha en todas las interfaces por `server.address=0.0.0.0`.
- `server.js` sirve el frontend y hace proxy de todas las rutas `/api`, `/api/*` y `/api?...` hacia el backend (`127.0.0.1:8080` por defecto).
- `api.js` usa el origen actual cuando la aplicación corre en el puerto `3000` o bajo HTTPS (permitiendo túneles públicos y acceso desde la red local) e inyecta automáticamente `X-Usuario-Id` desde `localStorage.usuarioActivo`.
- `PermisosService` y `GlobalExceptionHandler` aplican validación de roles/propiedad contra MySQL y respuestas JSON estandarizadas `{ "mensaje": "..." }`.
- Se añadieron recuperación de contraseña por Gmail SMTP (`tokens_recuperacion`), relación real `empleado_servicios`, horario de almuerzo en `empleados`, motor horario real (`/api/citas/disponibilidad`), flujo de solicitudes de cambio (`solicitudes_cambio_empleado`), panel de empleado (`empleado/panel.html`) y directorio/creación de cuentas (`admin/cuentas.html`).
- `RolesInitializer` siembra los 3 roles base si `roles` está vacía y `CatalogoServiciosInitializer` sincroniza de forma idempotente los 9 servicios oficiales al arrancar.
- `INICIAR-PROYECTO.bat` levanta backend y frontend con comprobaciones de disponibilidad, e `INICIAR-PUBLICO.bat` expone el frontend con Cloudflare Tunnel. Ya no existe `iniciar-backend.bat`.

Nota: el estado puede cambiar después de esta actualización. Antes de editar, ejecuta `git status --short` y `git diff --stat`.

Reglas Git:

- No hacer commits, push, merge, rebase, reset, checkout, clean o cambios de rama sin autorización.
- No revertir cambios locales ajenos.
- `target/` es salida generada por Maven y no debe modificarse manualmente.
- No cambiar nombres históricos sin una solicitud explícita.

---

## 3. Estructura principal

```text
peluqueria adso/
├── INICIAR-PROYECTO.bat
├── INICIAR-PUBLICO.bat
├── server.js
├── index.html
├── docs/
│   ├── PROMPT_CONTEXTO_COMPLETO.md
│   └── TUTORIAL_Y_CONTEXTO.md
├── peluqueria-FrondEnd/
│   ├── index.html
│   ├── login.html
│   ├── registro.html
│   ├── admin/
│   │   ├── citas.html
│   │   ├── cuentas.html
│   │   ├── dias_libres.html
│   │   ├── empleados.html
│   │   └── solicitudes.html
│   ├── empleado/
│   │   └── panel.html
│   ├── cliente/
│   │   ├── agendar.html
│   │   └── catalogo.html
│   ├── css/
│   │   └── estilos.css
│   ├── img/
│   ├── JavaScript/
│   │   ├── api.js
│   │   ├── auth.js
│   │   ├── main.js
│   │   ├── admin.js
│   │   ├── empleado.js
│   │   └── cliente.js
│   └── Librerias/
│       ├── bootstrap/
│       └── jquery/
└── peluqueria-backend/
    ├── pom.xml
    ├── mvnw
    ├── mvnw.cmd
    ├── src/
    │   ├── main/
    │   │   ├── java/com/sena/adso/peluqueria/adso/
    │   │   └── resources/application.properties
    │   └── test/java/com/sena/adso/peluqueria/adso/
    │       ├── PeluqueriaAdsoApplicationTests.java
    │       └── servicios/
    │           ├── CitasDisponibilidadServiceTest.java
    │           ├── RecuperacionPasswordServiceTest.java
    │           ├── ServiciosServicesTest.java
    │           ├── SolicitudesAndCitasTest.java
    │           └── UsuariosServicesTest.java
    ├── database/                      # Carpeta local vacía (sin scripts .sql ni seguimiento en Git)
    └── target/
```

El nombre `peluqueria-FrondEnd` contiene una errata histórica: se escribe exactamente así y no debe renombrarse sin autorización.

---

## 4. Cómo arrancar y validar

### Inicio rápido en Windows

Ejecuta desde la raíz:

```bat
INICIAR-PROYECTO.bat
```

El archivo comprueba que `node`, `peluqueria-backend\mvnw.cmd` y `server.js` existan, y abre dos procesos:

- Backend con `mvnw.cmd spring-boot:run` en `peluqueria-backend/`
- Frontend con `node server.js` en la raíz

También espera hasta 30 segundos a que `http://localhost:3000/` y `http://localhost:8080/api/servicios/estado` respondan, consulta la IP LAN con `node server.js --print-ip` y abre `http://localhost:3000` si el frontend responde.

### Inicio público con Cloudflare

Ejecuta desde la raíz:

```bat
INICIAR-PUBLICO.bat
```

Llama primero a `INICIAR-PROYECTO.bat` y después abre un túnel con:

```bat
cloudflared tunnel --url http://127.0.0.1:3000
```

Requiere que `cloudflared` esté instalado y disponible en el `PATH`.

### Servicios

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- MySQL: normalmente `localhost:3306`
- Base de datos configurada: `peluqueria_adso`

### Comprobaciones manuales

```bat
curl.exe --fail http://localhost:3000/
curl.exe --fail http://localhost:8080/api/servicios/estado
```

### Backend y pruebas desde Maven

Arranque directo:

```bat
cd peluqueria-backend
mvnw.cmd spring-boot:run
```

Ejecución completa de pruebas:

```bat
cd peluqueria-backend
mvnw.cmd test
```

> Nota sobre pruebas: `PeluqueriaAdsoApplicationTests` usa `@SpringBootTest` y se conecta a MySQL (`peluqueria_adso`); si MySQL no está iniciado o no existe la base de datos, fallará el contexto de arranque. Las 5 clases unitarias en `servicios/` (`CitasDisponibilidadServiceTest`, `RecuperacionPasswordServiceTest`, `ServiciosServicesTest`, `SolicitudesAndCitasTest`, `UsuariosServicesTest`) usan JUnit 5 + Mockito y pueden ejecutarse sin MySQL filtrando `-Dtest=*Test` en `servicios/`:
>
> ```bat
> mvnw.cmd test -Dtest=CitasDisponibilidadServiceTest,RecuperacionPasswordServiceTest,ServiciosServicesTest,SolicitudesAndCitasTest,UsuariosServicesTest
> ```

### Frontend directo sin Node

`index.html` en la raíz redirige a `./peluqueria-FrondEnd/index.html`, pero las llamadas al backend desde `file://` o servidores distintos del puerto `3000` apuntan directamente al puerto `8080` sin usar el proxy de `server.js`.

---

## 5. Arquitectura y flujo

```text
Navegador
  -> server.js (:3000)
  -> HTML/CSS/JS estáticos en peluqueria-FrondEnd
  -> fetch() a /api/... en el mismo origen (con encabezado X-Usuario-Id si hay sesión)
  -> proxy HTTP de server.js
  -> backend Spring Boot (127.0.0.1:8080)
  -> @RestController + PermisosService (validación contra MySQL)
  -> @Service
  -> JpaRepository
  -> entidades JPA
  -> MySQL peluqueria_adso
```

### Backend

Paquete base `com.sena.adso.peluqueria.adso`:

```text
com.sena.adso.peluqueria.adso
├── PeluqueriaAdsoApplication
├── ServletInitializer
├── configuracion
│   ├── ApiException
│   ├── CatalogoServiciosInitializer
│   ├── GlobalExceptionHandler
│   ├── RolesInitializer
│   └── corsConfig
├── controladores
│   ├── AuthController
│   ├── CitasController
│   ├── DiasLibresController
│   ├── EmpleadosController
│   ├── RolesController
│   ├── ServiciosController
│   ├── SolicitudesCambioEmpleadoController
│   └── usuariosController
├── servicios
│   ├── CitasServices
│   ├── DiasLibresServices
│   ├── EmpleadosServices
│   ├── PasswordService
│   ├── PermisosService
│   ├── RecuperacionPasswordService
│   ├── RolesServices
│   ├── ServiciosServices
│   ├── SolicitudesCambioEmpleadoService
│   └── UsuariosServices
├── repositorios
│   ├── CitasRepository
│   ├── DiasLibreRepository
│   ├── EmpleadoServiciosRepository
│   ├── EmpleadosRepository
│   ├── RolesRepository
│   ├── ServiciosRepository
│   ├── SolicitudesCambioEmpleadoRepository
│   ├── TokensRecuperacionRepository
│   └── UsuariosRepository
└── entidades
    ├── CitasEntity
    ├── DiasLibresEntity
    ├── EmpleadoServiciosEntity
    ├── EmpleadosEntity
    ├── RolesEntity
    ├── ServiciosEntity
    ├── SolicitudesCambioEmpleadoEntity
    ├── TokensRecuperacionEntity
    └── UsuariosEntity
```

Tecnología definida en `pom.xml`:

- Spring Boot `4.1.1` (`spring-boot-starter-parent`)
- Java `25`
- Empaquetado `war` (`spring-boot-starter-tomcat` con scope `provided`)
- Spring Boot Web MVC (`spring-boot-starter-webmvc`)
- Spring Data JPA (`spring-boot-starter-data-jpa`)
- Spring Boot Mail (`spring-boot-starter-mail`)
- MySQL Connector/J (`mysql-connector-j`)
- Actuator (`spring-boot-starter-actuator`)
- DevTools (`spring-boot-devtools`, opcional en runtime)
- Dependencias de pruebas Spring Boot (`spring-boot-starter-data-jpa-test`, `spring-boot-starter-webmvc-test`)

### Configuración

`application.properties` contiene:

- Aplicación: `peluqueria-adso`
- Dirección de enlace: `0.0.0.0`
- Puerto backend: `8080`
- URL MySQL por defecto: `jdbc:mysql://localhost:3306/peluqueria_adso?useSSL=false&serverTimezone=UTC`
- Usuario por defecto: `root`
- Contraseña por defecto: vacía
- Driver: `com.mysql.cj.jdbc.Driver`
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.show-sql=true`
- `spring.jpa.open-in-view=false`
- Correo SMTP Gmail: `smtp.gmail.com:587` con `mail.smtp.auth=true`, `starttls.enable=true`, `starttls.required=true` y timeouts de 5000 ms.

Variables de entorno configurables:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `MAIL_USERNAME` (correo Gmail para envío SMTP en recuperación de clave)
- `MAIL_PASSWORD` (Contraseña de Aplicación de Google para SMTP)

Las entidades JPA crean o actualizan las tablas automáticamente. No hay Flyway, Liquibase ni scripts SQL en el directorio actual (`peluqueria-backend/database/` está vacío). Al iniciar la app, `RolesInitializer` siembra los 3 roles si la tabla `roles` está vacía y `CatalogoServiciosInitializer` sincroniza los 9 servicios oficiales.

---

## 6. Servidor frontend

`server.js` usa los módulos nativos `http`, `fs`, `path` y `os` de Node.js. No usa Express.

- Puerto por defecto: `3000` (configurable con `PORT`).
- Directorio base: `peluqueria-FrondEnd`.
- `/` o vacío se convierte en `/index.html`.
- Las rutas `/api`, `/api/*` y `/api?...` se reenvían por proxy al backend.
- Backend destino configurable con `BACKEND_HOST` (defecto `127.0.0.1`) y `BACKEND_PORT` (defecto `8080`).
- Escucha en `0.0.0.0` para permitir acceso por la red local.
- `getLocalIp()` prioriza interfaces IPv4 no internas: Wi-Fi/WLAN (`1`) > Ethernet/LAN (`2`) > otras físicas (`3`) > adaptadores virtuales (`10`: VirtualBox, VMware, VBox, vEthernet, WSL, Hyper-V, Docker, Loopback, Npcap, APIPA `169.254.*`).
- `node server.js --print-ip` imprime únicamente la IP LAN seleccionada.
- Detecta archivos mediante `fs.stat`.
- Devuelve `400 Bad Request` si `decodeURIComponent` falla con una URL malformada.
- Devuelve `403 Forbidden` para intentos de salida fuera de `BASE_DIR`.
- Devuelve `404 Not Found` si la ruta no existe o no es archivo.
- Reconoce MIME para `.html`, `.css`, `.js`, `.json`, `.png`, `.jpg`, `.jpeg`, `.gif`, `.webp`, `.svg`, `.ico`, `.woff`, `.woff2`, `.ttf`.
- Devuelve `502 Bad Gateway` en JSON si no puede comunicarse con el backend.

`server.js` no autentica ni accede directamente a MySQL; actúa como servidor estático y proxy HTTP.

---

## 7. JavaScript del frontend

### `api.js`

Es la capa central de consumo REST.

- Expone `window.UrbanLookAPI`, `window.UrbanLookServiciosUI` y `window.UrbanLookHorariosUI`.
- `obtenerBaseUrl()`:
  - Si se carga mediante `file://`, usa `http://localhost:8080`.
  - Si corre en puerto `3000` (desde `server.js`) o bajo `https:`, usa `window.location.origin` y las llamadas `/api/...` pasan por el proxy de `server.js`.
  - En otros servidores locales, usa `http://<hostname>:8080`.
- `obtenerActorHeaders()` lee `localStorage.usuarioActivo` y, si existe `idUsuario`, añade automáticamente el encabezado `'X-Usuario-Id'` en cada petición.
- Timeout de `10000` ms usando `AbortController`.
- Respuesta HTTP `204` devuelve `null`.
- Los errores extraen `data.mensaje` o `data.error` y adjuntan `error.status` y `error.data`.

Métodos en `UrbanLookAPI`:

- Conexión: `verificarConexionBackend()` (consulta `GET /api/servicios/estado`).
- Autenticación: `login(usuario, password)`, `registrarClientePublico(usuario)`, `solicitarRecuperacionPassword(identificador)`, `restablecerPassword(identificador, codigo, nuevaPassword)`.
- Usuarios: `registrarUsuario(usuario)`, `crearCuentaAdmin(payload)`, `obtenerUsuarios()`, `obtenerUsuarioPorId(id)`, `actualizarUsuario(id, usuario)`, `eliminarUsuario(id)`, `buscarUsuariosPorNombre(nombres)`.
- Servicios: `obtenerServicios()`, `obtenerServiciosActivos()`, `obtenerServicioPorId(id)`, `crearServicio(servicio)`, `actualizarServicio(id, servicio)`, `eliminarServicio(id)`.
- Citas: `obtenerTodasLasCitas()`, `obtenerCitasPorCliente(idCliente)`, `obtenerCitasPorEmpleado(idEmpleado)`, `obtenerAgendaEmpleadoPorFecha(idEmpleado, fecha)`, `obtenerDisponibilidadCitas(idEmpleado, fecha, idServicio)`, `obtenerFechaHoyLocal()`, `contarCitasPendientes(idEmpleado = null)`, `crearCita(cita)`, `cambiarEstadoCita(idCita, nuevoEstado)`, `eliminarCita(idCita)`. *(Nota: `GET /api/citas/{id}` y `PUT /api/citas/{id}` existen en backend, pero no tienen método wrapper en `api.js`).*
- Empleados: `obtenerEmpleados()`, `obtenerEmpleadosActivos()`, `obtenerEmpleadoPorId(id)`, `obtenerEmpleadoPorUsuario(idUsuario)`, `obtenerEmpleadosPorServicio(idServicio)`, `obtenerServiciosDeEmpleado(idEmpleado)`, `crearEmpleado(empleado)`, `actualizarEmpleado(id, empleado)`, `eliminarEmpleado(id)`.
- Días libres: `obtenerDiasLibres()`, `crearDiaLibre(diaLibre)`, `actualizarDiaLibre(id, diaLibre)`, `eliminarDiaLibre(id)`, `obtenerDiasLibresPorEmpleado(idEmpleado)`.
- Solicitudes de cambio de empleado: `crearSolicitudCambioEmpleado(payload)`, `obtenerMisSolicitudesCambio()`, `obtenerSolicitudesCambio(estado = '')`, `contarSolicitudesCambioPendientes()`, `resolverSolicitudCambio(id, estado, comentarioAdmin = '')`.
- Roles: `obtenerRoles()`.

Utilidades UI en `api.js`:

- `UrbanLookServiciosUI`: `normalizarTexto()` (sin tildes/mayúsculas), `calcularPrecio()` (detecta promociones `0 < precioPromocion < precio` y `% OFF`), `renderizarSelectorCheckboxes()` (agrupado por categoría con buscador en tiempo real, `Seleccionar todos` sobre visibles, `Limpiar` y contador) y `obtenerSeleccionadosCheckboxes()`.
- `UrbanLookHorariosUI`: `renderizarBloques()` agrupa los bloques de `GET /api/citas/disponibilidad` en **Mañana** (`MANANA`) y **Tarde** (`TARDE`) como botones seleccionables, o muestra alerta con `motivo` cuando no hay cupos.

### `auth.js`

- Expone `window.obtenerUsuarioSesion` y `window.cerrarSesion`.
- Lee y guarda `usuarioActivo` en `localStorage`.
- Maneja `#formLoginModal` (`index.html`, origen `'modal'`) y `#formLogin` (`login.html`, origen `'standalone'`).
- Redirecciones tras login exitoso:
  - `ADMIN` -> `admin/citas.html`
  - `EMPLEADO` -> `empleado/panel.html`
  - `CLIENTE` -> `cliente/catalogo.html` si usa `login.html` (`standalone`), o recarga la página si usa el modal de `index.html`.
- `initRecuperacionPassword()` gestiona `#modal-recuperar` (flujo en 2 pasos: `#formRecuperarSolicitar` -> `#formRecuperarRestablecer` en `index.html` y `login.html`).
- `cerrarSesion()` elimina `usuarioActivo` y redirige a `../index.html` desde `/cliente/`, `/admin/` o `/empleado/`, o recarga en raíz.

`localStorage` es solo persistencia de sesión en cliente y control visual de UI; la autorización real se valida en backend con `X-Usuario-Id` en `PermisosService`.

### `main.js`

Controla la página `peluqueria-FrondEnd/index.html`:

- Navegación por pestañas (`.nav-link-custom`) y subpestañas de Quiénes Somos (`Historia` / `Reseñas`).
- Verificación visual del estado del backend (`#backend-status-pill`).
- Vitrina dinámica de servicios desde `GET /api/servicios/estado` con buscador en tiempo real (nombre, descripción, categoría), pills dinámicas por categoría y `Promociones` (si existen), y etiquetas `% OFF`.
- Selección de 1 servicio por cita y barra flotante (`#floating-cart-bar`): exige sesión en `localStorage` (si no hay sesión abre `#modal-login`) y redirige a `./cliente/agendar.html?servicio={id}`.
- Oculta la pestaña, botón hero, enlace de perfil, barra flotante y botones de selección/agendamiento cuando `esRolSinAgendamiento()` detecta `EMPLEADO` o `ADMIN`.
- Registro público desde `#formRegistro` enviando a `POST /api/auth/registro` (`CLIENTE` forzado).
- Formulario `#formContacto` únicamente visual (muestra `alert` y resetea el formulario sin llamar al backend).
- Sobrescribe `window.cerrarSesion` en `index.html` para limpiar `usuarioActivo` y recargar la página.

### `admin.js`

Expone `window.AdminModule`:

- `verificarPermisosAdmin()`: exige `usuarioActivo` en `localStorage`; si no hay sesión redirige a `../login.html`; si el rol es `EMPLEADO` redirige a `../empleado/panel.html`; si no es `ADMIN` redirige a `../index.html`.
- `obtenerBadgeEstado(estado)`: mapea estados de cita (`COMPLETADA`, `ACEPTADA`, `EN ATENCION`, `RECHAZADA`, `CANCELADA`, `PENDIENTE`) a clases Bootstrap.
- `cargarBadgeSolicitudesAdmin()`: consulta `GET /api/solicitudes-empleado/pendientes/contador` y actualiza `#badge-solicitudes-pendientes` en la barra de navegación administrativa.

### `empleado.js`

Expone `window.EmpleadoModule` para `empleado/panel.html`:

- `verificarPermisosEmpleado()`: si no hay sesión redirige a `../login.html`; si es `ADMIN` redirige a `../admin/citas.html`; si no es `EMPLEADO` redirige a `../index.html`.
- Carga el perfil vía `GET /api/empleados/usuario/{idUsuario}` y muestra jornada, horario de almuerzo, estado, teléfono y servicios asignados.
- Citas recibidas: filtro por estado y botones de transición según estado actual (`PENDIENTE -> ACEPTADA | RECHAZADA`, `ACEPTADA -> EN ATENCION | COMPLETADA | RECHAZADA`, `EN ATENCION -> COMPLETADA`) usando `PUT /api/citas/{id}/estado/{nuevoEstado}`.
- Calendario mensual interactivo de `dias_libres` (`GET /api/diaslibres/empleado/{idEmpleado}`) con estados `APROBADO`, `PENDIENTE` y `RECHAZADO`.
- Selector de servicios activos (`UrbanLookServiciosUI`) para enviar solicitudes de cambio (`POST /api/solicitudes-empleado`) y tabla de historial propio (`GET /api/solicitudes-empleado/mias`).

### `cliente.js`

Expone `window.ClienteModule` con utilidades mínimas: `formatoCOP(valor)` y `verificarAccesoCliente()`.

---

## 8. Páginas frontend

| Página | Propósito |
|---|---|
| `index.html` (raíz) | Redirige automáticamente con meta refresh y `window.location.replace` hacia `./peluqueria-FrondEnd/index.html`. |
| `peluqueria-FrondEnd/index.html` | Inicio público: empleados dinámicos (`GET /api/empleados/activos`, reemplazando 3 tarjetas estáticas de respaldo), vitrina de servicios con búsqueda y categorías, historia/reseñas, contacto visual (`#formContacto`), login modal, registro público (`CLIENTE`), recuperación de clave en 2 pasos y agendamiento rápido exclusivo para `CLIENTE`. |
| `peluqueria-FrondEnd/login.html` | Inicio de sesión independiente (`usuario` o `correo`) y modal de recuperación de contraseña en 2 pasos. |
| `peluqueria-FrondEnd/registro.html` | Registro público de usuario (`POST /api/auth/registro`, rol `CLIENTE` forzado). |
| `peluqueria-FrondEnd/cliente/catalogo.html` | Catálogo de servicios activos con buscador, categorías y promociones; botones de agendar visibles para `CLIENTE` o visitante, etiqueta `Solo informativo` para `EMPLEADO` y `ADMIN`. |
| `peluqueria-FrondEnd/cliente/agendar.html` | Agendamiento exclusivo para `CLIENTE` con flujo `Servicio -> Empleado -> Fecha -> Horario` y bloques reales (`GET /api/citas/disponibilidad`); deshabilita y redirige a `EMPLEADO` y `ADMIN`. |
| `peluqueria-FrondEnd/empleado/panel.html` | Panel exclusivo de `EMPLEADO`: resumen de horario y almuerzo, citas recibidas con acciones de estado, calendario mensual de días libres y formulario/historial de solicitudes de cambio de habilidades. |
| `peluqueria-FrondEnd/admin/citas.html` | Consulta global y gestión de estados/eliminación de citas (`ADMIN`). |
| `peluqueria-FrondEnd/admin/empleados.html` | Listado, creación (modal doble: crear cuenta+perfil con `POST /api/usuarios/admin` o vincular usuario existente con `POST /api/empleados`), edición de servicios/horarios/almuerzo/estado y eliminación de empleados (`ADMIN`). |
| `peluqueria-FrondEnd/admin/dias_libres.html` | Registro, consulta y eliminación de días libres (`ADMIN`). |
| `peluqueria-FrondEnd/admin/solicitudes.html` | Bandeja `ADMIN` filtrable para aprobar o rechazar solicitudes de cambio de habilidades con comentario administrativo. |
| `peluqueria-FrondEnd/admin/cuentas.html` | Directorio con contadores por rol, buscador, filtro y modal de creación exclusiva de cuentas `EMPLEADO` y `ADMIN` (`POST /api/usuarios/admin`). |

---

## 9. Entidades y tablas

No hay relaciones JPA con `@ManyToOne` o `@OneToMany`. Las relaciones se representan mediante IDs enteros.

### `usuarios` (`UsuariosEntity`)

- `id` (PK)
- `nombre` (máx. 50)
- `apellido` (máx. 50)
- `identification` (propiedad Java/JSON) -> mapeada a la columna SQL `identificacion` (máx. 20)
- `correo` (máx. 100)
- `user` (máx. 50)
- `password` (máx. 200, excluida de serialización JSON con `@JsonProperty(access = WRITE_ONLY)`)
- `id_roles` (`Integer`, FK lógica a `roles.id`)
- Campos `@Transient` serializados en respuestas: `rolNombre`, `idEmpleado`.

Nota: Los campos `Tipo de Documento` (`#regTipoDoc`) y `Celular` (`#regCelular`) presentes en los formularios de registro (`index.html` y `registro.html`) son solo visuales en HTML y no se envían ni existen en `UsuariosEntity`.

### `roles` (`RolesEntity`)

- `id` (PK)
- `nombre` (único, máx. 50)
- `descripcion` (máx. 100)

Roles base sembrados por `RolesInitializer` (`RolesServices.asegurarRolesBase()`) si `roles` está vacía y validados por `PermisosService` y `UsuariosServices`:

- `1`: `CLIENTE`
- `2`: `EMPLEADO`
- `3`: `ADMIN`

### `empleados` (`EmpleadosEntity`)

- `id` (PK)
- `idUsuario` (`Integer`)
- `especialidades` (máx. 255)
- `telefono` (máx. 20, nullable)
- `horaEntrada` (`LocalTime`, por defecto `08:00`)
- `horaSalida` (`LocalTime`, por defecto `17:00`)
- `horaAlmuerzoInicio` (`LocalTime`, nullable en BD; respaldo `12:00` en lógica y UI si es nulo)
- `horaAlmuerzoFin` (`LocalTime`, nullable en BD; respaldo `13:00` en lógica y UI si es nulo)
- `estado` (máx. 50, por defecto `ACTIVO`; sincronizado con `activo`: `ACTIVO` / `INACTIVO`)
- `activo` (`Boolean`, por defecto `true`)
- Campos `@Transient` enriquecidos en respuestas: `nombreCompleto`, `usuario`, `serviciosIds`, `servicios`.

### `empleado_servicios` (`EmpleadoServiciosEntity`)

Relación entre empleados y los servicios reales de `servicios`:

- `id` (PK)
- `idEmpleado` -> columna `id_empleado`
- `idServicio` -> columna `id_servicio`
- Restricción única sobre `(id_empleado, id_servicio)`.

Al crear o actualizar servicios de un empleado (`serviciosIds`), `EmpleadosServices.sincronizarServiciosDeEmpleado()` actualiza `empleado_servicios` y regenera el resumen `empleados.especialidades` separado por coma (truncado a 255 caracteres).

### `servicios` (`ServiciosEntity`)

- `id` (PK)
- `nombre` (máx. 100)
- `descripcion` (máx. 200)
- `precio` (`Double`, `nullable = false`)
- `precioPromocion` (`Double`, `nullable = false`; sin promoción se almacena igual a `precio`; el frontend detecta oferta si `0 < precioPromocion < precio`)
- `duracionMinutos` (`Integer`, `nullable = false`)
- `categoria` (opcional, máx. 60)
- `estado` (`Boolean`, por defecto `true`)

`GET /api/servicios/estado` usa `findByEstadoTrueOrderByIdAsc()`. Al arrancar la aplicación, `CatalogoServiciosInitializer` ejecuta `ServiciosServices.sincronizarCatalogoOficial()` de forma idempotente: sincroniza los 9 servicios oficiales activos distribuidos en 6 categorías (`Combos`, `Cabello`, `Barba`, `Cejas`, `Faciales`, `Tratamientos`) conservando IDs coincidentes (incluidos alias históricos) y marca registros antiguos o duplicados con `estado = false` sin borrarlos físicamente.

### `citas` (`CitasEntity`)

- `id` (PK)
- `idCliente` (`Integer`)
- `idEmpleado` (`Integer`)
- `idServicio` (`Integer`)
- `fecha` (`LocalDate`)
- `hora` (`LocalTime`)
- `duracionMinutos` (`Integer`, nullable en BD; se congela desde `servicios.duracionMinutos` al crear o editar servicio; respalda citas históricas con la duración actual del servicio o `30` min)
- `estado` (máx. 50, por defecto `PENDIENTE`)
- `observaciones` (máx. 200, nullable)
- Campos `@Transient` enriquecidos: `nombreCliente`, `usuarioCliente`, `nombreEmpleado`, `nombreServicio`.

Estados válidos en `CitasServices`: `PENDIENTE`, `ACEPTADA`, `RECHAZADA`, `EN ATENCION`, `COMPLETADA`, `CANCELADA`. Solo `CANCELADA` y `RECHAZADA` liberan el cupo horario.

### `dias_libres` (`DiasLibresEntity`)

- `id` (PK)
- `idEmpleado` (`Integer`)
- `fecha` (`LocalDate`)
- `motivo` (`String`)
- `estado` (máx. 50, por defecto `APROBADO`; la UI usa `APROBADO`, `PENDIENTE`, `RECHAZADO` y solo `APROBADO` bloquea citas).

### `tokens_recuperacion` (`TokensRecuperacionEntity`)

- `id` (PK)
- `idUsuario` -> columna `id_usuario`
- `codigo` (máx. 10; se generan 6 dígitos)
- `fechaExpiracion` -> columna `fecha_expiracion` (vigencia de 15 minutos)
- `usado` (`Boolean`, por defecto `false`)
- `fechaCreacion` -> columna `fecha_creacion`

### `solicitudes_cambio_empleado` (`SolicitudesCambioEmpleadoEntity`)

- `id` (PK)
- `idEmpleado` -> columna `id_empleado`
- `idUsuario` -> columna `id_usuario`
- `especialidadesActuales` -> columna `especialidades_actuales` (máx. 255)
- `especialidadesPropuestas` -> columna `especialidades_propuestas` (máx. 255)
- `serviciosIdsPropuestosCsv` -> columna `servicios_ids_propuestos` (CSV de IDs, máx. 255)
- `motivo` (máx. 255, nullable)
- `estado` (máx. 30, por defecto `PENDIENTE`; valores `PENDIENTE`, `APROBADA`, `RECHAZADA`)
- `comentarioAdmin` -> columna `comentario_admin` (máx. 255, nullable)
- `fechaSolicitud` -> columna `fecha_solicitud`
- `fechaResolucion` -> columna `fecha_resolucion`
- Campos `@Transient` enriquecidos: `nombreEmpleado`, `usuarioEmpleado`, `serviciosIdsPropuestos` (`List<Integer>`).

---

## 10. API REST

Todas las rutas están bajo `http://localhost:8080` (o vía `/api/...` en el proxy de `server.js` en el puerto `3000`). Las rutas protegidas requieren el encabezado `X-Usuario-Id` validado por `PermisosService` contra MySQL (`401` si falta/es inválido, `403` si el rol o propiedad no corresponde).

| Método | Ruta | Permiso / Uso |
|---|---|---|
| POST | `/api/auth/login` | Público. Valida credenciales (`usuario` por `user` o `correo`) y devuelve sesión visual + datos de empleado si aplica |
| POST | `/api/auth/registro` | Público. Registro forzado a `CLIENTE` (`id_roles = 1`), valida campos y unicidad |
| POST | `/api/auth/recuperar/solicitar` | Público. Envía código temporal de 6 dígitos por Gmail SMTP (15 min) |
| POST | `/api/auth/recuperar/restablecer` | Público. Valida código, actualiza contraseña con PBKDF2-HMAC-SHA256 y marca el token como usado |
| GET | `/api/usuarios` | `ADMIN`. Lista usuarios enriquecidos con `rolNombre` e `idEmpleado` |
| GET | `/api/usuarios/{id}` | `ADMIN` o el mismo usuario (`actorId == id`). Obtiene un usuario |
| GET | `/api/usuarios/findNombres/{nombres}` | `ADMIN`. Busca usuarios por coincidencia en `nombre` |
| POST | `/api/usuarios` | Dual: si el actor en `X-Usuario-Id` es `ADMIN`, crea con el rol indicado; si no, fuerza registro público `CLIENTE` |
| POST | `/api/usuarios/admin` | `ADMIN`. Crea cuenta (`CLIENTE`, `EMPLEADO` o `ADMIN`) y perfil laboral coherente en `empleados` + `empleado_servicios` si es `EMPLEADO` |
| PUT | `/api/usuarios/{id}` | `ADMIN`. Actualiza usuario parcialmente (hashea contraseña solo si se envía una nueva no vacía) |
| DELETE | `/api/usuarios/{id}` | `ADMIN`. Elimina usuario (rechaza `400` si intenta eliminar su propia cuenta activa) |
| GET | `/api/roles` | Sin validación en `PermisosService`. Lista roles |
| GET | `/api/roles/{id}` | Sin validación en `PermisosService`. Obtiene rol |
| POST | `/api/roles` | Sin validación en `PermisosService`. Crea rol |
| PUT | `/api/roles/{id}` | Sin validación en `PermisosService`. Actualiza rol |
| DELETE | `/api/roles/{id}` | Sin validación en `PermisosService`. Elimina rol |
| GET | `/api/servicios` | Público / sin validación en `PermisosService`. Lista todos los servicios |
| GET | `/api/servicios/estado` | Público. Lista servicios activos ordenados por ID ascendente |
| GET | `/api/servicios/{id}` | Público / sin validación en `PermisosService`. Obtiene servicio por ID |
| POST | `/api/servicios` | Sin validación en `PermisosService`. Crea servicio |
| PUT | `/api/servicios/{id}` | Sin validación en `PermisosService`. Actualiza servicio |
| DELETE | `/api/servicios/{id}` | Sin validación en `PermisosService`. Elimina servicio |
| GET | `/api/empleados` | `ADMIN`. Lista todos los empleados enriquecidos con `serviciosIds` y `servicios` |
| GET | `/api/empleados/activos` | Público. Lista empleados activos con sus servicios asignados |
| GET | `/api/empleados/por-servicio/{idServicio}` | Público. Lista empleados activos que ofrecen ese servicio |
| GET | `/api/empleados/{id}/servicios` | Público. Consulta servicios activos asignados a un empleado |
| GET | `/api/empleados/{id}` | `ADMIN` o `EMPLEADO` propietario. Obtiene perfil de empleado por ID |
| GET | `/api/empleados/usuario/{idUsuario}` | `ADMIN` o `EMPLEADO` propietario (`actorId == idUsuario`). Obtiene perfil por ID de usuario |
| POST | `/api/empleados` | `ADMIN`. Crea perfil de empleado exigiendo `serviciosIds` activos; si el usuario tenía rol `CLIENTE`, lo promueve a `EMPLEADO` |
| PUT | `/api/empleados/{id}` | `ADMIN`. Actualiza teléfono, horarios/almuerzo, estado activo y sincroniza `serviciosIds` si se envían |
| DELETE | `/api/empleados/{id}` | `ADMIN`. Elimina relaciones en `empleado_servicios` y el empleado |
| GET | `/api/diaslibres` | `ADMIN`. Lista todos los días libres |
| GET | `/api/diaslibres/empleado/{idEmpleado}` | `ADMIN` o `EMPLEADO` propietario. Lista días libres de un empleado |
| GET | `/api/diaslibres/{id}` | `ADMIN`. Obtiene día libre |
| POST | `/api/diaslibres` | `ADMIN`. Crea día libre |
| PUT | `/api/diaslibres/{id}` | `ADMIN`. Actualiza día libre |
| DELETE | `/api/diaslibres/{id}` | `ADMIN`. Elimina día libre |
| GET | `/api/citas` | `ADMIN`. Lista todas las citas enriquecidas |
| GET | `/api/citas/{id}` | `ADMIN`, `EMPLEADO` asignado o `CLIENTE` propietario |
| GET | `/api/citas/cliente/{idCliente}` | `ADMIN` o `CLIENTE` propietario (`actorId == idCliente`) |
| GET | `/api/citas/empleado/{idEmpleado}` | `ADMIN` o `EMPLEADO` propietario |
| GET | `/api/citas/empleado/{idEmpleado}/fecha/{fecha}` | `ADMIN` o `EMPLEADO` propietario. Agenda del día |
| GET | `/api/citas/disponibilidad?idEmpleado=&fecha=&idServicio=` | Público. Devuelve disponibilidad real (Mañana/Tarde) según jornada, almuerzo, días libres, citas activas y `America/Bogota` |
| GET | `/api/citas/pendientes/contador?idEmpleado={id}` | Con `idEmpleado`: `ADMIN` o `EMPLEADO` propietario; sin parámetro: `ADMIN` |
| POST | `/api/citas` | `CLIENTE` exclusivamente. Fuerza `idCliente = actor.id`, valida disponibilidad sincronizada, congela `duracionMinutos` y devuelve `201` |
| PUT | `/api/citas/{id}` | `ADMIN`. Actualiza cita validando disponibilidad (excluyendo su propio `id`) si su estado ocupa cupo |
| PUT | `/api/citas/{id}/estado/{nuevoEstado}` | `ADMIN` o `EMPLEADO` asignado a la cita. Cambia estado validando `ESTADOS_VALIDOS` |
| DELETE | `/api/citas/{id}` | `ADMIN`. Elimina cita |
| POST | `/api/solicitudes-empleado` | `EMPLEADO`. Crea solicitud `PENDIENTE` (recibe `serviciosIdsPropuestos` y `motivo`) sin modificar `empleados` |
| GET | `/api/solicitudes-empleado/mias` | `EMPLEADO`. Lista solicitudes propias ordenadas por fecha descendente |
| GET | `/api/solicitudes-empleado` | `ADMIN`. Lista todas o filtradas por `?estado=` |
| GET | `/api/solicitudes-empleado/pendientes/contador` | `ADMIN`. Cuenta solicitudes en estado `PENDIENTE` |
| PUT | `/api/solicitudes-empleado/{id}/resolver` | `ADMIN`. Aprueba o rechaza (`estado`, `comentarioAdmin`) y sincroniza `empleado_servicios` si aprueba |

Los prefijos `/citas`, `/diaslibres` y `/roles` también están mapeados en sus controladores como rutas legacy, aunque el frontend usa `/api/...`.

---

## 11. Reglas de autenticación, usuarios y recuperación

### Login (`AuthController.login`)

- Recibe `{ usuario, password }`.
- Busca por `user` o `correo` (insensible a mayúsculas/minúsculas).
- Rechaza credenciales incompletas con `400`.
- Rechaza credenciales incorrectas con `401`.
- Devuelve `idUsuario`, `usuario`, `nombreCompleto`, `idRol`, `rol`; si existe perfil en `empleados`, añade `idEmpleado`, `especialidad`, `horaEntrada` y `horaSalida`.

### Registro y validación de usuarios (`UsuariosServices`)

- Exige `nombre`, `apellido`, `identification`, `correo`, `user`.
- `user` debe tener mínimo 3 caracteres y no contener espacios; `correo` debe contener `@` y `.`.
- `password` debe tener al menos 4 caracteres en creación o al cambiarla.
- Valida unicidad insensible a mayúsculas en `user` y `correo` (`409 Conflict` si ya existen).
- `registrarClientePublico()` fuerza siempre `id_roles = 1` (`CLIENTE`).

### Contraseñas (`PasswordService`)

- Las nuevas contraseñas se guardan con PBKDF2-HMAC-SHA256 (`120.000` iteraciones, salt de 16 bytes, clave de 256 bits, comparación en tiempo constante con `MessageDigest.isEqual`).
- Formato almacenado: `pbkdf2_sha256$iteraciones$salt$hash`.
- Las contraseñas antiguas en texto plano todavía pueden verificarse y se migran automáticamente a hash al iniciar sesión.

### Recuperación de contraseña (`RecuperacionPasswordService`)

- `solicitarRecuperacion` acepta `identificador`, `correo` o `usuario`. Si faltan `MAIL_USERNAME` o `MAIL_PASSWORD` responde `503 Service Unavailable`. Invalida tokens previos no usados del usuario, genera un código numérico de 6 dígitos con vigencia de 15 minutos, lo envía por Gmail SMTP y responde con el correo enmascarado.
- `restablecerPassword` valida usuario/correo, código no usado y no expirado (si expiró lo marca usado), exige contraseña mínima de 4 caracteres, actualiza la clave hasheada y marca el token como usado.

### Autorización y errores (`PermisosService` + `GlobalExceptionHandler`)

- No existe Spring Security, JWT ni cookies de servidor. El backend valida permisos reales contra MySQL en `PermisosService` leyendo `X-Usuario-Id`.
- `GlobalExceptionHandler` captura `ApiException` y responde con su `HttpStatus` y cuerpo `{ "mensaje": "..." }`.

---

## 12. Reglas de citas y disponibilidad

El agendamiento de citas (`POST /api/citas`, `cliente/agendar.html`, sección de agendamiento en `index.html` y botones de reserva en `cliente/catalogo.html`) es **exclusivo del rol `CLIENTE` (`id_roles = 1`)**:

- En el frontend, cuando la sesión activa es `EMPLEADO` o `ADMIN`, se ocultan los enlaces, tarjetas y botones de agendar/reservar y `cliente/agendar.html` deshabilita el formulario y redirige al panel correspondiente.
- En el backend, `CitasController.save()` valida vía `PermisosService.requerirClienteParaAgendar(actorId)` que el actor tenga rol `CLIENTE` (si no, `403 Forbidden` con `{ "mensaje": "Solo los clientes pueden agendar citas." }`, o `401 Unauthorized` si falta/es inválido `X-Usuario-Id`) y sobrescribe `entity.setIdCliente(clienteActor.getId())`.

`CitasServices.obtenerDisponibilidad()` (consulta `GET /api/citas/disponibilidad`) y `CitasServices.validarDisponibilidadPeluquero()` (usando reloj `America/Bogota` y rejilla de 15 minutos) exigen cliente (al guardar/editar), empleado, servicio, fecha y hora, y validan:

- El cliente existe (en creación/actualización).
- El servicio existe y está activo (`estado = true`).
- El empleado existe y está activo (`activo = true`).
- El empleado ofrece el servicio seleccionado en `empleado_servicios` (si no, responde `409 Conflict` con `{ "mensaje": "El empleado seleccionado no ofrece este servicio." }`).
- La fecha no es pasada y, si es hoy (`America/Bogota`), la hora es estrictamente posterior a la hora actual.
- La fecha no coincide con un día libre con estado `APROBADO` en `dias_libres`.
- El rango `[inicio, inicio + duracionMinutos)` cae completo dentro de `[horaEntrada, horaSalida]` (`fin <= horaSalida`).
- El rango no se cruza con la franja de almuerzo `[horaAlmuerzoInicio, horaAlmuerzoFin)` (respaldo automático `12:00`–`13:00` si es nula).
- No existe solapamiento parcial o total con otra cita activa del mismo empleado en esa fecha cuyo estado no sea `CANCELADA` ni `RECHAZADA` (excluyendo la propia cita al actualizar vía `PUT /api/citas/{id}`).

Estructura de respuesta `200 OK` de `GET /api/citas/disponibilidad`:

- `idEmpleado`, `fecha`, `idServicio`, `disponible` (`boolean`), `motivo` (`String|null`), `duracionMinutos`, `nombreServicio`, `horaEntrada`, `horaSalida`, `horaAlmuerzoInicio`, `horaAlmuerzoFin` y `bloques` (lista de objetos `{ horaInicio, horaFin, etiqueta, periodo }` con `periodo` en `MANANA` o `TARDE`).

En el frontend (`cliente/agendar.html` y formulario rápido en `index.html`), el flujo de agendamiento es guiado **Servicio -> Empleado -> Fecha -> Horario**: el selector de empleado se filtra vía `GET /api/empleados/por-servicio/{idServicio}` y al elegir empleado y fecha se consultan los bloques libres desde `GET /api/citas/disponibilidad`.

Si falla la validación en `POST` o `PUT`, el backend devuelve `409 Conflict` con `{ "mensaje": "..." }`. Si pasa, `crearCitaValidada()` (método `synchronized` contra reservas simultáneas) congela `duracionMinutos` en `citas` y devuelve `201 Created`.

La cobertura unitaria del motor horario se encuentra en `CitasDisponibilidadServiceTest`.

---

## 13. CORS

`corsConfig.java` permite:

- Todos los orígenes mediante `allowedOriginPatterns("*")`.
- `GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`, `PATCH`.
- Todos los encabezados.

Esto permite la comunicación local sin proxy, pero no debe considerarse una política de seguridad adecuada para producción.

---

## 14. Limitaciones conocidas

- No hay Spring Security ni JWT; los permisos se validan en backend vía `PermisosService` leyendo `X-Usuario-Id` contra MySQL, por lo que una petición HTTP directa podría suplantar ese ID si no hay autenticación criptográfica de sesión.
- `RolesController` y `ServiciosController` no invocan `PermisosService`; sus endpoints de escritura no exigen rol `ADMIN` actualmente.
- No hay migraciones de base de datos con Flyway o Liquibase (se usa `spring.jpa.hibernate.ddl-auto=update`, `RolesInitializer` y `CatalogoServiciosInitializer`).
- No hay relaciones JPA ni claves foráneas declaradas en BD.
- La protección ante reservas dobles simultáneas en `POST`/`PUT /api/citas` se realiza mediante sincronización en servicio (`synchronized`) dentro de una instancia única del backend (sin bloqueo pesimista distribuido en BD).
- No hay una suite HTTP automatizada de integración end-to-end. Existen 5 suites unitarias JUnit/Mockito (`CitasDisponibilidadServiceTest`, `RecuperacionPasswordServiceTest`, `ServiciosServicesTest`, `SolicitudesAndCitasTest`, `UsuariosServicesTest`) y la prueba de arranque `PeluqueriaAdsoApplicationTests` (que depende de MySQL local activo).
- Algunos elementos de UI en frontend son únicamente visuales: `#formContacto` en `index.html` y los campos `Tipo de Documento` y `Celular` en los formularios de registro.
- La recuperación de contraseña por Gmail SMTP requiere definir las variables de entorno `MAIL_USERNAME` y `MAIL_PASSWORD`.
- El frontend carga Bootstrap Icons `1.11.3` desde jsDelivr CDN y un mapa de Google Maps vía `<iframe>`, por lo que esos elementos requieren conexión a internet.
- No hay paginación ni filtros avanzados en backend para citas.
- El CORS actual permite todos los orígenes.
- El acceso desde LAN o túnel depende de `server.js` y de que el backend siga respondiendo en el puerto `8080`.
- Cloudflare se usa en `INICIAR-PUBLICO.bat` como túnel opcional hacia el frontend local.
- Las rutas y nombres de clases conservan identificadores históricos, por ejemplo `usuariosController`, `DiasLibreRepository`, `corsConfig`, `validarDisponibilidadPeluquero`, `CambiarEstado` y la propiedad `identification`.
- Los archivos HTML contienen scripts internos además de los archivos en `JavaScript/`.

---

## 15. Flujo de trabajo para modificar

1. Identifica la capa responsable.
2. Revisa `git status --short` y el diff antes de editar.
3. Lee el HTML, JavaScript, controlador, servicio y entidad relacionados.
4. Si cambia una ruta o payload, actualiza en conjunto:
   - `api.js`
   - el controlador
   - el servicio si cambia una regla
   - la entidad si cambia un campo
   - la vista que consume el dato
5. Conserva el nombre `peluqueria-FrondEnd` y las grafías históricas existentes.
6. Usa cambios pequeños y completos.
7. No recrees ni formatees imágenes y librerías existentes.
8. No cambies puertos sin actualizar `server.js`, `api.js`, `application.properties` y `INICIAR-PROYECTO.bat`.
9. Valida primero la pieza más cercana al cambio:
   - Frontend: abrir en navegador y revisar Network/Console.
   - Backend: `mvnw.cmd test` (o suites unitarias con `-Dtest=...` si no hay MySQL) o el endpoint con `curl`.
10. Reporta archivos cambiados, comportamiento anterior, comportamiento nuevo, validación y riesgos.

---

## 16. Diagnóstico rápido

| Síntoma | Revisar primero |
|---|---|
| `3000` no carga | `server.js`, Node.js, `INICIAR-PROYECTO.bat` |
| `8080` no responde | Maven, Java 25, `application.properties`, MySQL |
| `/api/*` devuelve `502` | `server.js`, `BACKEND_HOST`, `BACKEND_PORT`, estado de Spring Boot |
| Acceso público no funciona | `INICIAR-PUBLICO.bat`, `cloudflared` en el `PATH`, túnel de Cloudflare |
| Otro PC no carga la aplicación | Firewall de Windows, IP LAN mostrada por `server.js`, puerto `3000` |
| Error de base de datos | Variables `DB_*`, MySQL/XAMPP, puerto 3306 y nombre `peluqueria_adso` |
| `401` o `403` en API | Encabezado `X-Usuario-Id` en `api.js`, `localStorage.usuarioActivo`, `PermisosService` |
| `503` al recuperar contraseña | Variables de entorno `MAIL_USERNAME` y `MAIL_PASSWORD` (Contraseña de Aplicación Google) |
| Falla `mvnw.cmd test` al arrancar contexto | `PeluqueriaAdsoApplicationTests` requiere MySQL activo con `peluqueria_adso`; probar suites unitarias con `-Dtest=...` |
| Frontend no consulta backend | `peluqueria-FrondEnd/JavaScript/api.js` |
| Login falla | `auth.js`, `AuthController`, `UsuariosRepository`, `PasswordService` |
| Usuario no puede agendar | Rol `CLIENTE`, `PermisosService`, `CitasServices`, `empleado_servicios`, día libre, almuerzo y horario ocupado |
| Página admin o empleado redirige | `usuarioActivo` y rol en `localStorage`, `admin.js`, `empleado.js` |
| Cita no se guarda | `CitasController`, `CitasServices`, `CitasEntity` y `CitasRepository` |
| Servicio no aparece activo | campo `estado=true` en `servicios` y `CatalogoServiciosInitializer` |
| Empleado no aparece | campo `activo=true` en `empleados` y vínculos en `empleado_servicios` |

---

## 17. Instrucciones obligatorias para el agente

1. Lee los archivos reales antes de cambiar o afirmar comportamiento.
2. Distingue entre código implementado, solo visual e incompleto.
3. No inventes endpoints, campos, tablas, relaciones, roles o seguridad.
4. Respeta nombres históricos y estructura existente.
5. No expongas contraseñas ni datos sensibles en logs o respuestas nuevas.
6. No añadas seguridad mediante solamente JavaScript.
7. No uses librerías o reestructuraciones no solicitadas.
8. Prefiere cambios quirúrgicos y compatibles.
9. Conserva el español en código o documentación salvo que se solicite otro idioma.
10. Antes de finalizar, verifica el resultado y describe cualquier limitación.
