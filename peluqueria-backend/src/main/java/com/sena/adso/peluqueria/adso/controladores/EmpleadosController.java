package com.sena.adso.peluqueria.adso.controladores;

import java.util.List;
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
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.servicios.EmpleadosServices;
import com.sena.adso.peluqueria.adso.servicios.PermisosService;

@RestController
@RequestMapping("/api/empleados")
public class EmpleadosController {

    private final EmpleadosServices servicio;
    private final PermisosService permisosService;

    public EmpleadosController(EmpleadosServices servicio, PermisosService permisosService) {
        this.servicio = servicio;
        this.permisosService = permisosService;
    }

    @GetMapping
    public List<EmpleadosEntity> getALL(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        permisosService.requerirAdmin(actorId);
        return servicio.getALL();
    }

    @GetMapping("/activos")
    public List<EmpleadosEntity> getActivos() {
        return servicio.getActivos();
    }

    @GetMapping("/por-servicio/{idServicio}")
    public List<EmpleadosEntity> getActivosPorServicio(@PathVariable Integer idServicio) {
        return servicio.getActivosPorServicio(idServicio);
    }

    @GetMapping("/{id}/servicios")
    public List<ServiciosEntity> getServiciosDeEmpleado(@PathVariable Integer id) {
        return servicio.getServiciosDeEmpleado(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmpleadosEntity> getById(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.requerirEmpleadoOAdmin(actorId);
        Optional<EmpleadosEntity> empleado = servicio.getById(id);
        if (empleado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!permisosService.esAdmin(actor) && !actor.getId().equals(empleado.get().getIdUsuario())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para consultar este perfil de empleado.");
        }
        return ResponseEntity.ok(empleado.get());
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<EmpleadosEntity> getByUsuarioId(
            @PathVariable Integer idUsuario,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.requerirEmpleadoOAdmin(actorId);
        if (!permisosService.esAdmin(actor) && !actor.getId().equals(idUsuario)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para consultar otro perfil de empleado.");
        }
        Optional<EmpleadosEntity> empleado = servicio.getByUsuarios(idUsuario);
        return empleado.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EmpleadosEntity> save(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody EmpleadosEntity entity) {
        permisosService.requerirAdmin(actorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.save(entity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmpleadosEntity> update(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody EmpleadosEntity entity) {
        permisosService.requerirAdmin(actorId);
        entity.setId(id);
        EmpleadosEntity actualizado = servicio.update(entity);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        permisosService.requerirAdmin(actorId);
        if (servicio.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        servicio.delete(id);
        return ResponseEntity.noContent().build();
    }
}
