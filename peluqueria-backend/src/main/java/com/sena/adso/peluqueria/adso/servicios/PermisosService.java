package com.sena.adso.peluqueria.adso.servicios;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.RolesEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.RolesRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

/**
 * Valida roles y permisos reales consultando la base de datos por el ID del usuario actor.
 * Nota: sin Spring Security/JWT esto valida permisos reales contra MySQL en el servidor,
 * aunque la identidad del actor proviene del encabezado HTTP X-Usuario-Id enviado por el cliente.
 */
@Service
public class PermisosService {

    public static final int ROL_CLIENTE = 1;
    public static final int ROL_EMPLEADO = 2;
    public static final int ROL_ADMIN = 3;

    private final UsuariosRepository usuariosRepository;
    private final RolesRepository rolesRepository;
    private final EmpleadosRepository empleadosRepository;

    public PermisosService(UsuariosRepository usuariosRepository,
                           RolesRepository rolesRepository,
                           EmpleadosRepository empleadosRepository) {
        this.usuariosRepository = usuariosRepository;
        this.rolesRepository = rolesRepository;
        this.empleadosRepository = empleadosRepository;
    }

    public String obtenerNombreRol(UsuariosEntity usuario) {
        if (usuario == null || usuario.getId_roles() == null) {
            return "CLIENTE";
        }
        Optional<RolesEntity> rolOpt = rolesRepository.findById(usuario.getId_roles());
        if (rolOpt.isPresent()) {
            String nombre = rolOpt.get().getNombre();
            if (nombre != null && !nombre.isBlank()) {
                return nombre.trim().toUpperCase();
            }
        }
        return switch (usuario.getId_roles()) {
            case ROL_ADMIN -> "ADMIN";
            case ROL_EMPLEADO -> "EMPLEADO";
            default -> "CLIENTE";
        };
    }

    public boolean esAdmin(UsuariosEntity usuario) {
        return usuario != null && (Integer.valueOf(ROL_ADMIN).equals(usuario.getId_roles())
                || "ADMIN".equalsIgnoreCase(obtenerNombreRol(usuario)));
    }

    public boolean esEmpleado(UsuariosEntity usuario) {
        return usuario != null && (Integer.valueOf(ROL_EMPLEADO).equals(usuario.getId_roles())
                || "EMPLEADO".equalsIgnoreCase(obtenerNombreRol(usuario)));
    }

    public boolean esCliente(UsuariosEntity usuario) {
        return usuario != null && !esAdmin(usuario) && !esEmpleado(usuario)
                && (Integer.valueOf(ROL_CLIENTE).equals(usuario.getId_roles())
                        || "CLIENTE".equalsIgnoreCase(obtenerNombreRol(usuario)));
    }

    public boolean esActorAdmin(Integer actorId) {
        if (actorId == null) {
            return false;
        }
        return usuariosRepository.findById(actorId)
                .map(this::esAdmin)
                .orElse(false);
    }

    public UsuariosEntity obtenerUsuarioActor(Integer actorId) {
        if (actorId == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión para realizar esta operación.");
        }
        return usuariosRepository.findById(actorId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "La sesión no corresponde a un usuario válido."));
    }

    public UsuariosEntity requerirAdmin(Integer actorId) {
        UsuariosEntity actor = obtenerUsuarioActor(actorId);
        if (!esAdmin(actor)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Acceso denegado: esta acción es exclusiva del rol ADMIN.");
        }
        return actor;
    }

    public EmpleadosEntity requerirEmpleado(Integer actorId) {
        UsuariosEntity actor = obtenerUsuarioActor(actorId);
        if (!esEmpleado(actor)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Acceso denegado: esta acción es exclusiva del rol EMPLEADO.");
        }
        return empleadosRepository.findByUsuario(actor.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tu usuario no tiene un perfil laboral asignado en la tabla de empleados."));
    }

    public UsuariosEntity requerirEmpleadoOAdmin(Integer actorId) {
        UsuariosEntity actor = obtenerUsuarioActor(actorId);
        if (!esAdmin(actor) && !esEmpleado(actor)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Acceso denegado: se requiere rol EMPLEADO o ADMIN.");
        }
        return actor;
    }

    public UsuariosEntity requerirClienteParaAgendar(Integer actorId) {
        UsuariosEntity actor = obtenerUsuarioActor(actorId);
        if (!esCliente(actor)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo los clientes pueden agendar citas.");
        }
        return actor;
    }
}
