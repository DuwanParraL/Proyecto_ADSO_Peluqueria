# Urban Look - Tutorial completo del proyecto

Este documento explica como esta construido el proyecto, que hace cada parte y a que archivo debes ir cuando aparece un error. Tambien incluye un contexto listo para pegar en otra IA.

## 1. Que hace el proyecto

Urban Look es una aplicacion web para una peluqueria. Tiene dos partes independientes:

- Frontend: HTML, CSS y JavaScript ejecutados por un servidor local creado con Node.js.
- Backend: API REST creada con Spring Boot y Java.
- Base de datos: MySQL.

El navegador pide datos al backend usando `fetch()`. Spring Boot recibe la solicitud, valida o transforma la informacion y usa JPA para consultar o guardar datos en MySQL.

Ejemplo completo de crear una cita:

1. El usuario completa el formulario en `peluqueria-FrondEnd/cliente/agendar.html`.
2. JavaScript llama a `window.UrbanLookAPI.crearCita(...)`.
3. `peluqueria-FrondEnd/JavaScript/api.js` envia un `POST` a `http://localhost:8080/api/citas`.
4. `CitasController` recibe el JSON y llama a `CitasServices`.
5. `CitasServices` comprueba que el cliente, barbero y servicio existan, que el barbero este activo, que no este de dia libre y que el turno este libre.
6. Si todo es valido, `CitasRepository.save(...)` guarda el registro.
7. JPA convierte la entidad Java en una fila de la tabla `citas`.
8. Spring devuelve el registro creado y JavaScript lo presenta al usuario.

## 2. Estructura del proyecto

```text
peluqueria adso/
|-- INICIAR-PROYECTO.bat
|-- server.js
|-- docs/
|-- peluqueria-FrondEnd/
|   |-- index.html
|   |-- login.html
|   |-- registro.html
|   |-- admin/
|   |-- cliente/
|   |-- css/
|   |-- JavaScript/
|   |-- Librerias/
|   `-- img/
`-- peluqueria-backend/
    |-- pom.xml
    |-- mvnw.cmd
    `-- src/main/
        |-- java/com/sena/adso/peluqueria/adso/
        `-- resources/application.properties
```

### Archivos principales

| Archivo o carpeta | Para que sirve |
|---|---|
| `INICIAR-PROYECTO.bat` | Inicia el backend y el frontend, espera sus respuestas y abre `localhost:3000`. |
| `server.js` | Servidor Node.js que entrega los archivos HTML, CSS, JavaScript e imagenes del frontend. |
| `peluqueria-FrondEnd/` | Toda la interfaz que ve el usuario. |
| `peluqueria-backend/pom.xml` | Dependencias y version de Java del proyecto Spring. |
| `application.properties` | Puerto del backend, nombre de la aplicacion y datos de conexion con MySQL. |
| `PeluqueriaAdsoApplication.java` | Clase principal que arranca Spring Boot. |
| `controladores/` | Reciben las solicitudes HTTP y devuelven respuestas. |
| `servicios/` | Contienen las reglas de negocio. |
| `repositorios/` | Comunican Spring con MySQL mediante Spring Data JPA. |
| `entidades/` | Representan las tablas y sus columnas. |
| `configuracion/corsConfig.java` | Autoriza solicitudes del frontend hacia el backend desde otros origenes. |

## 3. Como inicia el proyecto

Ejecuta `INICIAR-PROYECTO.bat`.

El archivo:

1. Comprueba que Node.js este disponible.
2. Comprueba que exista el wrapper Maven `mvnw.cmd`.
3. Abre Spring Boot desde `peluqueria-backend`.
4. Abre el servidor Node desde la raiz del proyecto.
5. Revisa `http://localhost:3000/` y `http://localhost:8080/api/servicios/estado`.
6. Abre el navegador si el frontend responde.

Puertos activos:

- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- MySQL: normalmente `localhost:3306`

### Configurar variables de entorno para correo Gmail (SMTP)

Para que funcione la recuperación de contraseña con envío real de código a Gmail, configura las variables de entorno `MAIL_USERNAME` y `MAIL_PASSWORD` (usando una **Contraseña de Aplicación** de Google de 16 caracteres, disponible cuando activas la verificación en 2 pasos en tu cuenta Google) antes de ejecutar `INICIAR-PROYECTO.bat`.

En PowerShell:

```powershell
$env:MAIL_USERNAME="tucorreo@gmail.com"
$env:MAIL_PASSWORD="abcd efgh ijkl mnop"
.\INICIAR-PROYECTO.bat
```

En Símbolo del sistema (CMD):

```bat
set MAIL_USERNAME=tucorreo@gmail.com
set MAIL_PASSWORD=abcdefghijklmnop
INICIAR-PROYECTO.bat
```

Si estas variables no están definidas, el servidor inicia normalmente pero el endpoint `/api/auth/recuperar/solicitar` responderá de forma controlada indicando que falta configurar SMTP.

Cambiar un puerto requiere actualizar mas de un archivo:

- Frontend Node: `server.js`, constante `PORT`.
- Backend Spring: `application.properties`, propiedad `server.port`.
- Direccion usada por JavaScript: `peluqueria-FrondEnd/JavaScript/api.js`, constante `BASE_URL`.

## 4. Como funciona el frontend

La carpeta `peluqueria-FrondEnd/` contiene las vistas. Los archivos HTML usan clases y estilos de Bootstrap, CSS propio y JavaScript propio.

### Paginas principales

| Pagina | Funcion |
|---|---|
| `index.html` | Inicio, servicios, informacion, login, registro y agendamiento principal. |
| `login.html` | Inicio de sesion independiente. |
| `registro.html` | Creacion de usuarios clientes. |
| `cliente/catalogo.html` | Catalogo de servicios activos obtenido desde la API. |
| `cliente/agendar.html` | Formulario para seleccionar servicio, empleado y fecha/hora. |
| `admin/citas.html` | Consulta y administracion de citas. |
| `admin/empleados.html` | Consulta, creacion y edicion de empleados. |
| `admin/dias_libres.html` | Administracion de dias libres. |

El servidor Node usa `peluqueria-FrondEnd` como carpeta base. Por ejemplo, una solicitud a `/cliente/agendar.html` se convierte en `peluqueria-FrondEnd/cliente/agendar.html`.

## 5. JavaScript: que hace cada archivo

### `peluqueria-FrondEnd/JavaScript/api.js`

Es el centro de consumo de las API REST. Es el primer archivo que debes revisar si una llamada al backend falla.

Contiene:

- `API_CONFIG.BASE_URL`: direccion del backend.
- `API_CONFIG.ENDPOINTS`: rutas de los endpoints.
- `UrbanLookAPI.request(...)`: crea una solicitud HTTP con `fetch`.
- Un tiempo limite de 10 segundos usando `AbortController`.
- Procesamiento de respuestas vacias y respuestas con JSON.
- Conversion de errores HTTP en mensajes legibles.
- Metodos para usuarios, servicios, citas, empleados, dias libres y roles.

Ejemplo simplificado:

```javascript
const url = `${API_CONFIG.BASE_URL}${endpoint}`;
const response = await fetch(url, {
  method: 'GET',
  headers: { 'Content-Type': 'application/json' }
});
```

Para agregar una operacion nueva:

1. Agrega la ruta en `API_CONFIG.ENDPOINTS`.
2. Crea un metodo dentro de `UrbanLookAPI`.
3. Usa el metodo desde la pagina HTML o desde otro JavaScript.
4. Confirma el endpoint equivalente en el controlador Spring.

### `peluqueria-FrondEnd/JavaScript/auth.js`

Controla inicio y cierre de sesion en el navegador.

Hace:

- Leer o guardar `usuarioActivo` en `localStorage`.
- Enviar usuario y contraseña a `/api/auth/login`.
- Guardar la respuesta del backend en `localStorage`.
- Redirigir segun el rol recibido: `ADMIN` o `EMPLEADO` al panel; `CLIENTE` al catalogo.
- Mostrar errores y estados de carga en los formularios.

Importante: `localStorage` solo controla la experiencia visual del frontend. No protege por si solo los endpoints del backend. Para seguridad real se necesita un token o sesion servidor.

### `peluqueria-FrondEnd/JavaScript/main.js`

Controla la pagina principal:

- Navegacion por pestañas.
- Filtro de servicios.
- Seleccion de servicios.
- Barra flotante con cantidad y total.
- Subpestañas de historia y reseñas.
- Apertura y cierre de modales.
- Estado visual del backend.
- Registro de usuario desde formularios incrustados.

Si falla el comportamiento visual del inicio, revisa primero `main.js`. Si falla la consulta al servidor, revisa `api.js` y despues el controlador Java correspondiente.

### `peluqueria-FrondEnd/JavaScript/admin.js`

Contiene utilidades del panel administrativo:

- Verifica que exista una sesion.
- Verifica que el rol sea `ADMIN` o `EMPLEADO`.
- Devuelve una clase visual segun el estado de una cita.

Esta comprobacion es una validacion del frontend. Un usuario podria intentar llamar directamente a los endpoints si el backend no implementara seguridad por roles.

### `peluqueria-FrondEnd/JavaScript/cliente.js`

Contiene funciones basicas del modulo cliente y recupera la sesion usando `auth.js`.

## 6. Donde esta el consumo de cada API

Todas las llamadas centralizadas pasan por `api.js`. Sin embargo, varias paginas tienen logica adicional dentro de etiquetas `<script>` al final del HTML.

| Necesidad | Archivo principal |
|---|---|
| URL base y endpoints | `peluqueria-FrondEnd/JavaScript/api.js` |
| Inicio de sesion | `auth.js` y `api.js` |
| Servicios del catalogo | `cliente/catalogo.html` |
| Crear cita del cliente | `cliente/agendar.html` |
| Crear cita desde inicio | `index.html` |
| Registro | `registro.html` y `main.js` |
| Citas administrativas | `admin/citas.html` |
| Empleados administrativos | `admin/empleados.html` |
| Dias libres administrativos | `admin/dias_libres.html` |

Para seguir una llamada desde el navegador:

1. Abre las herramientas de desarrollador con `F12`.
2. Selecciona la pestaña `Red` o `Network`.
3. Marca la accion.
4. Busca la solicitud a `localhost:8080`.
5. Revisa el codigo HTTP, `Headers`, `Payload` y `Response`.
6. Busca la ruta en `api.js`.
7. Busca el mismo prefijo `/api/...` en `controladores`.

## 7. Backend Spring Boot

### Punto de entrada

`PeluqueriaAdsoApplication.java` contiene `@SpringBootApplication` y el metodo `main`.

`SpringApplication.run(...)` inicia:

- El servidor web.
- El escaneo de componentes.
- Los controladores.
- Los servicios.
- Los repositorios JPA.
- La conexion con MySQL.

`ServletInitializer.java` permite desplegar la aplicacion como WAR en un contenedor de Jakarta Servlet. No se usa para el arranque normal con el wrapper Maven.

### Configuracion

`application.properties` contiene:

- Puerto `8080`.
- Nombre de la aplicacion.
- URL JDBC de MySQL.
- Usuario y contraseña configurables.
- Uso de JPA.
- `ddl-auto=update`, que permite a Hibernate crear o ajustar tablas al iniciar.

La URL puede venir de variables:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
```

Si no existen, usa los valores predeterminados del archivo. Para cambiar la base de datos, usuario o contraseña sin modificar el codigo, define variables de entorno con esos nombres.

## 8. Arquitectura: Controller, Service y Repository

Las clases siguen una separacion por responsabilidades:

```text
Navegador
   |
   | HTTP / JSON
   v
Controller
   |
   | valida llamada y llama al servicio
   v
Service
   |
   | aplica reglas de negocio
   v
Repository
   |
   | Spring Data JPA
   v
MySQL
```

### Controller

Ubicacion: `peluqueria-backend/src/main/java/.../controladores/`.

Un controlador:

- Usa `@RestController`.
- Define un prefijo con `@RequestMapping`.
- Convierte metodos HTTP en funciones Java.
- Lee JSON con `@RequestBody`.
- Lee partes de la URL con `@PathVariable`.
- Lee parametros como `?idEmpleado=1` con `@RequestParam`.
- Devuelve `ResponseEntity`, listas o entidades.

Ejemplo de operaciones:

- `GET`: consultar.
- `POST`: crear.
- `PUT`: actualizar.
- `DELETE`: eliminar.
- `OPTIONS`: consulta previa CORS.

### Service

Ubicacion: `servicios/`.

Un service contiene logica reutilizable y valida condiciones. Por ejemplo, `CitasServices`:

- Verifica datos obligatorios.
- Comprueba que el cliente exista.
- Comprueba que el servicio exista.
- Comprueba que el empleado exista y este activo.
- Comprueba el horario del empleado.
- Comprueba dias libres aprobados.
- Comprueba turnos ocupados.
- Cambia estados.

Si un error depende de una regla del negocio, el service es el lugar correcto.

### Repository

Ubicacion: `repositorios/`.

Los repositorios extienden `JpaRepository`. Esto proporciona automaticamente metodos como `findAll`, `findById`, `save`, `existsById` y `deleteById`.

Tambien contienen consultas JPQL con `@Query` o derivados por nombre de metodo.

Ejemplo: `CitasRepository.existeTurnoOcupado(...)` cuenta si existe una cita en el mismo barbero, fecha y hora con estado distinto de `CANCELADA`.

## 9. Entidades y tablas

Las entidades representan tablas MySQL.

| Entidad | Tabla | Datos principales |
|---|---|---|
| `UsuariosEntity` | `usuarios` | Nombre, apellido, identificacion, correo, usuario, contraseña y rol. |
| `RolesEntity` | `roles` | Nombre y descripcion. |
| `EmpleadosEntity` | `empleados` | Usuario asociado, especialidad, telefono, horario y estado activo. |
| `ServiciosEntity` | `servicios` | Nombre, descripcion, precio, promocion, duracion y disponibilidad. |
| `CitasEntity` | `citas` | Cliente, empleado, servicio, fecha, hora, estado y observaciones. |
| `DiasLibresEntity` | `dias_libres` | Empleado, fecha, motivo y estado. |

Anotaciones JPA importantes:

- `@Entity`: convierte la clase en entidad persistente.
- `@Table`: indica el nombre real de la tabla.
- `@Id`: identifica la clave primaria.
- `@GeneratedValue`: genera el ID automaticamente.
- `@Column`: configura la columna.
- `nullable=false`: evita valores nulos en la base de datos.
- `length=100`: limita la longitud de texto.

No hay relaciones JPA como `@OneToMany` o `@ManyToOne`. Varias entidades usan IDs simples, por ejemplo `idCliente`, `idEmpleado` e `idServicio`, sin objetos relacionados.

## 10. Lista de APIs REST

| Metodo | Ruta | Controlador |
|---|---|---|
| POST | `/api/auth/login` | `AuthController` |
| GET/POST | `/api/usuarios` | `usuariosController` |
| GET/PUT/DELETE | `/api/usuarios/{id}` | `usuariosController` |
| GET | `/api/usuarios/findNombres/{nombres}` | `usuariosController` |
| GET/POST | `/api/servicios` | `ServiciosController` |
| GET | `/api/servicios/estado` | `ServiciosController` |
| GET/PUT/DELETE | `/api/servicios/{id}` | `ServiciosController` |
| GET/POST | `/api/empleados` | `EmpleadosController` |
| GET | `/api/empleados/activos` | `EmpleadosController` |
| GET/PUT/DELETE | `/api/empleados/{id}` | `EmpleadosController` |
| GET | `/api/empleados/usuario/{idUsuario}` | `EmpleadosController` |
| GET/POST | `/api/citas` | `CitasController` |
| GET | `/api/citas/{id}` | `CitasController` |
| GET | `/api/citas/cliente/{idCliente}` | `CitasController` |
| GET | `/api/citas/empleado/{idEmpleado}` | `CitasController` |
| GET | `/api/citas/empleado/{idEmpleado}/fecha/{fecha}` | `CitasController` |
| GET | `/api/citas/pendientes/contador` | `CitasController` |
| PUT | `/api/citas/{id}/estado/{nuevoEstado}` | `CitasController` |
| DELETE | `/api/citas/{id}` | `CitasController` |
| GET/POST | `/api/diaslibres` | `DiasLibresController` |
| GET/PUT/DELETE | `/api/diaslibres/{id}` | `DiasLibresController` |
| GET/POST | `/api/roles` | `RolesController` |
| GET/PUT/DELETE | `/api/roles/{id}` | `RolesController` |

La propiedad `@JsonProperty(access = WRITE_ONLY)` evita que el campo `password` aparezca al serializar respuestas JSON.

## 11. CORS explicado

CORS significa Cross-Origin Resource Sharing.

La pagina esta en `http://localhost:3000`, mientras que el backend esta en `http://localhost:8080`. Son origenes diferentes porque el puerto es parte del origen.

Por eso el navegador puede bloquear una solicitud si el backend no permite CORS.

La configuracion esta en:

`peluqueria-backend/src/main/java/.../configuracion/corsConfig.java`

Actualmente permite:

- Todas las rutas con `/**`.
- Cualquier origen con `allowedOriginPatterns("*")`.
- GET, POST, PUT, DELETE, OPTIONS y PATCH.
- Cualquier encabezado.

Esto funciona para desarrollo, pero es inseguro para produccion. Cuando despliegues el proyecto, reemplaza el comodin por los dominios reales permitidos.

No confundir CORS con autenticacion:

- CORS controla que sitios del navegador pueden llamar al backend.
- No protege la API por si solo.
- Spring necesita una capa de autenticacion real para proteger operaciones administrativas.

## 12. Inicio de sesion y contraseñas

`AuthController` recibe usuario o correo y contraseña.

El proceso es:

1. Busca el usuario por `user` o `correo`.
2. Usa `PasswordService.matches(...)`.
3. Si coincide, busca su rol.
4. Si ademas es empleado, agrega datos del empleado.
5. Devuelve un JSON con el usuario, rol e identificador.

`PasswordService` usa PBKDF2 con HMAC-SHA256:

- 120.000 iteraciones.
- Sal aleatoria de 16 bytes.
- Hash de 256 bits.
- Comparacion segura con `MessageDigest.isEqual`.

Las contraseñas nuevas se guardan cifradas mediante hash antes de almacenarlas. Las contraseñas antiguas en texto plano se aceptan temporalmente y se migran al iniciar sesion.

El backend no genera actualmente un JWT ni una cookie de sesion. El frontend guarda la respuesta en `localStorage`; por eso debe considerarse una implementacion educativa o local.

## 13. Validacion para crear citas

La logica esta en `CitasServices.validarDisponibilidadPeluquero(...)`.

Antes de guardar verifica:

- Cliente, empleado, servicio, fecha y hora presentes.
- Cliente existente.
- Servicio existente.
- Empleado existente.
- Fecha libre segun `dias_libres` con estado aprobado.
- Empleado activo.
- Hora dentro del horario de entrada y salida.
- Que no exista otra cita no cancelada en la misma fecha y hora.

Errores frecuentes:

- Fecha fuera del horario del barbero: revisar `EmpleadosEntity.horaEntrada` y `horaSalida`.
- Dia libre: revisar `DiasLibresEntity` y el estado `APROBADO`.
- Turno ocupado: revisar citas existentes para el barbero, fecha y hora.
- No encuentra el cliente o empleado: revisar que los IDs enviados correspondan a las tablas reales.
- Estado distinto de `PENDIENTE`: el conteo solo cuenta citas pendientes.

## 14. Base de datos

La conexion esta en `application.properties`.

Valores predeterminados:

- Base de datos: `peluqueria_adso`
- Servidor: `localhost:3306`
- Usuario: `root`
- Contraseña: vacia

Hibernate tiene `spring.jpa.hibernate.ddl-auto=update`. Esto puede crear tablas o ajustar su estructura al iniciar, pero no sustituye una migracion formal para produccion.

Si hay errores de conexion:

1. Confirma que MySQL este iniciado.
2. Confirma que exista `peluqueria_adso`.
3. Confirma usuario y contraseña.
4. Revisa `application.properties`.
5. Revisa los logs de Spring en la terminal del backend.

Errores comunes:

- `Communications link failure`: MySQL no esta ejecutandose o el puerto no es 3306.
- `Access denied`: usuario o contraseña incorrectos.
- `Unknown database`: falta crear o nombrar mal la base.
- `Table ... doesn't exist`: revisa el arranque JPA y el nombre de la entidad/tabla.
- `Data too long`: el JSON excede el `length` definido en `@Column`.

## 15. Plantilla de errores puntuales

| Sintoma | Primero revisa |
|---|---|
| Error CORS o solicitud bloqueada | `corsConfig.java` y origen del navegador |
| `404` en una API | Ruta del controlador y ruta enviada por `api.js` |
| `500` interno | Terminal del backend y `controladores/services` |
| `401` o usuario incorrecto | `AuthController` y `PasswordService` |
| No carga el frontend | `server.js`, puerto 3000 y consola del navegador |
| No carga el backend | `application.properties`, Java 25 y `mvnw.cmd` |
| No conecta MySQL | Variables DB, MySQL y URL JDBC |
| Modulo sin respuestas | Consola del navegador, pestaña Red y `api.js` |
| Sesion no persiste | `localStorage.usuarioActivo` en `auth.js` |
| Acceso admin incorrecto | `respuesta.rol` y `AdminModule.verificarPermisosAdmin()` |
| Cita rechazada | `CitasServices.validarDisponibilidadPeluquero(...)` |
| Cambio visual incorrecto | HTML relacionado y `css/estilos.css` |

## 16. Flujo para depurar

Cuando algo falle:

1. Define si el problema esta en interfaz, API, regla de negocio o base de datos.
2. Revisa primero la consola del navegador.
3. Luego revisa `Red/Network`.
4. Confirma el metodo HTTP y la ruta.
5. Abre el controlador Java indicado por la ruta.
6. Sigue al service.
7. Revisa el repository y el log SQL/JPA.
8. Ejecuta directamente el endpoint con curl, Postman o el navegador cuando sea seguro.
9. Cambia solo la capa relacionada.

Ejemplo:

```text
Frontend no crea cita
  -> api.js crea POST /api/citas?
  -> CitasController recibe JSON?
  -> CitasServices rechaza por disponibilidad?
  -> CitasRepository guarda?
  -> MySQL recibe la fila?
```

## 17. Conceptos JavaScript clave

- `async` permite esperar una operación asincrona.
- `await` espera una promesa, como una respuesta `fetch`.
- `try/catch/finally` controla errores y limpieza posterior.
- `fetch()` realiza solicitudes HTTP.
- `JSON.stringify()` convierte un objeto a texto JSON.
- `response.json()` convierte una respuesta JSON a objeto JavaScript.
- `localStorage` guarda datos en el navegador entre recargas.
- `DOMContentLoaded` indica que el HTML ya fue cargado.
- `window.UrbanLookAPI` expone el cliente API a otros scripts.
- Los IDs en los HTML deben coincidir con los buscados por `document.getElementById(...)`.
- El orden de carga de scripts importa: `api.js` debe cargarse antes de scripts que usen `UrbanLookAPI`.

## 18. Conceptos Spring clave

- `@SpringBootApplication`: activa configuracion, escaneo y arranque.
- `@RestController`: crea un controlador que responde datos.
- `@RequestMapping`: define el prefijo de rutas.
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`: definen metodos HTTP.
- `@RequestBody`: convierte JSON a una entidad Java.
- `@PathVariable`: lee valores incluidos en la ruta.
- `@RequestParam`: lee valores de la cadena de consulta.
- `@Service`: marca una clase como servicio administrado por Spring.
- `@Entity`: marca una clase persistente.
- `JpaRepository`: crea operaciones CRUD sin implementacion manual.
- `ResponseEntity`: permite responder datos con codigo HTTP.
- Dependency injection: Spring crea las dependencias y las entrega mediante constructores.

## 19. Contexto para otra IA

Pega este bloque al iniciar una conversacion:

```text
Soy el desarrollador de Urban Look, una aplicacion web local para gestionar
una peluqueria.

Arquitectura:
- Frontend HTML/CSS/JavaScript en peluqueria-FrondEnd/
- Servidor frontend Node.js en server.js, puerto 3000
- API REST Spring Boot Java 25 en peluqueria-backend/, puerto 8080
- MySQL en localhost:3306, base peluqueria_adso
- Maven wrapper mvnw.cmd

Frontend:
- api.js contiene API_CONFIG.BASE_URL, endpoints y UrbanLookAPI.request
- auth.js gestiona localStorage.usuarioActivo y redirecciones por rol
- main.js controla modales y navegacion de index.html
- admin.js controla permisos visuales del panel
- Las paginas administrativas tienen scripts <script> internos al final del HTML

Backend:
- controladores/: recibe HTTP
- servicios/: aplica reglas de negocio
- repositorios/: Spring Data JPA
- entidades/: entidades/tablas
- corsConfig.java permite origenes y metodos en desarrollo
- UsuariosServices/PasswordService generan y verifican PBKDF2
- CitasServices valida cliente, empleado, servicio, horario, dias libres y turnos
- application.properties contiene puerto y conexion MySQL

Flujo:
HTML/JavaScript -> api.js -> fetch -> Controller -> Service -> Repository -> MySQL

La sesion usa localStorage y no existe JWT ni cookie de sesion. CORS esta
permitido ampliamente para desarrollo. No modifiques ni asumas seguridad
de produccion sin indicar los cambios necesarios.

Ayudame siguiendo este procedimiento:
1. Identifica si el problema esta en frontend, API, Java, JPA o MySQL.
2. Indica los archivos exactos que debo revisar.
3. Explica el flujo antes de proponer cambios.
4. Para un error puntual, pide o analiza el mensaje, la ruta, el metodo HTTP
   y los datos enviados.
5. Haz cambios minimos y explica por que.
6. Indica como probar la correccion.
7. Diferencia reglas reales del backend de comprobaciones visuales del frontend.
```

## 20. Limitaciones y recomendaciones conocidas

El proyecto funciona como aplicacion educativa y local, pero tiene aspectos que conviene mejorar:

- Restringir CORS a los dominios reales.
- Implementar JWT, cookies seguras o Spring Security.
- Proteger los endpoints administrativos en el backend, no solo en JavaScript.
- Evitar guardar datos sensibles en `localStorage`.
- Validar tambien en el backend todos los datos recibidos.
- Agregar manejo global de excepciones.
- Agregar migraciones de base de datos como Flyway o Liquibase.
- Agregar validaciones con Jakarta Validation.
- Agregar pruebas unitarias e integracion.
- Unificar nombres de clases y endpoints.
- Configurar HTTPS en despliegue.
