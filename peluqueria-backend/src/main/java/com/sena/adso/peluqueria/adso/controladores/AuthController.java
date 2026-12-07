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
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;
import com.sena.adso.peluqueria.adso.servicios.PasswordService;
import com.sena.adso.peluqueria.adso.servicios.PermisosService;
import com.sena.adso.peluqueria.adso.servicios.RecuperacionPasswordService;
import com.sena.adso.peluqueria.adso.servicios.UsuariosServices;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuariosRepository usuariosRepository;
    private final EmpleadosRepository empleadosRepository;
    private final PasswordService passwordService;
    private final UsuariosServices usuariosServices;
    private final PermisosService permisosService;
    private final RecuperacionPasswordService recuperacionPasswordService;

    public AuthController(UsuariosRepository usuariosRepository,
                           EmpleadosRepository empleadosRepository,
                           PasswordService passwordService,
                           UsuariosServices usuariosServices,
                           PermisosService permisosService,
                           RecuperacionPasswordService recuperacionPasswordService) {
        this.usuariosRepository = usuariosRepository;
        this.empleadosRepository = empleadosRepository;
        this.passwordService = passwordService;
        this.usuariosServices = usuariosServices;
        this.permisosService = permisosService;
        this.recuperacionPasswordService = recuperacionPasswordService;
    }

    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrarCliente(@RequestBody UsuariosEntity entity) {
        UsuariosEntity creado = usuariosServices.registrarClientePublico(entity);
        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("id", creado.getId());
        respuesta.put("usuario", creado.getUser());
        respuesta.put("correo", creado.getCorreo());
        respuesta.put("nombre", creado.getNombre());
        respuesta.put("apellido", creado.getApellido());
        respuesta.put("idRol", creado.getId_roles());
        respuesta.put("rol", "CLIENTE");
        respuesta.put("mensaje", "Cuenta de cliente registrada correctamente.");
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> credenciales) {
        String usuarioOCorreo = credenciales.get("usuario");
        String password = credenciales.get("password");

        if (usuarioOCorreo == null || usuarioOCorreo.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Debe enviar usuario/correo y contraseña"));
        }

        Optional<UsuariosEntity> usuarioOpt = usuariosRepository.findByUserOrCorreo(usuarioOCorreo.trim());

        if (usuarioOpt.isEmpty() || !passwordService.matches(password, usuarioOpt.get().getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Usuario/correo o contraseña incorrectos"));
        }

        UsuariosEntity usuario = usuarioOpt.get();

        // Migra automáticamente las contraseñas antiguas en texto plano.
        if (!passwordService.isHashed(usuario.getPassword())) {
            usuario.setPassword(passwordService.hash(password));
            usuariosRepository.save(usuario);
        }

        String nombreRol = permisosService.obtenerNombreRol(usuario);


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

    @PostMapping("/recuperar/solicitar")
    public ResponseEntity<Map<String, String>> solicitarRecuperacion(@RequestBody Map<String, String> payload) {
        String identificador = payload.get("identificador");
        if (identificador == null || identificador.isBlank()) {
            identificador = payload.get("correo");
        }
        if (identificador == null || identificador.isBlank()) {
            identificador = payload.get("usuario");
        }
        String mensaje = recuperacionPasswordService.solicitarRecuperacion(identificador);
        return ResponseEntity.ok(Map.of("mensaje", mensaje));
    }

    @PostMapping("/recuperar/restablecer")
    public ResponseEntity<Map<String, String>> restablecerPassword(@RequestBody Map<String, String> payload) {
        String identificador = payload.get("identificador");
        if (identificador == null || identificador.isBlank()) {
            identificador = payload.get("correo");
        }
        if (identificador == null || identificador.isBlank()) {
            identificador = payload.get("usuario");
        }
        String codigo = payload.get("codigo");
        String nuevaPassword = payload.get("nuevaPassword");
        String mensaje = recuperacionPasswordService.restablecerPassword(identificador, codigo, nuevaPassword);
        return ResponseEntity.ok(Map.of("mensaje", mensaje));
    }
}