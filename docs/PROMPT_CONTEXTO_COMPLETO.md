# PROMPT DE CONTEXTO COMPLETO - URBAN LOOK / PELUQUERIA ADSO

> Documento de contexto para agentes de IA que deben analizar, modificar o explicar este repositorio.
> Fecha de actualización: 2026-12-06.
> Fuente principal: estado real del directorio y del código actual.

---

## 1. Identidad del proyecto

Urban Look es una aplicación web académica ADSO para administrar una peluquería o barbería. Permite:

- Mostrar servicios y profesionales.
- Registrar usuarios clientes.
- Iniciar sesión con usuario o correo.
- Agendar citas.
- Consultar citas por cliente o empleado.
- Administrar citas, empleados y días libres.
- Consultar roles y servicios.
- Distinguir visualmente entre perfiles `CLIENTE`, `EMPLEADO` y `ADMIN`.

El proyecto tiene tres piezas independientes:

1. **Frontend estático**: HTML, CSS, JavaScript vanilla, Bootstrap local y jQuery local.
2. **Servidor frontend Node.js**: `server.js`, puerto `3000`.
3. **API backend Spring Boot**: Java, Spring MVC, Spring Data JPA, MySQL, puerto `8080`.

No es una aplicación monolítica ni una SPA: cada vista es una página HTML y algunos archivos JavaScript contienen lógica por página.

---

## 2. Información verificada del repositorio

- Ruta: `C:\Users\Usuario\Desktop\peluqueria adso`
- Repositorio: `DuwanParraL/Proyecto_ADSO_Peluqueria`
- Remoto: `origin`
- Rama: `main`
- HEAD actual al actualizar: `732745cb0ddee74fddf518d7dad5a6068d9da34f`
- Mensaje del HEAD: `actualizacion y optimizacion`
- Autor: Duwan Parra
- Fecha: 2026-11-20

Estado local observado al actualizar:

- Modificados: `docs/PROMPT_CONTEXTO_COMPLETO.md`, `peluqueria-FrondEnd/JavaScript/api.js`, `peluqueria-backend/src/main/resources/application.properties`, `server.js`.
- Eliminado: `iniciar-backend.bat`.
- Nuevos sin confirmar en Git: `INICIAR-PROYECTO.bat`, `INICIAR-PUBLICO.bat`, `docs/TUTORIAL_Y_CONTEXTO.md`.

Cambios recientes que deben considerarse vigentes:

- El backend escucha en todas las interfaces por `server.address=0.0.0.0`.
- `server.js` ahora sirve el frontend y hace proxy de todas las rutas `/api/*` hacia el backend.
- `api.js` usa el origen actual cuando la aplicación corre en el puerto `3000` o bajo HTTPS, permitiendo túneles públicos y acceso desde la red local.
- Se añadió `INICIAR-PROYECTO.bat` para levantar backend y frontend con comprobaciones de disponibilidad.
- Se añadió `INICIAR-PUBLICO.bat` para iniciar primero el proyecto y luego exponer el frontend con Cloudflare Tunnel.
- Ya no se debe usar `iniciar-backend.bat`; el repositorio no contiene ese archivo.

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
    │   └── test/java/
    ├── database/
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

El archivo abre dos procesos:

- Backend con `peluqueria-backend\mvnw.cmd spring-boot:run`
- Frontend con `node server.js`

También espera hasta 30 segundos a que ambos servicios respondan, muestra la IP LAN detectada y abre `http://localhost:3000` cuando el frontend queda listo.

### Inicio público con Cloudflare

Ejecuta desde la raíz:

```bat
INICIAR-PUBLICO.bat
```

El archivo llama primero a `INICIAR-PROYECTO.bat` y después abre un túnel con:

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

### Backend desde Maven

```bat
cd peluqueria-backend
mvnw.cmd spring-boot:run
```

Pruebas Maven:

```bat
cd peluqueria-backend
mvnw.cmd test
```

### Frontend directo sin Node

`index.html` en la raíz redirige a `peluqueria-FrondEnd/index.html`, pero las llamadas al backend siguen apuntando a `localhost:8080`.
Esta modalidad no usa el proxy de `server.js`.

---

## 5. Arquitectura y flujo

```text
Navegador
  -> server.js (:3000)
  -> HTML/CSS/JS estáticos en peluqueria-FrondEnd
  -> fetch() a /api/... en el mismo origen
  -> proxy HTTP de server.js
  -> backend Spring Boot (127.0.0.1:8080)
  -> @RestController
  -> @Service
  -> JpaRepository
  -> entidades JPA
  -> MySQL peluqueria_adso
```

### Backend

Paquete base:

```text
com.sena.adso.peluqueria.adso
├── PeluqueriaAdsoApplication
├── configuracion
│   └── corsConfig
├── controladores
├── servicios
├── repositorios
└── entidades
```

Tecnología definida en `pom.xml`:

- Spring Boot `4.1.1`
- Java `25`
- Empaquetado `war`
- Spring Boot Web MVC
- Spring Data JPA
- Spring Boot Mail (`spring-boot-starter-mail`)
- MySQL Connector/J
- Actuator
- DevTools
- Dependencias de pruebas Spring Boot

### Configuración

`application.properties` contiene:

- Aplicación: `peluqueria-adso`
- Dirección de enlace: `0.0.0.0`
- Puerto backend: `8080`
- URL MySQL por defecto: `jdbc:mysql://localhost:3306/peluqueria_adso?useSSL=false&serverTimezone=UTC`
- Usuario por defecto: `root`
- Contraseña por defecto: vacía
- `spring.jpa.hibernate.ddl-auto=update`
- `spring.jpa.show-sql=true`
- `spring.jpa.open-in-view=false`

Puede sobrescribirse con variables de entorno:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `MAIL_USERNAME` (correo Gmail para envío SMTP en recuperación de clave)
- `MAIL_PASSWORD` (Contraseña de Aplicación de Google para SMTP)

Las entidades JPA crean o actualizan las tablas automáticamente. No hay Flyway, Liquibase ni scripts SQL verificables en el directorio actual.

---

## 6. Servidor frontend

`server.js` usa el módulo HTTP nativo de Node. No usa Express.

- Puerto: `3000`
- Directorio base: `peluqueria-FrondEnd`
- `/` se convierte en `/index.html`
- Las rutas `/api`, `/api/*` y `/api?...` se reenvían al backend.
- Backend destino configurable con `BACKEND_HOST` y `BACKEND_PORT`.
- Host por defecto del proxy: `127.0.0.1:8080`.
- Puerto configurable con `PORT`.
- Incluye detección de IP LAN para mostrar este PC y acceso desde otros dispositivos.
- Proporciona `node server.js --print-ip` para imprimir solamente la IP seleccionada.
- Detecta archivos mediante `fs.stat`
- Devuelve `404` si la ruta no existe
- Devuelve `403` para intentos de salida del directorio frontend.
- Reconoce MIME para HTML, CSS, JS, JSON, imágenes, iconos y fuentes.
- Devuelve `502` si no puede comunicarse con el backend.
- Escucha en `0.0.0.0` para permitir acceso por la red local

`server.js` no autentica ni accede directamente a MySQL; actúa como servidor estático y proxy HTTP.

---

## 7. JavaScript del frontend

### `api.js`

Es la capa central de consumo REST.

- Expone `window.UrbanLookAPI`.
- Cuando se carga desde `server.js` en el puerto `3000` o desde un origen HTTPS, `BASE_URL` usa el origen actual y las llamadas pasan por `/api`.
- En otros servidores locales, usa `http://<host>:8080`.
- Al abrir el frontend mediante `file://`, usa `http://localhost:8080`.
- Todas las peticiones tienen un timeout de 10 segundos.
- Usa `fetch`, `AbortController`, JSON y manejo básico de errores.
- Una respuesta HTTP vacía devuelve `null`.
- Los errores extraen `mensaje` o `error` cuando existan.

Métodos principales:

- Usuarios: registrar, listar, buscar, obtener, actualizar y eliminar.
- Servicios: listar, obtener activos, obtener, crear, actualizar y eliminar.
- Citas: listar, consultar disponibilidad real (`GET /api/citas/disponibilidad`), obtener fecha local actual, filtrar por cliente o empleado, filtrar agenda por fecha, contar pendientes, crear, cambiar estado y eliminar.
- Empleados: listar, obtener activos, obtener por ID o usuario, crear, actualizar y eliminar.
- Días libres: listar, crear, actualizar y eliminar.
- Roles: listar.
- Login: `POST /api/auth/login`.

- `api.js` también expone:
  - `window.UrbanLookServiciosUI` para búsqueda sin tildes/mayúsculas, cálculo automático de promociones (`% OFF`) y renderizado del selector agrupado por categoría con buscador, `Seleccionar todos`, `Limpiar` y contador para formularios de empleados.
  - `window.UrbanLookHorariosUI` para renderizar bloques horarios seleccionables agrupados en **Mañana** y **Tarde** a partir de `GET /api/citas/disponibilidad`.

### `auth.js`

- Maneja `usuarioActivo` en `localStorage`.
- Lee el formulario modal y el formulario independiente de login.
- Guarda la respuesta del backend.
- Redirige `ADMIN` a `admin/citas.html` y `EMPLEADO` a `empleado/panel.html`.
- Redirige `CLIENTE` al catálogo si usa el login independiente.
- Recarga el inicio si usa el modal.
- `cerrarSesion()` elimina únicamente `usuarioActivo`.

`localStorage` es una sesión visual. No constituye autenticación ni autorización real del backend.

### `main.js`

Controla principalmente la página de inicio:

- Navegación por pestañas.
- Vitrina dinámica desde `GET /api/servicios/estado`, buscador en tiempo real (nombre y descripción), filtros por categoría y promociones.
- Selección de 1 servicio por cita y barra flotante que redirige a `cliente/agendar.html?servicio={id}`.
- Modales.
- Estado visual del backend.
- Registro de cliente desde el inicio.
- Presentación de sesión y enlaces según rol.

- `admin.js`:
  - `verificarPermisosAdmin()` exige estrictamente el rol `ADMIN` (redirige `EMPLEADO` a `empleado/panel.html` y `CLIENTE` a `index.html`).
  - `cargarBadgeSolicitudesAdmin()` actualiza el indicador de solicitudes pendientes en la barra administrativa.

### `empleado.js`

- Controla `empleado/panel.html` exigiendo estrictamente el rol `EMPLEADO`.
- Muestra citas recibidas (con acciones `ACEPTADA` / `RECHAZADA`), horario laboral, calendario mensual de `dias_libres` y solicitudes de cambio de habilidades.

### `cliente.js`

Expone utilidades mínimas de formato COP y consulta visual de la sesión.

---

## 8. Páginas frontend

| Página | Propósito |
|---|---|
| `peluqueria-FrondEnd/index.html` | Inicio público, servicios, empleados dinámicos, historia, reseñas, login modal, registro público (`CLIENTE`), recuperación en 2 pasos y agendamiento exclusivo para `CLIENTE` con horarios dinámicos seleccionables. |
| `peluqueria-FrondEnd/login.html` | Inicio de sesión independiente con usuario o correo y flujo de recuperación en 2 pasos. |
| `peluqueria-FrondEnd/registro.html` | Registro público de usuario (`CLIENTE` forzado). |
| `peluqueria-FrondEnd/cliente/catalogo.html` | Catálogo de servicios activos (botón de agendar visible solo para `CLIENTE` o visitante; solo informativo para `EMPLEADO` y `ADMIN`). |
| `peluqueria-FrondEnd/cliente/agendar.html` | Agendamiento de citas exclusivo para `CLIENTE` con flujo `Servicio -> Empleado -> Fecha -> Horario` y bloques reales (bloquea y redirige a `EMPLEADO` y `ADMIN`). |
| `peluqueria-FrondEnd/empleado/panel.html` | Panel exclusivo de `EMPLEADO`: citas recibidas, horario laboral + almuerzo, calendario mensual de días libres y solicitud de cambio de habilidades. |
| `peluqueria-FrondEnd/admin/citas.html` | Gestión y consulta global de citas (`ADMIN`). |
| `peluqueria-FrondEnd/admin/empleados.html` | Gestión de empleados (`ADMIN`). |
| `peluqueria-FrondEnd/admin/dias_libres.html` | Gestión de días libres (`ADMIN`). |
| `peluqueria-FrondEnd/admin/solicitudes.html` | Bandeja `ADMIN` para aprobar o rechazar cambios de habilidades propuestos por empleados. |
| `peluqueria-FrondEnd/admin/cuentas.html` | Directorio de cuentas creadas y creación exclusiva de cuentas `EMPLEADO` y `ADMIN`. |

---

## 9. Entidades y tablas

No hay relaciones JPA con `@ManyToOne` o `@OneToMany`. Las relaciones se representan mediante IDs enteros.

### `usuarios`

- `id`
- `nombre`
- `apellido`
- `identificacion`
- `correo`
- `user`
- `password`
- `id_roles`

`password` está excluido de la serialización JSON con `@JsonProperty(access = WRITE_ONLY)`.

### `roles`

- `id`
- `nombre`, único
- `descripcion`

Roles esperados por el frontend:

- `1`: `CLIENTE`
- `2`: `EMPLEADO`
- `3`: `ADMIN`

No debe asumirse que estos nombres o IDs estén validados automáticamente por el backend.

### `empleados`

- `id`
- `idUsuario`
- `especialidades`
- `telefono`
- `horaEntrada`
- `horaSalida`
- `horaAlmuerzoInicio` (nullable en BD; respaldo `12:00` en lógica y UI si es nulo)
- `horaAlmuerzoFin` (nullable en BD; respaldo `13:00` en lógica y UI si es nulo)
- `estado`
- `activo`

Valores por defecto:

- Hora entrada: `08:00`
- Hora salida: `17:00`
- Almuerzo respaldo: `12:00` a `13:00` (validado dentro de la jornada laboral en `EmpleadosServices` y `UsuariosServices`)
- Estado: `ACTIVO`
- Activo: `true`

### `empleado_servicios`

Relación entre empleados y los servicios reales de `servicios`:

- `id`
- `id_empleado` (`idEmpleado`)
- `id_servicio` (`idServicio`)
- Restricción única sobre `(id_empleado, id_servicio)`

Al guardar o actualizar los servicios de un empleado (`serviciosIds`), `EmpleadosServices.sincronizarServiciosDeEmpleado()` actualiza tanto `empleado_servicios` como el resumen `empleados.especialidades` separado por coma.

### `servicios`

- `id`
- `nombre`
- `descripcion`
- `precio`
- `precioPromocion`
- `duracionMinutos`
- `categoria` (opcional, máx. 60 caracteres; agrupada en vitrina y selectores)
- `estado`

El endpoint `/api/servicios/estado` usa `findByEstadoTrueOrderByIdAsc()`. Al arrancar la aplicación, `CatalogoServiciosInitializer` ejecuta `ServiciosServices.sincronizarCatalogoOficial()` de forma idempotente: sincroniza los 9 servicios oficiales activos conservando sus IDs y marca registros antiguos/duplicados fuera del catálogo con `estado = false` sin borrarlos físicamente.

### `citas`

- `id`
- `idCliente`
- `idEmpleado`
- `idServicio`
- `fecha`
- `hora`
- `duracionMinutos` (nullable en BD; se congela desde `servicios.duracionMinutos` al crear la cita y respalda citas históricas con la duración actual del servicio o `30` min)
- `estado`, por defecto `PENDIENTE`
- `observaciones`

Estados encontrados en el código:

- `PENDIENTE`
- `ACEPTADA`
- `RECHAZADA`
- `COMPLETADA`
- `EN ATENCION`
- `CANCELADA`

### `dias_libres`

- `id`
- `idEmpleado`
- `fecha`
- `motivo`
- `estado`, por defecto `APROBADO`

### `tokens_recuperacion`

- `id`
- `id_usuario`
- `codigo` (6 dígitos)
- `fecha_expiracion` (15 minutos)
- `usado` (`boolean`)
- `fecha_creacion`

### `solicitudes_cambio_empleado`

- `id`
- `id_empleado`
- `id_usuario`
- `especialidades_actuales`
- `especialidades_propuestas`
- `servicios_ids_propuestos` (CSV de IDs de servicios propuestos)
- `motivo`
- `estado` (`PENDIENTE`, `APROBADA`, `RECHAZADA`)
- `comentario_admin`
- `fecha_solicitud`
- `fecha_resolucion`

---

## 10. API REST

Todas las rutas están bajo `http://localhost:8080`.

| Método | Ruta | Uso |
|---|---|---|
| POST | `/api/auth/login` | Validar credenciales (`user` o `correo`) y devolver sesión visual |
| POST | `/api/auth/registro` | Registro público forzado a `CLIENTE` (`id_roles = 1`), valida unicidad |
| POST | `/api/auth/recuperar/solicitar` | Envía código temporal de 6 dígitos por Gmail SMTP (15 min) |
| POST | `/api/auth/recuperar/restablecer` | Valida código y actualiza contraseña con PBKDF2-HMAC-SHA256 |
| GET | `/api/usuarios` | Listar usuarios con rol enriquecido (requiere `ADMIN`) |
| POST | `/api/usuarios/admin` | Crear cuentas `EMPLEADO` o `ADMIN` (y perfil empleado coherente) |
| GET | `/api/diaslibres/empleado/{idEmpleado}` | Días libres de un empleado (`ADMIN` o empleado propietario) |
| POST | `/api/solicitudes-empleado` | Crear solicitud pendiente de cambio de habilidades (`EMPLEADO`) |
| GET | `/api/solicitudes-empleado/mias` | Listar solicitudes propias (`EMPLEADO`) |
| GET | `/api/solicitudes-empleado` | Listar todas o por estado (`ADMIN`) |
| GET | `/api/solicitudes-empleado/pendientes/contador` | Contar solicitudes pendientes (`ADMIN`) |
| PUT | `/api/solicitudes-empleado/{id}/resolver` | Aprobar o rechazar solicitud y actualizar empleado si aprueba (`ADMIN`) |
| GET | `/api/usuarios/{id}` | Obtener usuario |
| GET | `/api/usuarios/findNombres/{nombres}` | Buscar por nombre |
| POST | `/api/usuarios` | Crear usuario |
| PUT | `/api/usuarios/{id}` | Actualizar usuario parcialmente |
| DELETE | `/api/usuarios/{id}` | Eliminar usuario |
| GET | `/api/roles` | Listar roles |
| GET | `/api/roles/{id}` | Obtener rol |
| POST | `/api/roles` | Crear rol |
| PUT | `/api/roles/{id}` | Actualizar rol |
| DELETE | `/api/roles/{id}` | Eliminar rol |
| GET | `/api/servicios` | Listar servicios |
| GET | `/api/servicios/estado` | Listar servicios activos |
| GET | `/api/servicios/{id}` | Obtener servicio |
| POST | `/api/servicios` | Crear servicio |
| PUT | `/api/servicios/{id}` | Actualizar servicio |
| DELETE | `/api/servicios/{id}` | Eliminar servicio |
| GET | `/api/empleados` | Listar empleados con `serviciosIds` y `servicios` (`ADMIN`) |
| GET | `/api/empleados/activos` | Listar empleados activos con sus servicios asignados |
| GET | `/api/empleados/por-servicio/{idServicio}` | Listar empleados activos que realizan un servicio específico |
| GET | `/api/empleados/{id}/servicios` | Consultar servicios reales asignados a un empleado |
| GET | `/api/empleados/{id}` | Obtener empleado por ID |
| GET | `/api/empleados/usuario/{idUsuario}` | Obtener empleado por usuario |
| POST | `/api/empleados` | Crear empleado exigiendo `serviciosIds` válidos (`ADMIN`) |
| PUT | `/api/empleados/{id}` | Actualizar empleado y sincronizar `serviciosIds` si se envían (`ADMIN`) |
| DELETE | `/api/empleados/{id}` | Eliminar empleado y sus relaciones en `empleado_servicios` (`ADMIN`) |
| GET | `/api/diaslibres` | Listar días libres |
| GET | `/api/diaslibres/{id}` | Obtener día libre |
| POST | `/api/diaslibres` | Crear día libre |
| PUT | `/api/diaslibres/{id}` | Actualizar día libre |
| DELETE | `/api/diaslibres/{id}` | Eliminar día libre |
| GET | `/api/citas` | Listar citas |
| GET | `/api/citas/{id}` | Obtener cita |
| GET | `/api/citas/cliente/{idCliente}` | Citas de un cliente |
| GET | `/api/citas/empleado/{idEmpleado}` | Citas de un empleado |
| GET | `/api/citas/empleado/{idEmpleado}/fecha/{fecha}` | Agenda por fecha |
| GET | `/api/citas/disponibilidad?idEmpleado=&fecha=&idServicio=` | Bloques horarios reales disponibles (Mañana/Tarde) según jornada, almuerzo, citas activas y `America/Bogota` |
| GET | `/api/citas/pendientes/contador?idEmpleado={id}` | Contar pendientes |
| POST | `/api/citas` | Crear cita con validación sincronizada real y congelamiento de `duracionMinutos` (`CLIENTE`) |
| PUT | `/api/citas/{id}` | Actualizar cita aplicando la misma validación de disponibilidad excluyendo su propio `id` (`ADMIN`) |
| PUT | `/api/citas/{id}/estado/{nuevoEstado}` | Cambiar estado |
| DELETE | `/api/citas/{id}` | Eliminar cita |

Los prefijos `/citas`, `/diaslibres` y `/roles` también están mapeados en algunos controladores como rutas legacy, pero el frontend usa principalmente `/api/...`.

---

## 11. Reglas de autenticación

`AuthController.login`:

- Recibe `{ usuario, password }`.
- Busca por `user` o `correo`.
- Rechaza credenciales incompletas con `400`.
- Rechaza credenciales incorrectas con `401`.
- Devuelve `idUsuario`, `usuario`, `nombreCompleto`, `idRol`, `rol` e información opcional del empleado.

Contraseñas:

- Las nuevas contraseñas se guardan con PBKDF2-HMAC-SHA256.
- Formato almacenado: `pbkdf2_sha256$iteraciones$salt$hash`.
- Las contraseñas antiguas en texto plano todavía pueden verificarse.
- Al iniciar sesión con una contraseña plana válida, el backend la reemplaza automáticamente por hash.
- `UsuariosServices.save()` también hashea contraseñas nuevas.
- `UsuariosServices.update()` conserva los campos no enviados y hashea una nueva contraseña.

No existe Spring Security, JWT ni cookies de servidor. El backend valida permisos reales contra MySQL en `PermisosService` leyendo el encabezado `X-Usuario-Id` enviado por `api.js` (lo que protege contra peticiones sin rol válido, aunque sin firma criptográfica de sesión tipo JWT).

---

## 12. Reglas de citas

El agendamiento de citas (`POST /api/citas`, `cliente/agendar.html`, sección de agendamiento en `index.html` y botones de reserva en `cliente/catalogo.html`) es **exclusivo del rol `CLIENTE` (`id_roles = 1`)**:

- En el frontend, cuando la sesión activa es `EMPLEADO` o `ADMIN`, se ocultan los enlaces, tarjetas y botones de agendar/reservar y `cliente/agendar.html` bloquea el formulario y redirige al panel correspondiente.
- En el backend, `CitasController.save()` valida vía `PermisosService.requerirClienteParaAgendar(actorId)` que el usuario autenticado tenga rol `CLIENTE`; si es `EMPLEADO` o `ADMIN`, responde `403 Forbidden` con `{ "mensaje": "Solo los clientes pueden agendar citas." }` (y `401 Unauthorized` si falta o es inválido `X-Usuario-Id`).

Luego `CitasServices.validarDisponibilidadPeluquero()` y `CitasServices.obtenerDisponibilidad()` (usando reloj `America/Bogota` y rejilla de 15 minutos) exigen:

- Cliente.
- Empleado.
- Servicio.
- Fecha.
- Hora.

Y validan (usando terminología unificada **empleado** en todos los mensajes):

- El cliente existe.
- El servicio existe y está activo.
- El empleado existe y está activo.
- El empleado ofrece el servicio seleccionado en `empleado_servicios` (si no, responde `409 Conflict` con `{ "mensaje": "El empleado seleccionado no ofrece este servicio." }`).
- La fecha no es pasada ni la hora ya transcurrió en el día actual (`America/Bogota`).
- La fecha no coincide con un día libre aprobado en `dias_libres`.
- El rango `[inicio, inicio + duracionMinutos)` cae completo dentro de `[horaEntrada, horaSalida]` (`fin <= horaSalida`).
- El rango no se cruza con la franja de almuerzo `[horaAlmuerzoInicio, horaAlmuerzoFin)` (con respaldo automático `12:00`–`13:00` si es nula).
- No existe solapamiento parcial o total con otra cita activa del mismo empleado en esa fecha cuyo estado no sea `CANCELADA` ni `RECHAZADA` (excluyendo la propia cita al actualizar vía `PUT /api/citas/{id}`).

En el frontend (`cliente/agendar.html` y formulario rápido en `index.html`), el flujo de agendamiento es guiado **Servicio -> Empleado -> Fecha -> Horario**: el selector de empleado se filtra vía `GET /api/empleados/por-servicio/{idServicio}` y al elegir empleado y fecha se consultan los bloques libres desde `GET /api/citas/disponibilidad` para mostrarlos como botones seleccionables agrupados en **Mañana** y **Tarde** (con aviso de jornada, almuerzo y duración).

Si falla, el backend devuelve `409 Conflict` con `{ "mensaje": "..." }`.

Si pasa, `crearCitaValidada()` (método `synchronized` contra reservas simultáneas) congela `duracionMinutos` en `citas` y devuelve `201 Created`.

La cobertura unitaria del motor horario se encuentra en `CitasDisponibilidadServiceTest`.

---

## 13. CORS

`corsConfig.java` permite:

- Todos los orígenes mediante patrones.
- `GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`, `PATCH`.
- Todos los encabezados.

Esto permite la comunicación local sin proxy, pero no debe considerarse una política de seguridad adecuada para producción.

---

## 14. Limitaciones conocidas

- No hay Spring Security ni JWT; los permisos se validan en backend vía `PermisosService` leyendo el encabezado `X-Usuario-Id` contra MySQL, por lo que `localStorage` en frontend es manipulable si se suplanta ese ID.
- No hay migraciones de base de datos con Flyway o Liquibase (se usa `spring.jpa.hibernate.ddl-auto=update` y `RolesInitializer` siembra roles base cuando la tabla `roles` está vacía).
- No hay relaciones JPA ni claves foráneas declaradas.
- La protección ante reservas dobles simultáneas en `POST`/`PUT /api/citas` se realiza mediante sincronización en servicio (`synchronized`) dentro de una instancia única del backend (sin bloqueo pesimista distribuido en BD).
- No hay una suite HTTP automatizada de integración end-to-end (existen pruebas unitarias JUnit/Mockito —incluyendo `CitasDisponibilidadServiceTest`— y prueba de arranque `PeluqueriaAdsoApplicationTests`).
- La recuperación de contraseña por Gmail SMTP requiere definir las variables de entorno `MAIL_USERNAME` y `MAIL_PASSWORD`.
- No hay paginación ni filtros avanzados en citas.
- El CORS actual permite todos los orígenes.
- El acceso desde LAN o túnel depende de `server.js` y de que el backend siga respondiendo en el puerto `8080`.
- Cloudflare se usa en `INICIAR-PUBLICO.bat` como túnel opcional hacia el frontend local.
- Las rutas y nombres de clases conservan identificadores históricos, por ejemplo `usuariosController` y `validarDisponibilidadPeluquero`.
- Los archivos HTML pueden contener scripts internos además de JavaScript externo.

---

## 15. Flujo de trabajo para modificar

1. Identifica la capa responsable.
2. Revisa `git status` y el diff antes de editar.
3. Lee el HTML, JavaScript, controlador, servicio y entidad relacionados.
4. Si cambia una ruta o payload, actualiza en conjunto:
   - `api.js`
   - el controlador
   - el servicio si cambia una regla
   - la entidad si cambia un campo
   - la vista que consume el dato
5. Conserva el nombre `peluqueria-FrondEnd`.
6. Usa cambios pequeños y completos.
7. No recrees ni formatees imágenes y librerías existentes.
8. No cambies puertos sin actualizar `server.js`, `api.js`, `application.properties` y el script de inicio.
9. Valida primero la pieza más cercana al cambio:
   - Frontend: abrir en navegador y revisar Network/Console.
   - Backend: `mvnw.cmd test` o el endpoint con `curl`.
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
| Frontend no consulta backend | `peluqueria-FrondEnd/JavaScript/api.js` |
| Login falla | `auth.js`, `AuthController`, `UsuariosRepository`, contraseña |
| Usuario no puede agendar | sesión, fecha, hora, empleado activo, día libre y turno ocupado |
| Página admin redirige | `usuarioActivo` y rol en `localStorage` |
| Cita no se guarda | `CitasController`, `CitasServices`, entidades y repositorio |
| Servicio no aparece activo | campo `estado=true` en `servicios` |
| Empleado no aparece | campo `activo=true` en `empleados` |

---

## 17. Instrucciones obligatorias para el agente

1. Lee los archivos reales antes de cambiar o afirmar comportamiento.
2. Distingue entre código implementado, solo visual y incompleto.
3. No inventes endpoints, campos, tablas, relaciones, roles o seguridad.
4. Respeta nombres históricos y estructura existente.
5. No exposes contraseñas ni datos sensibles en logs o respuestas nuevas.
6. No añadas seguridad mediante solamente JavaScript.
7. No uses librerías o reestructuraciones no solicitadas.
8. Prefiere cambios quirúrgicos y compatibles.
9. Conserva el español en código o documentación salvo que se solicite otro idioma.
10. Antes de finalizar, verifica el resultado y describe cualquier limitación.
