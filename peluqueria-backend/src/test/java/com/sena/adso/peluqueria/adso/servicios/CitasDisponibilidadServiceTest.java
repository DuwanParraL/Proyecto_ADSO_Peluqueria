package com.sena.adso.peluqueria.adso.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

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

@ExtendWith(MockitoExtension.class)
class CitasDisponibilidadServiceTest {

    private static final ZoneId BOGOTA = ZoneId.of("America/Bogota");
    private static final LocalDate HOY_FIJO = LocalDate.of(2026, 6, 15);
    private static final LocalDate MANANA_FIJO = LocalDate.of(2026, 6, 16);

    @Mock
    private CitasRepository citasRepository;
    @Mock
    private DiasLibreRepository diasLibreRepository;
    @Mock
    private EmpleadosRepository empleadosRepository;
    @Mock
    private UsuariosRepository usuariosRepository;
    @Mock
    private ServiciosRepository serviciosRepository;
    @Mock
    private EmpleadoServiciosRepository empleadoServiciosRepository;

    private CitasServices citasServices;
    private EmpleadosServices empleadosServices;

    @BeforeEach
    void setUp() {
        Clock relojBogota = Clock.fixed(
                ZonedDateTime.of(HOY_FIJO, LocalTime.of(10, 10), BOGOTA).toInstant(),
                BOGOTA);
        citasServices = new CitasServices(
                citasRepository, diasLibreRepository, empleadosRepository,
                usuariosRepository, serviciosRepository, empleadoServiciosRepository, relojBogota);
        empleadosServices = new EmpleadosServices(
                empleadosRepository, usuariosRepository, serviciosRepository, empleadoServiciosRepository);
    }

    private ServiciosEntity crearServicio(int id, int duracion) {
        ServiciosEntity s = new ServiciosEntity();
        s.setId(id);
        s.setNombre("Servicio " + id);
        s.setDuracionMinutos(duracion);
        s.setEstado(true);
        return s;
    }

    private EmpleadosEntity crearEmpleado(int id, LocalTime entrada, LocalTime salida, LocalTime almIni, LocalTime almFin) {
        EmpleadosEntity emp = new EmpleadosEntity();
        emp.setId(id);
        emp.setIdUsuario(100 + id);
        emp.setActivo(true);
        emp.setHoraEntrada(entrada);
        emp.setHoraSalida(salida);
        emp.setHoraAlmuerzoInicio(almIni);
        emp.setHoraAlmuerzoFin(almFin);
        return emp;
    }

    @SuppressWarnings("unchecked")
    @Test
    void calculaRejillaDe15MinutosYCorteEstrictoContraHoraSalida() {
        ServiciosEntity s45 = crearServicio(1, 45);
        EmpleadosEntity emp = crearEmpleado(5, LocalTime.of(8, 0), LocalTime.of(10, 0), LocalTime.of(9, 0), LocalTime.of(9, 15));

        when(serviciosRepository.findById(1)).thenReturn(Optional.of(s45));
        when(empleadosRepository.findById(5)).thenReturn(Optional.of(emp));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(5, 1)).thenReturn(true);
        when(diasLibreRepository.tienenDiasAprobados(5, MANANA_FIJO)).thenReturn(false);
        when(citasRepository.findByEmpleadoAndFecha(5, MANANA_FIJO)).thenReturn(List.of());

        Map<String, Object> resp = citasServices.obtenerDisponibilidad(5, MANANA_FIJO, 1);
        assertTrue(Boolean.TRUE.equals(resp.get("disponible")));

        List<Map<String, String>> bloques = (List<Map<String, String>>) resp.get("bloques");
        List<String> inicios = bloques.stream().map(b -> b.get("horaInicio")).toList();

        // 08:00-08:45 y 08:15-09:00 caben antes de 09:00; 08:30 y 08:45 cruzan [09:00,09:15);
        // 09:15-10:00 cabe justo hasta horaSalida=10:00; 09:30 pasaría de 10:00.
        assertEquals(List.of("08:00", "08:15", "09:15"), inicios);
        assertEquals("09:15 - 10:00", bloques.get(2).get("etiqueta"));
        assertEquals("MANANA", bloques.get(2).get("periodo"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void detectaSolapamientoConCitasActivasYLiberaCuandoEstadoEsCanceladaORechazada() {
        ServiciosEntity s60 = crearServicio(2, 60);
        EmpleadosEntity emp = crearEmpleado(6, LocalTime.of(9, 0), LocalTime.of(12, 0), LocalTime.of(11, 30), LocalTime.of(12, 0));

        CitasEntity citaActiva = new CitasEntity();
        citaActiva.setId(10);
        citaActiva.setIdEmpleado(6);
        citaActiva.setIdServicio(2);
        citaActiva.setFecha(MANANA_FIJO);
        citaActiva.setHora(LocalTime.of(10, 0));
        citaActiva.setDuracionMinutos(45);
        citaActiva.setEstado("ACEPTADA");

        CitasEntity citaCancelada = new CitasEntity();
        citaCancelada.setId(11);
        citaCancelada.setIdEmpleado(6);
        citaCancelada.setIdServicio(2);
        citaCancelada.setFecha(MANANA_FIJO);
        citaCancelada.setHora(LocalTime.of(9, 0));
        citaCancelada.setDuracionMinutos(30);
        citaCancelada.setEstado("CANCELADA");

        CitasEntity citaRechazada = new CitasEntity();
        citaRechazada.setId(12);
        citaRechazada.setIdEmpleado(6);
        citaRechazada.setIdServicio(2);
        citaRechazada.setFecha(MANANA_FIJO);
        citaRechazada.setHora(LocalTime.of(9, 30));
        citaRechazada.setDuracionMinutos(30);
        citaRechazada.setEstado("RECHAZADA");

        when(serviciosRepository.findById(2)).thenReturn(Optional.of(s60));
        when(empleadosRepository.findById(6)).thenReturn(Optional.of(emp));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(6, 2)).thenReturn(true);
        when(diasLibreRepository.tienenDiasAprobados(6, MANANA_FIJO)).thenReturn(false);
        when(citasRepository.findByEmpleadoAndFecha(6, MANANA_FIJO))
                .thenReturn(List.of(citaActiva, citaCancelada, citaRechazada));

        Map<String, Object> resp = citasServices.obtenerDisponibilidad(6, MANANA_FIJO, 2);
        List<Map<String, String>> bloques = (List<Map<String, String>>) resp.get("bloques");
        List<String> inicios = bloques.stream().map(b -> b.get("horaInicio")).toList();

        // 09:00-10:00 no se cruza con [10:00,10:45), y 09:00 estaba ocupado solo por CANCELADA/RECHAZADA.
        // 09:15..10:30 cruzan [10:00,10:45). Desde 10:45+60=11:45 cruza almuerzo [11:30,12:00).
        assertEquals(List.of("09:00"), inicios);

        // Validar rechazo directo por solapamiento parcial y aceptación excluyendo propia cita
        when(usuariosRepository.existsById(1)).thenReturn(true);
        CitasEntity nuevaSolapada = new CitasEntity();
        nuevaSolapada.setIdCliente(1);
        nuevaSolapada.setIdEmpleado(6);
        nuevaSolapada.setIdServicio(2);
        nuevaSolapada.setFecha(MANANA_FIJO);
        nuevaSolapada.setHora(LocalTime.of(10, 15));

        assertNotNull(citasServices.validarDisponibilidadPeluquero(nuevaSolapada));

        // Al actualizar la propia cita #10 cambiando servicio a 30 min a las 10:00, debe permitirlo excluyendo #10
        ServiciosEntity s30 = crearServicio(3, 30);
        when(serviciosRepository.findById(3)).thenReturn(Optional.of(s30));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(6, 3)).thenReturn(true);

        CitasEntity edicionPropia = new CitasEntity();
        edicionPropia.setIdCliente(1);
        edicionPropia.setIdEmpleado(6);
        edicionPropia.setIdServicio(3);
        edicionPropia.setFecha(MANANA_FIJO);
        edicionPropia.setHora(LocalTime.of(10, 0));

        assertNull(citasServices.validarDisponibilidadPeluquero(edicionPropia, 10));
    }

    @SuppressWarnings("unchecked")
    @Test
    void aplicaRespaldoDeAlmuerzo12A13YDescartaCruceConAlmuerzo() {
        ServiciosEntity s30 = crearServicio(1, 30);
        // Empleado histórico con horaAlmuerzoInicio y horaAlmuerzoFin en null
        EmpleadosEntity emp = crearEmpleado(7, LocalTime.of(11, 30), LocalTime.of(14, 0), null, null);

        when(serviciosRepository.findById(1)).thenReturn(Optional.of(s30));
        when(empleadosRepository.findById(7)).thenReturn(Optional.of(emp));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(7, 1)).thenReturn(true);
        when(diasLibreRepository.tienenDiasAprobados(7, MANANA_FIJO)).thenReturn(false);
        when(citasRepository.findByEmpleadoAndFecha(7, MANANA_FIJO)).thenReturn(List.of());

        Map<String, Object> resp = citasServices.obtenerDisponibilidad(7, MANANA_FIJO, 1);
        assertEquals("12:00", resp.get("horaAlmuerzoInicio"));
        assertEquals("13:00", resp.get("horaAlmuerzoFin"));

        List<Map<String, String>> bloques = (List<Map<String, String>>) resp.get("bloques");
        List<String> inicios = bloques.stream().map(b -> b.get("horaInicio")).toList();
        assertEquals(List.of("11:30", "13:00", "13:15", "13:30"), inicios);
        assertEquals("MANANA", bloques.get(0).get("periodo"));
        assertEquals("TARDE", bloques.get(1).get("periodo"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void descartaTodoElDiaCuandoHayDiaLibreAprobado() {
        ServiciosEntity s30 = crearServicio(1, 30);
        EmpleadosEntity emp = crearEmpleado(8, LocalTime.of(8, 0), LocalTime.of(18, 0), LocalTime.of(12, 0), LocalTime.of(13, 0));

        when(serviciosRepository.findById(1)).thenReturn(Optional.of(s30));
        when(empleadosRepository.findById(8)).thenReturn(Optional.of(emp));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(8, 1)).thenReturn(true);
        when(diasLibreRepository.tienenDiasAprobados(8, MANANA_FIJO)).thenReturn(true);

        Map<String, Object> resp = citasServices.obtenerDisponibilidad(8, MANANA_FIJO, 1);
        assertFalse(Boolean.TRUE.equals(resp.get("disponible")));
        assertTrue(((List<?>) resp.get("bloques")).isEmpty());
        assertEquals("El empleado tiene día libre aprobado en la fecha seleccionada.", resp.get("motivo"));
    }

    @SuppressWarnings("unchecked")
    @Test
    void descartaFechasPasadasYHorasPasadasEnZonaAmericaBogota() {
        ServiciosEntity s30 = crearServicio(1, 30);
        EmpleadosEntity emp = crearEmpleado(9, LocalTime.of(9, 0), LocalTime.of(11, 30), LocalTime.of(11, 0), LocalTime.of(11, 30));

        when(serviciosRepository.findById(1)).thenReturn(Optional.of(s30));
        when(empleadosRepository.findById(9)).thenReturn(Optional.of(emp));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(9, 1)).thenReturn(true);

        // Fecha pasada
        Map<String, Object> respAyer = citasServices.obtenerDisponibilidad(9, HOY_FIJO.minusDays(1), 1);
        assertFalse(Boolean.TRUE.equals(respAyer.get("disponible")));
        assertEquals("No es posible agendar citas en fechas pasadas.", respAyer.get("motivo"));

        // Hoy siendo 10:10 en America/Bogota -> 10:00 descartado, 10:15 y 10:30 disponibles
        when(diasLibreRepository.tienenDiasAprobados(9, HOY_FIJO)).thenReturn(false);
        when(citasRepository.findByEmpleadoAndFecha(9, HOY_FIJO)).thenReturn(List.of());

        Map<String, Object> respHoy = citasServices.obtenerDisponibilidad(9, HOY_FIJO, 1);
        List<Map<String, String>> bloques = (List<Map<String, String>>) respHoy.get("bloques");
        List<String> inicios = bloques.stream().map(b -> b.get("horaInicio")).toList();
        assertEquals(List.of("10:15", "10:30"), inicios);

        // Validar rechazo en POST si intentan enviar 10:00 hoy
        when(usuariosRepository.existsById(1)).thenReturn(true);
        CitasEntity citaPasada = new CitasEntity();
        citaPasada.setIdCliente(1);
        citaPasada.setIdEmpleado(9);
        citaPasada.setIdServicio(1);
        citaPasada.setFecha(HOY_FIJO);
        citaPasada.setHora(LocalTime.of(10, 0));

        ApiException ex = assertThrows(ApiException.class, () -> citasServices.crearCitaValidada(citaPasada));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @SuppressWarnings("unchecked")
    @Test
    void congelaDuracionMinutosAlCrearCitaYLaRespetaSiCambiaElServicio() {
        ServiciosEntity srv = crearServicio(4, 60);
        EmpleadosEntity emp = crearEmpleado(10, LocalTime.of(8, 0), LocalTime.of(12, 0), LocalTime.of(11, 30), LocalTime.of(12, 0));

        when(usuariosRepository.existsById(1)).thenReturn(true);
        when(serviciosRepository.findById(4)).thenReturn(Optional.of(srv));
        when(empleadosRepository.findById(10)).thenReturn(Optional.of(emp));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(10, 4)).thenReturn(true);
        when(diasLibreRepository.tienenDiasAprobados(10, MANANA_FIJO)).thenReturn(false);
        when(citasRepository.findByEmpleadoAndFecha(10, MANANA_FIJO)).thenReturn(List.of());
        when(citasRepository.save(any(CitasEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        CitasEntity nueva = new CitasEntity();
        nueva.setIdCliente(1);
        nueva.setIdEmpleado(10);
        nueva.setIdServicio(4);
        nueva.setFecha(MANANA_FIJO);
        nueva.setHora(LocalTime.of(9, 0));

        CitasEntity guardada = citasServices.crearCitaValidada(nueva);
        assertEquals(60, guardada.getDuracionMinutos());

        // Simulamos que luego el administrador reduce el servicio a 15 minutos
        srv.setDuracionMinutos(15);
        when(citasRepository.findByEmpleadoAndFecha(10, MANANA_FIJO)).thenReturn(List.of(guardada));

        Map<String, Object> resp = citasServices.obtenerDisponibilidad(10, MANANA_FIJO, 4);
        List<Map<String, String>> bloques = (List<Map<String, String>>) resp.get("bloques");
        List<String> inicios = bloques.stream().map(b -> b.get("horaInicio")).toList();

        // Aunque el servicio ahora dure 15 min, la cita guardada sigue bloqueando [09:00, 10:00)
        assertFalse(inicios.contains("09:15"));
        assertFalse(inicios.contains("09:45"));
        assertTrue(inicios.contains("10:00"));
    }

    @Test
    void validaHorariosDeJornadaYAlmuerzoEnEmpleadosServices() {
        EmpleadosEntity almuerzoFuera = crearEmpleado(1, LocalTime.of(9, 0), LocalTime.of(17, 0), LocalTime.of(8, 30), LocalTime.of(9, 30));
        ApiException exFuera = assertThrows(ApiException.class,
                () -> empleadosServices.validarYNormalizarHorarios(almuerzoFuera, true));
        assertEquals(HttpStatus.BAD_REQUEST, exFuera.getStatus());

        EmpleadosEntity almuerzoInvertido = crearEmpleado(2, LocalTime.of(9, 0), LocalTime.of(17, 0), LocalTime.of(13, 0), LocalTime.of(12, 0));
        ApiException exInv = assertThrows(ApiException.class,
                () -> empleadosServices.validarYNormalizarHorarios(almuerzoInvertido, true));
        assertEquals(HttpStatus.BAD_REQUEST, exInv.getStatus());

        EmpleadosEntity jornadaInvertida = crearEmpleado(3, LocalTime.of(18, 0), LocalTime.of(9, 0), LocalTime.of(12, 0), LocalTime.of(13, 0));
        ApiException exJor = assertThrows(ApiException.class,
                () -> empleadosServices.validarYNormalizarHorarios(jornadaInvertida, true));
        assertEquals(HttpStatus.BAD_REQUEST, exJor.getStatus());

        EmpleadosEntity sinAlmuerzo = crearEmpleado(4, LocalTime.of(8, 0), LocalTime.of(17, 0), null, null);
        empleadosServices.validarYNormalizarHorarios(sinAlmuerzo, true);
        assertEquals(LocalTime.of(12, 0), sinAlmuerzo.getHoraAlmuerzoInicio());
        assertEquals(LocalTime.of(13, 0), sinAlmuerzo.getHoraAlmuerzoFin());
    }
}
