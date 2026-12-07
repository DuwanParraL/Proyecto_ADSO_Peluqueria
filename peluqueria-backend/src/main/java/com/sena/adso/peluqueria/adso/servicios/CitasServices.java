package com.sena.adso.peluqueria.adso.servicios;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.CitasEntity;
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.repositorios.CitasRepository;
import com.sena.adso.peluqueria.adso.repositorios.DiasLibreRepository;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadoServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@Service
public class CitasServices {

    public static final ZoneId ZONA_BOGOTA = ZoneId.of("America/Bogota");
    public static final int INTERVALO_MINUTOS = 15;
    public static final int DURACION_DEFECTO_MINUTOS = 30;

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            "PENDIENTE", "ACEPTADA", "RECHAZADA", "EN ATENCION", "COMPLETADA", "CANCELADA"
    );
    private static final Set<String> ESTADOS_LIBERAN_CUPO = Set.of("CANCELADA", "RECHAZADA");
    private static final DateTimeFormatter FMT_HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final EmpleadosRepository empleadosRepository;
    private final UsuariosRepository usuariosRepository;
    private final ServiciosRepository serviciosRepository;
    private final CitasRepository repository;
    private final DiasLibreRepository diasLibreRepository;
    private final EmpleadoServiciosRepository empleadoServiciosRepository;
    private final Clock clock;

    @Autowired
    public CitasServices(CitasRepository repository,
                         DiasLibreRepository diasLibreRepository,
                         EmpleadosRepository empleadosRepository,
                         UsuariosRepository usuariosRepository,
                         ServiciosRepository serviciosRepository,
                         EmpleadoServiciosRepository empleadoServiciosRepository) {
        this(repository, diasLibreRepository, empleadosRepository, usuariosRepository,
                serviciosRepository, empleadoServiciosRepository, Clock.system(ZONA_BOGOTA));
    }

    public CitasServices(CitasRepository repository,
                         DiasLibreRepository diasLibreRepository,
                         EmpleadosRepository empleadosRepository,
                         UsuariosRepository usuariosRepository,
                         ServiciosRepository serviciosRepository,
                         EmpleadoServiciosRepository empleadoServiciosRepository,
                         Clock clock) {
        this.repository = repository;
        this.diasLibreRepository = diasLibreRepository;
        this.empleadosRepository = empleadosRepository;
        this.usuariosRepository = usuariosRepository;
        this.serviciosRepository = serviciosRepository;
        this.empleadoServiciosRepository = empleadoServiciosRepository;
        this.clock = clock != null ? clock : Clock.system(ZONA_BOGOTA);
    }

    public List<CitasEntity> getALL() {
        return enriquecerLista(repository.findAll());
    }

    public Optional<CitasEntity> getById(Integer id) {
        return repository.findById(id).map(this::enriquecer);
    }

    public List<CitasEntity> getByIdCliente(Integer idCliente) {
        return enriquecerLista(repository.findByIdCliente(idCliente));
    }

    public List<CitasEntity> getByIdEmpleado(Integer idEmpleado) {
        return enriquecerLista(repository.findByIdEmpleado(idEmpleado));
    }

    public List<CitasEntity> getAgendaEmpleadoPorFecha(Integer idEmpleado, LocalDate fecha) {
        return enriquecerLista(repository.findByEmpleadoAndFecha(idEmpleado, fecha));
    }

    public long contarPendientesEmpleado(Integer idEmpleado) {
        return repository.contarPendientesPorEmpleado(idEmpleado);
    }

    public long contarTodosPendientes() {
        return repository.contarTodosLosPendientes();
    }

    public Map<String, Object> obtenerDisponibilidad(Integer idEmpleado, LocalDate fecha, Integer idServicio) {
        if (idEmpleado == null || fecha == null || idServicio == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Debe indicar empleado, fecha y servicio para consultar disponibilidad.");
        }

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("idEmpleado", idEmpleado);
        respuesta.put("fecha", fecha.toString());
        respuesta.put("idServicio", idServicio);
        respuesta.put("bloques", List.of());
        respuesta.put("disponible", false);
        respuesta.put("motivo", null);

        Optional<ServiciosEntity> servicioOpt = serviciosRepository.findById(idServicio);
        if (servicioOpt.isEmpty() || !Boolean.TRUE.equals(servicioOpt.get().getEstado())) {
            respuesta.put("motivo", "El servicio seleccionado no existe o no está activo.");
            return respuesta;
        }
        ServiciosEntity servicio = servicioOpt.get();
        int duracionMinutos = resolverDuracionServicio(servicio);
        respuesta.put("duracionMinutos", duracionMinutos);
        respuesta.put("nombreServicio", servicio.getNombre());

        Optional<EmpleadosEntity> empleadoOpt = empleadosRepository.findById(idEmpleado);
        if (empleadoOpt.isEmpty()) {
            respuesta.put("motivo", "El empleado seleccionado no existe.");
            return respuesta;
        }
        EmpleadosEntity empleado = empleadoOpt.get();
        LocalTime horaEntrada = empleado.getHoraEntrada();
        LocalTime horaSalida = empleado.getHoraSalida();
        LocalTime almInicio = resolverAlmuerzoInicio(empleado);
        LocalTime almFin = resolverAlmuerzoFin(empleado);

        respuesta.put("horaEntrada", horaEntrada != null ? horaEntrada.format(FMT_HH_MM) : null);
        respuesta.put("horaSalida", horaSalida != null ? horaSalida.format(FMT_HH_MM) : null);
        respuesta.put("horaAlmuerzoInicio", almInicio.format(FMT_HH_MM));
        respuesta.put("horaAlmuerzoFin", almFin.format(FMT_HH_MM));

        if (!Boolean.TRUE.equals(empleado.getActivo())) {
            respuesta.put("motivo", "El empleado seleccionado no está activo.");
            return respuesta;
        }

        if (!empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(idEmpleado, idServicio)) {
            respuesta.put("motivo", "El empleado seleccionado no ofrece este servicio.");
            return respuesta;
        }

        ZonedDateTime ahoraBogota = ZonedDateTime.now(clock).withZoneSameInstant(ZONA_BOGOTA);
        LocalDate hoyBogota = ahoraBogota.toLocalDate();
        LocalTime horaActualBogota = ahoraBogota.toLocalTime();

        if (fecha.isBefore(hoyBogota)) {
            respuesta.put("motivo", "No es posible agendar citas en fechas pasadas.");
            return respuesta;
        }

        if (diasLibreRepository.tienenDiasAprobados(idEmpleado, fecha)) {
            respuesta.put("motivo", "El empleado tiene día libre aprobado en la fecha seleccionada.");
            return respuesta;
        }

        if (horaEntrada == null || horaSalida == null || !horaEntrada.isBefore(horaSalida)) {
            respuesta.put("motivo", "El empleado no tiene un horario laboral válido configurado.");
            return respuesta;
        }

        List<CitasEntity> citasDia = repository.findByEmpleadoAndFecha(idEmpleado, fecha);
        Map<Integer, Integer> cacheServicios = new HashMap<>();
        cacheServicios.put(idServicio, duracionMinutos);

        List<int[]> rangosOcupados = new ArrayList<>();
        if (citasDia != null) {
            for (CitasEntity c : citasDia) {
                if (c != null && c.getHora() != null && citaOcupaCupo(c)) {
                    int ini = aMinutos(c.getHora());
                    int dur = resolverDuracionCita(c, cacheServicios);
                    rangosOcupados.add(new int[] { ini, ini + dur });
                }
            }
        }

        int entradaMin = aMinutos(horaEntrada);
        int salidaMin = aMinutos(horaSalida);
        int almIniMin = aMinutos(almInicio);
        int almFinMin = aMinutos(almFin);
        int primerSlotMin = ((entradaMin + INTERVALO_MINUTOS - 1) / INTERVALO_MINUTOS) * INTERVALO_MINUTOS;
        int ahoraSegundos = horaActualBogota.toSecondOfDay();

        List<Map<String, String>> bloques = new ArrayList<>();
        for (int ini = primerSlotMin; ini + duracionMinutos <= salidaMin; ini += INTERVALO_MINUTOS) {
            int fin = ini + duracionMinutos;
            if (fecha.isEqual(hoyBogota) && ini * 60 <= ahoraSegundos) {
                continue;
            }
            if (seSolapan(ini, fin, almIniMin, almFinMin)) {
                continue;
            }
            boolean ocupado = false;
            for (int[] rango : rangosOcupados) {
                if (seSolapan(ini, fin, rango[0], rango[1])) {
                    ocupado = true;
                    break;
                }
            }
            if (ocupado) {
                continue;
            }

            LocalTime tIni = LocalTime.of(ini / 60, ini % 60);
            LocalTime tFin = LocalTime.of(fin / 60, fin % 60);
            String sIni = tIni.format(FMT_HH_MM);
            String sFin = tFin.format(FMT_HH_MM);

            Map<String, String> bloque = new LinkedHashMap<>();
            bloque.put("horaInicio", sIni);
            bloque.put("horaFin", sFin);
            bloque.put("etiqueta", sIni + " - " + sFin);
            bloque.put("periodo", ini < 12 * 60 ? "MANANA" : "TARDE");
            bloques.add(bloque);
        }

        if (bloques.isEmpty()) {
            respuesta.put("disponible", false);
            respuesta.put("motivo", fecha.isEqual(hoyBogota)
                    ? "No quedan horarios disponibles para hoy. Intenta con otra fecha."
                    : "El empleado no tiene horarios disponibles para la fecha y servicio seleccionados.");
        } else {
            respuesta.put("bloques", bloques);
            respuesta.put("disponible", true);
            respuesta.put("motivo", null);
        }

        return respuesta;
    }

    public String validarDisponibilidadPeluquero(CitasEntity entity) {
        return validarDisponibilidadPeluquero(entity, null);
    }

    public String validarDisponibilidadPeluquero(CitasEntity entity, Integer idCitaExcluir) {
        if (entity == null || entity.getIdCliente() == null || entity.getIdEmpleado() == null
                || entity.getIdServicio() == null || entity.getFecha() == null || entity.getHora() == null) {
            return "Debe indicar cliente, empleado, servicio, fecha y hora para la cita.";
        }

        if (!usuariosRepository.existsById(entity.getIdCliente())) {
            return "El cliente seleccionado no existe.";
        }

        Optional<ServiciosEntity> servicioOpt = serviciosRepository.findById(entity.getIdServicio());
        if (servicioOpt.isEmpty() || !Boolean.TRUE.equals(servicioOpt.get().getEstado())) {
            return "El servicio seleccionado no existe o no está activo.";
        }
        ServiciosEntity servicio = servicioOpt.get();

        Optional<EmpleadosEntity> empleadoOpt = empleadosRepository.findById(entity.getIdEmpleado());
        if (empleadoOpt.isEmpty()) {
            return "El empleado seleccionado no existe.";
        }

        EmpleadosEntity empleado = empleadoOpt.get();
        if (!Boolean.TRUE.equals(empleado.getActivo())) {
            return "El empleado seleccionado no está activo.";
        }

        if (!empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(entity.getIdEmpleado(), entity.getIdServicio())) {
            return "El empleado seleccionado no ofrece este servicio.";
        }

        ZonedDateTime ahoraBogota = ZonedDateTime.now(clock).withZoneSameInstant(ZONA_BOGOTA);
        LocalDate hoyBogota = ahoraBogota.toLocalDate();
        LocalTime horaActualBogota = ahoraBogota.toLocalTime();

        if (entity.getFecha().isBefore(hoyBogota)) {
            return "No es posible agendar citas en fechas pasadas.";
        }
        if (entity.getFecha().isEqual(hoyBogota) && !entity.getHora().isAfter(horaActualBogota)) {
            return "No es posible agendar citas en un horario que ya pasó.";
        }

        if (diasLibreRepository.tienenDiasAprobados(entity.getIdEmpleado(), entity.getFecha())) {
            return "El empleado seleccionado tiene día libre aprobado en la fecha indicada.";
        }

        LocalTime horaEntrada = empleado.getHoraEntrada();
        LocalTime horaSalida = empleado.getHoraSalida();
        if (horaEntrada == null || horaSalida == null || !horaEntrada.isBefore(horaSalida)) {
            return "El empleado no tiene un horario laboral válido configurado.";
        }

        int duracion = resolverDuracionServicio(servicio);
        int ini = aMinutos(entity.getHora());
        int fin = ini + duracion;
        int entradaMin = aMinutos(horaEntrada);
        int salidaMin = aMinutos(horaSalida);

        if (ini < entradaMin || fin > salidaMin) {
            return "El horario seleccionado está fuera de la jornada laboral del empleado ("
                    + horaEntrada.format(FMT_HH_MM) + " - " + horaSalida.format(FMT_HH_MM)
                    + ") considerando la duración de " + duracion + " min.";
        }

        LocalTime almIni = resolverAlmuerzoInicio(empleado);
        LocalTime almFin = resolverAlmuerzoFin(empleado);
        if (seSolapan(ini, fin, aMinutos(almIni), aMinutos(almFin))) {
            return "El horario seleccionado se cruza con el horario de almuerzo del empleado ("
                    + almIni.format(FMT_HH_MM) + " - " + almFin.format(FMT_HH_MM) + ").";
        }

        List<CitasEntity> citasDia = repository.findByEmpleadoAndFecha(entity.getIdEmpleado(), entity.getFecha());
        if (citasDia != null) {
            Map<Integer, Integer> cacheServicios = new HashMap<>();
            cacheServicios.put(entity.getIdServicio(), duracion);
            for (CitasEntity c : citasDia) {
                if (c == null || c.getHora() == null) {
                    continue;
                }
                if (idCitaExcluir != null && idCitaExcluir.equals(c.getId())) {
                    continue;
                }
                if (!citaOcupaCupo(c)) {
                    continue;
                }
                int oIni = aMinutos(c.getHora());
                int oFin = oIni + resolverDuracionCita(c, cacheServicios);
                if (seSolapan(ini, fin, oIni, oFin)) {
                    return "El empleado seleccionado ya tiene una cita que se cruza con el horario elegido.";
                }
            }
        }

        return null;
    }

    public synchronized CitasEntity crearCitaValidada(CitasEntity entity) {
        if (entity != null) {
            entity.setId(null);
        }
        String errorDisponibilidad = validarDisponibilidadPeluquero(entity, null);
        if (errorDisponibilidad != null) {
            throw new ApiException(HttpStatus.CONFLICT, errorDisponibilidad);
        }

        ServiciosEntity servicio = serviciosRepository.findById(entity.getIdServicio())
                .orElseThrow(() -> new ApiException(HttpStatus.CONFLICT, "El servicio seleccionado no existe o no está activo."));
        entity.setDuracionMinutos(resolverDuracionServicio(servicio));
        if (entity.getEstado() == null || entity.getEstado().isBlank()) {
            entity.setEstado("PENDIENTE");
        }
        return enriquecer(repository.save(entity));
    }

    public synchronized CitasEntity actualizarCitaValidada(Integer id, CitasEntity entity) {
        if (id == null || entity == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe indicar los datos de la cita a actualizar.");
        }
        Optional<CitasEntity> existenteOpt = repository.findById(id);
        if (existenteOpt.isEmpty()) {
            return null;
        }
        CitasEntity existente = existenteOpt.get();

        if (entity.getIdCliente() != null) {
            existente.setIdCliente(entity.getIdCliente());
        }
        if (entity.getIdEmpleado() != null) {
            existente.setIdEmpleado(entity.getIdEmpleado());
        }
        boolean servicioCambio = entity.getIdServicio() != null && !entity.getIdServicio().equals(existente.getIdServicio());
        if (entity.getIdServicio() != null) {
            existente.setIdServicio(entity.getIdServicio());
        }
        if (entity.getFecha() != null) {
            existente.setFecha(entity.getFecha());
        }
        if (entity.getHora() != null) {
            existente.setHora(entity.getHora());
        }
        if (entity.getObservaciones() != null) {
            existente.setObservaciones(entity.getObservaciones());
        }
        if (entity.getEstado() != null && !entity.getEstado().isBlank()) {
            String estadoNormalizado = entity.getEstado().trim().toUpperCase();
            if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Estado de cita inválido. Valores permitidos: PENDIENTE, ACEPTADA, RECHAZADA, EN ATENCION, COMPLETADA, CANCELADA.");
            }
            existente.setEstado(estadoNormalizado);
        }

        if (citaOcupaCupo(existente)) {
            String errorDisponibilidad = validarDisponibilidadPeluquero(existente, id);
            if (errorDisponibilidad != null) {
                throw new ApiException(HttpStatus.CONFLICT, errorDisponibilidad);
            }
        }

        if (servicioCambio || existente.getDuracionMinutos() == null) {
            ServiciosEntity srv = serviciosRepository.findById(existente.getIdServicio()).orElse(null);
            existente.setDuracionMinutos(resolverDuracionServicio(srv));
        }

        return enriquecer(repository.save(existente));
    }

    public CitasEntity save(CitasEntity entity) {
        if (entity.getEstado() == null || entity.getEstado().isBlank()) {
            entity.setEstado("PENDIENTE");
        }
        if (entity.getDuracionMinutos() == null && entity.getIdServicio() != null) {
            serviciosRepository.findById(entity.getIdServicio())
                    .ifPresent(s -> entity.setDuracionMinutos(resolverDuracionServicio(s)));
        }
        return enriquecer(repository.save(entity));
    }

    public CitasEntity update(CitasEntity entity) {
        if (entity.getId() != null && repository.existsById(entity.getId())) {
            return enriquecer(repository.save(entity));
        }
        return null;
    }

    public CitasEntity CambiarEstado(Integer id, String NuevoEstado) {
        String estadoNormalizado = NuevoEstado == null ? "" : NuevoEstado.trim().toUpperCase();
        if (!ESTADOS_VALIDOS.contains(estadoNormalizado)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Estado de cita inválido. Valores permitidos: PENDIENTE, ACEPTADA, RECHAZADA, EN ATENCION, COMPLETADA, CANCELADA.");
        }

        Optional<CitasEntity> citaOpt = repository.findById(id);
        if (citaOpt.isPresent()) {
            CitasEntity cita = citaOpt.get();
            cita.setEstado(estadoNormalizado);
            return enriquecer(repository.save(cita));
        }
        return null;
    }

    public void delete(Integer id) {
        repository.deleteById(id);
    }

    private LocalTime resolverAlmuerzoInicio(EmpleadosEntity empleado) {
        if (empleado != null && empleado.getHoraAlmuerzoInicio() != null && empleado.getHoraAlmuerzoFin() != null) {
            return empleado.getHoraAlmuerzoInicio();
        }
        return EmpleadosServices.ALMUERZO_INICIO_DEFECTO;
    }

    private LocalTime resolverAlmuerzoFin(EmpleadosEntity empleado) {
        if (empleado != null && empleado.getHoraAlmuerzoInicio() != null && empleado.getHoraAlmuerzoFin() != null) {
            return empleado.getHoraAlmuerzoFin();
        }
        return EmpleadosServices.ALMUERZO_FIN_DEFECTO;
    }

    private int resolverDuracionServicio(ServiciosEntity servicio) {
        if (servicio != null && servicio.getDuracionMinutos() != null && servicio.getDuracionMinutos() > 0) {
            return servicio.getDuracionMinutos();
        }
        return DURACION_DEFECTO_MINUTOS;
    }

    private int resolverDuracionCita(CitasEntity cita, Map<Integer, Integer> cacheServicios) {
        if (cita.getDuracionMinutos() != null && cita.getDuracionMinutos() > 0) {
            return cita.getDuracionMinutos();
        }
        Integer idServ = cita.getIdServicio();
        if (idServ == null) {
            return DURACION_DEFECTO_MINUTOS;
        }
        Integer cached = cacheServicios.get(idServ);
        if (cached != null) {
            return cached;
        }
        int duracion = serviciosRepository.findById(idServ)
                .map(this::resolverDuracionServicio)
                .orElse(DURACION_DEFECTO_MINUTOS);
        cacheServicios.put(idServ, duracion);
        return duracion;
    }

    private boolean citaOcupaCupo(CitasEntity cita) {
        if (cita.getEstado() == null) {
            return true;
        }
        String estadoNorm = cita.getEstado().trim().toUpperCase();
        return !ESTADOS_LIBERAN_CUPO.contains(estadoNorm);
    }

    private int aMinutos(LocalTime hora) {
        return hora.getHour() * 60 + hora.getMinute();
    }

    private boolean seSolapan(int iniA, int finA, int iniB, int finB) {
        return iniA < finB && iniB < finA;
    }

    private List<CitasEntity> enriquecerLista(List<CitasEntity> citas) {
        citas.forEach(this::enriquecer);
        return citas;
    }

    private CitasEntity enriquecer(CitasEntity cita) {
        if (cita == null) {
            return null;
        }
        if (cita.getIdCliente() != null) {
            usuariosRepository.findById(cita.getIdCliente()).ifPresent(cliente -> {
                cita.setNombreCliente(cliente.getNombre() + " " + cliente.getApellido());
                cita.setUsuarioCliente(cliente.getUser());
            });
        }
        if (cita.getIdEmpleado() != null) {
            empleadosRepository.findById(cita.getIdEmpleado()).ifPresent(emp -> {
                if (emp.getIdUsuario() != null) {
                    usuariosRepository.findById(emp.getIdUsuario()).ifPresent(u ->
                            cita.setNombreEmpleado(u.getNombre() + " " + u.getApellido()));
                }
            });
        }
        if (cita.getIdServicio() != null) {
            serviciosRepository.findById(cita.getIdServicio()).ifPresent(s ->
                    cita.setNombreServicio(s.getNombre()));
        }
        return cita;
    }
}
