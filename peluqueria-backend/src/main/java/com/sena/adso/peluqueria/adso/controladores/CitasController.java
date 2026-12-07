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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.CitasEntity;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.servicios.CitasServices;
import com.sena.adso.peluqueria.adso.servicios.PermisosService;

@RestController
@RequestMapping({"/api/citas", "/citas"})
public class CitasController {

    private final CitasServices servicio;
    private final PermisosService permisosService;

    public CitasController(CitasServices servicio, PermisosService permisosService) {
        this.servicio = servicio;
        this.permisosService = permisosService;
    }

    @GetMapping
    public List<CitasEntity> getAll(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        permisosService.requerirAdmin(actorId);
        return servicio.getALL();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitasEntity> getById(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.obtenerUsuarioActor(actorId);
        Optional<CitasEntity> citaOpt = servicio.getById(id);
        if (citaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        CitasEntity cita = citaOpt.get();
        if (!permisosService.esAdmin(actor)) {
            if (permisosService.esEmpleado(actor)) {
                EmpleadosEntity emp = permisosService.requerirEmpleado(actorId);
                if (!emp.getId().equals(cita.getIdEmpleado())) {
                    throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para consultar citas de otro empleado.");
                }
            } else if (!actor.getId().equals(cita.getIdCliente())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para consultar esta cita.");
            }
        }
        return ResponseEntity.ok(cita);
    }

    @GetMapping("/cliente/{idCliente}")
    public List<CitasEntity> getByCliente(
            @PathVariable Integer idCliente,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.obtenerUsuarioActor(actorId);
        if (!permisosService.esAdmin(actor) && !actor.getId().equals(idCliente)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No puedes consultar las citas de otro cliente.");
        }
        return servicio.getByIdCliente(idCliente);
    }

    @GetMapping("/empleado/{idEmpleado}")
    public List<CitasEntity> getByEmpleado(
            @PathVariable Integer idEmpleado,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.requerirEmpleadoOAdmin(actorId);
        if (!permisosService.esAdmin(actor)) {
            EmpleadosEntity emp = permisosService.requerirEmpleado(actorId);
            if (!emp.getId().equals(idEmpleado)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes consultar tus propias citas asignadas.");
            }
        }
        return servicio.getByIdEmpleado(idEmpleado);
    }

    @GetMapping("/empleado/{idEmpleado}/fecha/{fecha}")
    public List<CitasEntity> getAgendaPorFecha(
            @PathVariable Integer idEmpleado,
            @PathVariable LocalDate fecha,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.requerirEmpleadoOAdmin(actorId);
        if (!permisosService.esAdmin(actor)) {
            EmpleadosEntity emp = permisosService.requerirEmpleado(actorId);
            if (!emp.getId().equals(idEmpleado)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes consultar tu propia agenda.");
            }
        }
        return servicio.getAgendaEmpleadoPorFecha(idEmpleado, fecha);
    }

    @GetMapping("/disponibilidad")
    public ResponseEntity<Map<String, Object>> consultarDisponibilidad(
            @RequestParam Integer idEmpleado,
            @RequestParam LocalDate fecha,
            @RequestParam Integer idServicio) {
        return ResponseEntity.ok(servicio.obtenerDisponibilidad(idEmpleado, fecha, idServicio));
    }

    @GetMapping("/pendientes/contador")
    public Map<String, Long> contarPendientes(
            @RequestParam(required = false) Integer idEmpleado,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        if (idEmpleado != null) {
            UsuariosEntity actor = permisosService.requerirEmpleadoOAdmin(actorId);
            if (!permisosService.esAdmin(actor)) {
                EmpleadosEntity emp = permisosService.requerirEmpleado(actorId);
                if (!emp.getId().equals(idEmpleado)) {
                    throw new ApiException(HttpStatus.FORBIDDEN, "No puedes consultar contadores de otro empleado.");
                }
            }
            return Map.of("totalPendientes", servicio.contarPendientesEmpleado(idEmpleado));
        }
        permisosService.requerirAdmin(actorId);
        return Map.of("totalPendientes", servicio.contarTodosPendientes());
    }

    @PostMapping
    public ResponseEntity<?> save(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody CitasEntity entity) {
        UsuariosEntity clienteActor = permisosService.requerirClienteParaAgendar(actorId);
        if (entity != null) {
            entity.setIdCliente(clienteActor.getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crearCitaValidada(entity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitasEntity> update(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody CitasEntity entity) {
        permisosService.requerirAdmin(actorId);
        CitasEntity actualizado = servicio.actualizarCitaValidada(id, entity);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @PutMapping("/{id}/estado/{nuevoEstado}")
    public ResponseEntity<CitasEntity> cambiarEstado(
            @PathVariable Integer id,
            @PathVariable String nuevoEstado,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        UsuariosEntity actor = permisosService.requerirEmpleadoOAdmin(actorId);
        Optional<CitasEntity> citaOpt = servicio.getById(id);
        if (citaOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!permisosService.esAdmin(actor)) {
            EmpleadosEntity emp = permisosService.requerirEmpleado(actorId);
            if (!emp.getId().equals(citaOpt.get().getIdEmpleado())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes aceptar, rechazar o actualizar citas asignadas a ti.");
            }
        }
        CitasEntity actualizado = servicio.CambiarEstado(id, nuevoEstado);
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
