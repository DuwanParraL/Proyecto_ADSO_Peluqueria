package com.sena.adso.peluqueria.adso.controladores;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.servicios.PermisosService;
import com.sena.adso.peluqueria.adso.servicios.UsuariosServices;

@RestController
@RequestMapping("/api/usuarios")
public class usuariosController {

    private final UsuariosServices servicio;
    private final PermisosService permisosService;

    usuariosController(UsuariosServices servicio, PermisosService permisosService) {
        this.servicio = servicio;
        this.permisosService = permisosService;
    }

    @GetMapping
    public ResponseEntity<?> listarTodos(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        permisosService.requerirAdmin(actorId);
        return ResponseEntity.ok(servicio.getdAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> ListarPorId(
            @PathVariable(value = "id") Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.obtenerUsuarioActor(actorId);
        if (!permisosService.esAdmin(actor) && !actor.getId().equals(id)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para consultar otro usuario.");
        }
        Optional<UsuariosEntity> entidad = servicio.getById(id);
        return entidad.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> crearEntidad(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody UsuariosEntity entity) {
        if (permisosService.esActorAdmin(actorId)) {
            return ResponseEntity.status(HttpStatus.CREATED).body(servicio.save(entity));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrarClientePublico(entity));
    }

    @PostMapping("/admin")
    public ResponseEntity<?> crearCuentaAdmin(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody Map<String, Object> payload) {
        permisosService.requerirAdmin(actorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearCuentaPorAdmin(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarEntidad(
            @PathVariable(value = "id") Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody UsuariosEntity entity) {
        permisosService.requerirAdmin(actorId);
        entity.setId(id);
        UsuariosEntity actualizado = servicio.update(entity);

        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarEntidad(
            @PathVariable(value = "id") Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.requerirAdmin(actorId);
        if (actor.getId().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes eliminar tu propia cuenta de administrador mientras tienes sesión activa.");
        }
        Optional<UsuariosEntity> entidad = servicio.getById(id);
        if (entidad.isPresent()) {
            servicio.delete(id);
            return ResponseEntity.ok(entidad.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/findNombres/{nombres}")
    public ResponseEntity<?> ListarPorNombres(
            @PathVariable(value = "nombres") String nombres,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        permisosService.requerirAdmin(actorId);
        List<UsuariosEntity> entidad = servicio.getByNombres(nombres);
        return ResponseEntity.ok(entidad);
    }
}
