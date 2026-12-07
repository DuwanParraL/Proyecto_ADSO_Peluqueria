package com.sena.adso.peluqueria.adso.servicios;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.EmpleadoServiciosEntity;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadoServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@Service
public class EmpleadosServices {

    public static final LocalTime ALMUERZO_INICIO_DEFECTO = LocalTime.of(12, 0);
    public static final LocalTime ALMUERZO_FIN_DEFECTO = LocalTime.of(13, 0);

    private final EmpleadosRepository repository;
    private final UsuariosRepository usuariosRepository;
    private final ServiciosRepository serviciosRepository;
    private final EmpleadoServiciosRepository empleadoServiciosRepository;

    public EmpleadosServices(
            EmpleadosRepository repository,
            UsuariosRepository usuariosRepository,
            ServiciosRepository serviciosRepository,
            EmpleadoServiciosRepository empleadoServiciosRepository) {
        this.repository = repository;
        this.usuariosRepository = usuariosRepository;
        this.serviciosRepository = serviciosRepository;
        this.empleadoServiciosRepository = empleadoServiciosRepository;
    }

    public List<EmpleadosEntity> getALL() {
        return enriquecerLista(repository.findAll());
    }

    public Optional<EmpleadosEntity> getById(Integer id) {
        return repository.findById(id).map(this::enriquecer);
    }

    public Optional<EmpleadosEntity> getByUsuarios(Integer idUsuario) {
        return repository.findByUsuario(idUsuario).map(this::enriquecer);
    }

    public List<ServiciosEntity> validarYObtenerServicios(List<Integer> serviciosIds, boolean obligatorio) {
        Set<Integer> idsUnicos = new LinkedHashSet<>();
        if (serviciosIds != null) {
            for (Integer id : serviciosIds) {
                if (id != null) {
                    idsUnicos.add(id);
                }
            }
        }

        if (obligatorio && idsUnicos.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debes seleccionar al menos un servicio para el empleado.");
        }

        if (idsUnicos.isEmpty()) {
            return List.of();
        }

        Map<Integer, ServiciosEntity> mapaServicios = serviciosRepository.findAllById(idsUnicos).stream()
                .collect(Collectors.toMap(ServiciosEntity::getId, Function.identity()));

        List<ServiciosEntity> resultado = new ArrayList<>();
        for (Integer id : idsUnicos) {
            ServiciosEntity servicio = mapaServicios.get(id);
            if (servicio == null || !Boolean.TRUE.equals(servicio.getEstado())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Uno o más servicios seleccionados no existen o no están activos en el catálogo.");
            }
            resultado.add(servicio);
        }
        return resultado;
    }

    public String construirResumenEspecialidades(List<ServiciosEntity> servicios) {
        if (servicios == null || servicios.isEmpty()) {
            return "";
        }
        String resumen = servicios.stream()
                .map(ServiciosEntity::getNombre)
                .filter(nombre -> nombre != null && !nombre.isBlank())
                .collect(Collectors.joining(", "));
        if (resumen.length() > 255) {
            return resumen.substring(0, 255);
        }
        return resumen;
    }

    @Transactional
    public void sincronizarServiciosDeEmpleado(EmpleadosEntity empleado, List<Integer> serviciosIds, boolean obligatorio) {
        List<ServiciosEntity> servicios = validarYObtenerServicios(serviciosIds, obligatorio);

        empleadoServiciosRepository.deleteByIdEmpleado(empleado.getId());
        empleadoServiciosRepository.flush();

        if (!servicios.isEmpty()) {
            List<EmpleadoServiciosEntity> relaciones = new ArrayList<>();
            for (ServiciosEntity servicio : servicios) {
                EmpleadoServiciosEntity rel = new EmpleadoServiciosEntity();
                rel.setIdEmpleado(empleado.getId());
                rel.setIdServicio(servicio.getId());
                relaciones.add(rel);
            }
            empleadoServiciosRepository.saveAll(relaciones);
        }

        empleado.setEspecialidades(construirResumenEspecialidades(servicios));
        repository.save(empleado);
    }

    public void validarYNormalizarHorarios(EmpleadosEntity empleado, boolean aplicarRespaldoSiNulo) {
        if (empleado == null) {
            return;
        }
        LocalTime entrada = empleado.getHoraEntrada();
        LocalTime salida = empleado.getHoraSalida();
        if (entrada == null || salida == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Debes indicar la hora de entrada y la hora de salida del empleado.");
        }
        if (!entrada.isBefore(salida)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La hora de entrada debe ser anterior a la hora de salida.");
        }

        LocalTime almInicio = empleado.getHoraAlmuerzoInicio();
        LocalTime almFin = empleado.getHoraAlmuerzoFin();
        if ((almInicio == null) != (almFin == null)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Debes indicar tanto la hora de inicio como la hora de fin del almuerzo.");
        }

        if (almInicio == null && aplicarRespaldoSiNulo) {
            almInicio = ALMUERZO_INICIO_DEFECTO;
            almFin = ALMUERZO_FIN_DEFECTO;
            empleado.setHoraAlmuerzoInicio(almInicio);
            empleado.setHoraAlmuerzoFin(almFin);
        }

        if (almInicio != null && almFin != null) {
            if (!almInicio.isBefore(almFin)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "La hora de inicio de almuerzo debe ser anterior a la hora de fin de almuerzo.");
            }
            if (almInicio.isBefore(entrada) || almFin.isAfter(salida)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "El horario de almuerzo debe estar dentro de la jornada laboral del empleado.");
            }
        }
    }

    @Transactional
    public EmpleadosEntity save(EmpleadosEntity entity) {
        if (entity == null || entity.getIdUsuario() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe indicar el usuario asociado al empleado.");
        }

        if (entity.getHoraEntrada() == null) {
            entity.setHoraEntrada(LocalTime.of(8, 0));
        }
        if (entity.getHoraSalida() == null) {
            entity.setHoraSalida(LocalTime.of(17, 0));
        }
        validarYNormalizarHorarios(entity, true);

        List<ServiciosEntity> servicios = validarYObtenerServicios(entity.getServiciosIds(), true);

        UsuariosEntity usuario = usuariosRepository.findById(entity.getIdUsuario())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "El usuario seleccionado no existe."));

        if (repository.findByUsuario(entity.getIdUsuario()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Este usuario ya cuenta con un perfil de empleado registrado.");
        }

        if (Integer.valueOf(PermisosService.ROL_CLIENTE).equals(usuario.getId_roles())) {
            usuario.setId_roles(PermisosService.ROL_EMPLEADO);
            usuariosRepository.save(usuario);
        }

        entity.setEspecialidades(construirResumenEspecialidades(servicios));
        if (entity.getActivo() == null) {
            entity.setActivo(true);
        }
        if (entity.getEstado() == null || entity.getEstado().isBlank()) {
            entity.setEstado(Boolean.TRUE.equals(entity.getActivo()) ? "ACTIVO" : "INACTIVO");
        }

        EmpleadosEntity guardado = repository.save(entity);
        sincronizarServiciosDeEmpleado(guardado, entity.getServiciosIds(), true);
        return enriquecer(guardado);
    }

    @Transactional
    public EmpleadosEntity update(EmpleadosEntity entity) {
        if (entity == null || entity.getId() == null) {
            return null;
        }
        Optional<EmpleadosEntity> existenteOpt = repository.findById(entity.getId());
        if (existenteOpt.isEmpty()) {
            return null;
        }
        EmpleadosEntity existente = existenteOpt.get();
        if (entity.getTelefono() != null) {
            existente.setTelefono(entity.getTelefono().trim());
        }

        boolean cambiaHorario = entity.getHoraEntrada() != null
                || entity.getHoraSalida() != null
                || entity.getHoraAlmuerzoInicio() != null
                || entity.getHoraAlmuerzoFin() != null;

        if (cambiaHorario) {
            if ((entity.getHoraAlmuerzoInicio() != null) != (entity.getHoraAlmuerzoFin() != null)) {
                boolean inicioFaltante = entity.getHoraAlmuerzoInicio() == null && existente.getHoraAlmuerzoInicio() == null;
                boolean finFaltante = entity.getHoraAlmuerzoFin() == null && existente.getHoraAlmuerzoFin() == null;
                if (inicioFaltante || finFaltante) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Debes indicar tanto la hora de inicio como la hora de fin del almuerzo.");
                }
            }
            if (entity.getHoraEntrada() != null) {
                existente.setHoraEntrada(entity.getHoraEntrada());
            }
            if (entity.getHoraSalida() != null) {
                existente.setHoraSalida(entity.getHoraSalida());
            }
            if (entity.getHoraAlmuerzoInicio() != null) {
                existente.setHoraAlmuerzoInicio(entity.getHoraAlmuerzoInicio());
            }
            if (entity.getHoraAlmuerzoFin() != null) {
                existente.setHoraAlmuerzoFin(entity.getHoraAlmuerzoFin());
            }
            validarYNormalizarHorarios(existente, true);
        }

        if (entity.getActivo() != null) {
            existente.setActivo(entity.getActivo());
            existente.setEstado(Boolean.TRUE.equals(entity.getActivo()) ? "ACTIVO" : "INACTIVO");
        } else if (entity.getEstado() != null) {
            existente.setEstado(entity.getEstado());
        }

        if (entity.getServiciosIds() != null) {
            sincronizarServiciosDeEmpleado(existente, entity.getServiciosIds(), true);
        } else {
            if (entity.getEspecialidades() != null && !entity.getEspecialidades().isBlank()) {
                existente.setEspecialidades(entity.getEspecialidades().trim());
            }
            repository.save(existente);
        }

        return enriquecer(existente);
    }

    @Transactional
    public void delete(Integer id) {
        empleadoServiciosRepository.deleteByIdEmpleado(id);
        repository.deleteById(id);
    }

    public List<EmpleadosEntity> getActivos() {
        return enriquecerLista(repository.findByActivoTrue());
    }

    public List<ServiciosEntity> getServiciosDeEmpleado(Integer idEmpleado) {
        if (idEmpleado == null || !repository.existsById(idEmpleado)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Empleado no encontrado.");
        }
        return obtenerServiciosAsociados(idEmpleado);
    }

    public List<EmpleadosEntity> getActivosPorServicio(Integer idServicio) {
        if (idServicio == null || !serviciosRepository.existsById(idServicio)) {
            return List.of();
        }
        List<Integer> idsEmpleados = empleadoServiciosRepository.findEmpleadoIdsByIdServicio(idServicio);
        if (idsEmpleados.isEmpty()) {
            return List.of();
        }
        List<EmpleadosEntity> activos = repository.findAllById(idsEmpleados).stream()
                .filter(emp -> Boolean.TRUE.equals(emp.getActivo()))
                .collect(Collectors.toList());
        return enriquecerLista(activos);
    }

    private List<ServiciosEntity> obtenerServiciosAsociados(Integer idEmpleado) {
        List<EmpleadoServiciosEntity> relaciones = empleadoServiciosRepository.findByIdEmpleado(idEmpleado);
        if (relaciones.isEmpty()) {
            return List.of();
        }
        List<Integer> idsServicios = relaciones.stream()
                .map(EmpleadoServiciosEntity::getIdServicio)
                .collect(Collectors.toList());
        Map<Integer, ServiciosEntity> mapaServicios = serviciosRepository.findAllById(idsServicios).stream()
                .collect(Collectors.toMap(ServiciosEntity::getId, Function.identity()));

        List<ServiciosEntity> resultado = new ArrayList<>();
        for (Integer idSrv : idsServicios) {
            ServiciosEntity srv = mapaServicios.get(idSrv);
            if (srv != null && Boolean.TRUE.equals(srv.getEstado())) {
                resultado.add(srv);
            }
        }
        return resultado;
    }

    private List<EmpleadosEntity> enriquecerLista(List<EmpleadosEntity> lista) {
        lista.forEach(this::enriquecer);
        return lista;
    }

    private EmpleadosEntity enriquecer(EmpleadosEntity empleado) {
        if (empleado == null) {
            return null;
        }
        if (empleado.getHoraAlmuerzoInicio() == null && empleado.getHoraAlmuerzoFin() == null) {
            empleado.setHoraAlmuerzoInicio(ALMUERZO_INICIO_DEFECTO);
            empleado.setHoraAlmuerzoFin(ALMUERZO_FIN_DEFECTO);
        }
        if (empleado.getIdUsuario() != null) {
            usuariosRepository.findById(empleado.getIdUsuario()).ifPresent(usuario -> {
                empleado.setNombreCompleto(usuario.getNombre() + " " + usuario.getApellido());
                empleado.setUsuario(usuario.getUser());
            });
        }
        if (empleado.getId() != null) {
            List<ServiciosEntity> servicios = obtenerServiciosAsociados(empleado.getId());
            empleado.setServicios(servicios);
            empleado.setServiciosIds(servicios.stream().map(ServiciosEntity::getId).collect(Collectors.toList()));
        }
        return empleado;
    }
}
