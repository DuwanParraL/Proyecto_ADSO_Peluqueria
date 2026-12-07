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
import com.sena.adso.peluqueria.adso.entidades.DiasLibresEntity;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.servicios.DiasLibresServices;
import com.sena.adso.peluqueria.adso.servicios.PermisosService;

@RestController
@RequestMapping({"/api/diaslibres", "/diaslibres"})
public class DiasLibresController {

    private final DiasLibresServices servicio;
    private final PermisosService permisosService;

    public DiasLibresController(DiasLibresServices servicio, PermisosService permisosService) {
        this.servicio = servicio;
        this.permisosService = permisosService;
    }

    @GetMapping
    public List<DiasLibresEntity> getAll(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        permisosService.requerirAdmin(actorId);
        return servicio.getALL();
    }

    @GetMapping("/empleado/{idEmpleado}")
    public List<DiasLibresEntity> getByEmpleado(
            @PathVariable Integer idEmpleado,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.requerirEmpleadoOAdmin(actorId);
        if (!permisosService.esAdmin(actor)) {
            EmpleadosEntity emp = permisosService.requerirEmpleado(actorId);
            if (!emp.getId().equals(idEmpleado)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes consultar tus propios días libres.");
            }
        }
        return servicio.getByEmpleado(idEmpleado);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DiasLibresEntity> getById(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        permisosService.requerirAdmin(actorId);
        Optional<DiasLibresEntity> entity = servicio.getById(id);
        return entity.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public DiasLibresEntity save(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody DiasLibresEntity entity) {
        permisosService.requerirAdmin(actorId);
        return servicio.save(entity);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DiasLibresEntity> update(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody DiasLibresEntity entity) {
        permisosService.requerirAdmin(actorId);
        entity.setId(id);
        DiasLibresEntity actualizado = servicio.update(entity);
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
