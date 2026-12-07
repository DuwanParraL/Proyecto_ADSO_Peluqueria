package com.sena.adso.peluqueria.adso.controladores;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sena.adso.peluqueria.adso.entidades.SolicitudesCambioEmpleadoEntity;
import com.sena.adso.peluqueria.adso.servicios.SolicitudesCambioEmpleadoService;

@RestController
@RequestMapping("/api/solicitudes-empleado")
public class SolicitudesCambioEmpleadoController {

    private final SolicitudesCambioEmpleadoService service;

    public SolicitudesCambioEmpleadoController(SolicitudesCambioEmpleadoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SolicitudesCambioEmpleadoEntity> crearSolicitud(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody Map<String, Object> payload) {
        List<Integer> serviciosIdsPropuestos = extraerIds(payload.get("serviciosIdsPropuestos"));
        String motivo = payload.get("motivo") == null ? null : String.valueOf(payload.get("motivo"));
        SolicitudesCambioEmpleadoEntity creada = service.crearSolicitud(actorId, serviciosIdsPropuestos, motivo);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    private List<Integer> extraerIds(Object valor) {
        if (!(valor instanceof List<?> lista)) {
            return List.of();
        }
        List<Integer> ids = new ArrayList<>();
        for (Object item : lista) {
            if (item instanceof Number n) {
                ids.add(n.intValue());
            } else if (item != null) {
                try {
                    ids.add(Integer.parseInt(String.valueOf(item).trim()));
                } catch (NumberFormatException ignored) {
                    // Ignorar valores no numéricos
                }
            }
        }
        return ids;
    }

    @GetMapping("/mias")
    public List<SolicitudesCambioEmpleadoEntity> listarMias(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        return service.listarMisSolicitudes(actorId);
    }

    @GetMapping
    public List<SolicitudesCambioEmpleadoEntity> listarTodas(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestParam(required = false) String estado) {
        return service.listarTodasParaAdmin(actorId, estado);
    }

    @GetMapping("/pendientes/contador")
    public Map<String, Long> contarPendientes(
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId) {
        return Map.of("totalPendientes", service.contarPendientes(actorId));
    }

    @PutMapping("/{id}/resolver")
    public ResponseEntity<SolicitudesCambioEmpleadoEntity> resolver(
            @PathVariable Integer id,
            @RequestHeader(value = "X-Usuario-Id", required = false) Integer actorId,
            @RequestBody Map<String, String> payload) {
        String estado = payload.get("estado");
        String comentarioAdmin = payload.get("comentarioAdmin");
        return ResponseEntity.ok(service.resolverSolicitud(actorId, id, estado, comentarioAdmin));
    }
}
