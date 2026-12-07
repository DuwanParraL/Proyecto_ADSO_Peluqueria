package com.sena.adso.peluqueria.adso.servicios;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.EmpleadoServiciosEntity;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.entidades.SolicitudesCambioEmpleadoEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadoServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.SolicitudesCambioEmpleadoRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@Service
public class SolicitudesCambioEmpleadoService {

    private final SolicitudesCambioEmpleadoRepository repository;
    private final EmpleadosRepository empleadosRepository;
    private final UsuariosRepository usuariosRepository;
    private final PermisosService permisosService;
    private final EmpleadosServices empleadosServices;
    private final EmpleadoServiciosRepository empleadoServiciosRepository;

    public SolicitudesCambioEmpleadoService(
            SolicitudesCambioEmpleadoRepository repository,
            EmpleadosRepository empleadosRepository,
            UsuariosRepository usuariosRepository,
            PermisosService permisosService,
            EmpleadosServices empleadosServices,
            EmpleadoServiciosRepository empleadoServiciosRepository) {
        this.repository = repository;
        this.empleadosRepository = empleadosRepository;
        this.usuariosRepository = usuariosRepository;
        this.permisosService = permisosService;
        this.empleadosServices = empleadosServices;
        this.empleadoServiciosRepository = empleadoServiciosRepository;
    }

    public SolicitudesCambioEmpleadoEntity crearSolicitud(
            Integer actorId, List<Integer> serviciosIdsPropuestos, String motivo) {
        EmpleadosEntity empleado = permisosService.requerirEmpleado(actorId);

        List<ServiciosEntity> serviciosPropuestos = empleadosServices.validarYObtenerServicios(serviciosIdsPropuestos, true);
        Set<Integer> idsPropuestos = serviciosPropuestos.stream()
                .map(ServiciosEntity::getId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        Set<Integer> idsActuales = empleadoServiciosRepository.findByIdEmpleado(empleado.getId()).stream()
                .map(EmpleadoServiciosEntity::getIdServicio)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (!idsActuales.isEmpty() && idsPropuestos.equals(idsActuales)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Los servicios seleccionados son iguales a los que ya tienes asignados.");
        }

        String actuales = empleado.getEspecialidades() == null ? "" : empleado.getEspecialidades().trim();
        String propuesta = empleadosServices.construirResumenEspecialidades(serviciosPropuestos);

        SolicitudesCambioEmpleadoEntity solicitud = new SolicitudesCambioEmpleadoEntity();
        solicitud.setIdEmpleado(empleado.getId());
        solicitud.setIdUsuario(empleado.getIdUsuario());
        solicitud.setEspecialidadesActuales(actuales);
        solicitud.setEspecialidadesPropuestas(propuesta);
        solicitud.setServiciosIdsPropuestosCsv(idsPropuestos.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")));
        solicitud.setMotivo(motivo == null ? null : motivo.trim());
        solicitud.setEstado("PENDIENTE");
        solicitud.setFechaSolicitud(LocalDateTime.now());

        return enriquecer(repository.save(solicitud));
    }

    public List<SolicitudesCambioEmpleadoEntity> listarMisSolicitudes(Integer actorId) {
        EmpleadosEntity empleado = permisosService.requerirEmpleado(actorId);
        return enriquecerLista(repository.findByIdEmpleadoOrderByFechaSolicitudDesc(empleado.getId()));
    }

    public List<SolicitudesCambioEmpleadoEntity> listarTodasParaAdmin(Integer actorId, String estado) {
        permisosService.requerirAdmin(actorId);
        List<SolicitudesCambioEmpleadoEntity> lista;
        if (estado != null && !estado.isBlank() && !"TODAS".equalsIgnoreCase(estado)) {
            lista = repository.findByEstadoOrderByFechaSolicitudDesc(estado.trim().toUpperCase());
        } else {
            lista = repository.findAllByOrderByFechaSolicitudDesc();
        }
        return enriquecerLista(lista);
    }

    public long contarPendientes(Integer actorId) {
        permisosService.requerirAdmin(actorId);
        return repository.countByEstado("PENDIENTE");
    }

    @Transactional
    public SolicitudesCambioEmpleadoEntity resolverSolicitud(
            Integer actorId, Integer idSolicitud, String nuevoEstado, String comentarioAdmin) {
        permisosService.requerirAdmin(actorId);

        String estadoFinal = nuevoEstado == null ? "" : nuevoEstado.trim().toUpperCase();
        if (!"APROBADA".equals(estadoFinal) && !"RECHAZADA".equals(estadoFinal)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El estado de resolución debe ser APROBADA o RECHAZADA.");
        }

        SolicitudesCambioEmpleadoEntity solicitud = repository.findById(idSolicitud)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Solicitud de cambio no encontrada."));

        if (!"PENDIENTE".equalsIgnoreCase(solicitud.getEstado())) {
            throw new ApiException(HttpStatus.CONFLICT, "Esta solicitud ya fue resuelta anteriormente.");
        }

        if ("APROBADA".equals(estadoFinal)) {
            EmpleadosEntity empleado = empleadosRepository.findById(solicitud.getIdEmpleado())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El perfil del empleado asociado ya no existe."));

            List<Integer> idsPropuestos = parseCsvIds(solicitud.getServiciosIdsPropuestosCsv());
            if (!idsPropuestos.isEmpty()) {
                empleadosServices.sincronizarServiciosDeEmpleado(empleado, idsPropuestos, true);
            } else {
                empleado.setEspecialidades(solicitud.getEspecialidadesPropuestas());
                empleadosRepository.save(empleado);
            }
        }

        solicitud.setEstado(estadoFinal);
        solicitud.setComentarioAdmin(comentarioAdmin == null || comentarioAdmin.isBlank() ? null : comentarioAdmin.trim());
        solicitud.setFechaResolucion(LocalDateTime.now());

        return enriquecer(repository.save(solicitud));
    }

    private List<SolicitudesCambioEmpleadoEntity> enriquecerLista(List<SolicitudesCambioEmpleadoEntity> lista) {
        lista.forEach(this::enriquecer);
        return lista;
    }

    private SolicitudesCambioEmpleadoEntity enriquecer(SolicitudesCambioEmpleadoEntity solicitud) {
        if (solicitud == null) {
            return null;
        }
        if (solicitud.getIdUsuario() != null) {
            usuariosRepository.findById(solicitud.getIdUsuario()).ifPresent(usuario -> {
                solicitud.setNombreEmpleado(usuario.getNombre() + " " + usuario.getApellido());
                solicitud.setUsuarioEmpleado(usuario.getUser());
            });
        }
        solicitud.setServiciosIdsPropuestos(parseCsvIds(solicitud.getServiciosIdsPropuestosCsv()));
        return solicitud;
    }

    private List<Integer> parseCsvIds(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        List<Integer> ids = new ArrayList<>();
        for (String parte : csv.split(",")) {
            try {
                String limpio = parte.trim();
                if (!limpio.isEmpty()) {
                    ids.add(Integer.parseInt(limpio));
                }
            } catch (NumberFormatException ignored) {
                // Ignorar valores no numéricos heredados
            }
        }
        return ids;
    }
}
