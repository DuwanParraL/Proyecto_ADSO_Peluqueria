package com.sena.adso.peluqueria.adso.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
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
import com.sena.adso.peluqueria.adso.entidades.SolicitudesCambioEmpleadoEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.CitasRepository;
import com.sena.adso.peluqueria.adso.repositorios.DiasLibreRepository;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadoServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.RolesRepository;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.SolicitudesCambioEmpleadoRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@ExtendWith(MockitoExtension.class)
class SolicitudesAndCitasTest {

    @Mock
    private SolicitudesCambioEmpleadoRepository solicitudesRepository;
    @Mock
    private EmpleadosRepository empleadosRepository;
    @Mock
    private UsuariosRepository usuariosRepository;
    @Mock
    private RolesRepository rolesRepository;
    @Mock
    private CitasRepository citasRepository;
    @Mock
    private DiasLibreRepository diasLibreRepository;
    @Mock
    private ServiciosRepository serviciosRepository;
    @Mock
    private EmpleadoServiciosRepository empleadoServiciosRepository;

    private PermisosService permisosService;
    private EmpleadosServices empleadosServices;
    private SolicitudesCambioEmpleadoService solicitudesService;
    private CitasServices citasServices;

    @BeforeEach
    void setUp() {
        permisosService = new PermisosService(usuariosRepository, rolesRepository, empleadosRepository);
        empleadosServices = new EmpleadosServices(
                empleadosRepository, usuariosRepository, serviciosRepository, empleadoServiciosRepository);
        solicitudesService = new SolicitudesCambioEmpleadoService(
                solicitudesRepository, empleadosRepository, usuariosRepository,
                permisosService, empleadosServices, empleadoServiciosRepository);
        citasServices = new CitasServices(
                citasRepository, diasLibreRepository, empleadosRepository,
                usuariosRepository, serviciosRepository, empleadoServiciosRepository);
    }

    @Test
    void crearSolicitudNoModificaEmpleadoYQuedaPendiente() {
        UsuariosEntity empUser = new UsuariosEntity();
        empUser.setId(15);
        empUser.setNombre("Andrés");
        empUser.setApellido("Morales");
        empUser.setUser("andres_m");
        empUser.setId_roles(PermisosService.ROL_EMPLEADO);

        EmpleadosEntity empleado = new EmpleadosEntity();
        empleado.setId(3);
        empleado.setIdUsuario(15);
        empleado.setEspecialidades("Fade clásico");

        ServiciosEntity s1 = new ServiciosEntity();
        s1.setId(1);
        s1.setNombre("Fade clásico");
        ServiciosEntity s2 = new ServiciosEntity();
        s2.setId(5);
        s2.setNombre("Barba Spa");

        when(usuariosRepository.findById(15)).thenReturn(Optional.of(empUser));
        when(empleadosRepository.findByUsuario(15)).thenReturn(Optional.of(empleado));
        when(serviciosRepository.findAllById(anyIterable())).thenReturn(List.of(s1, s2));
        when(empleadoServiciosRepository.findByIdEmpleado(3)).thenReturn(List.of());
        when(solicitudesRepository.save(any(SolicitudesCambioEmpleadoEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        SolicitudesCambioEmpleadoEntity creada = solicitudesService.crearSolicitud(
                15, List.of(1, 5), "Certificación nueva");

        assertEquals("PENDIENTE", creada.getEstado());
        assertEquals("Fade clásico", creada.getEspecialidadesActuales());
        assertEquals("Fade clásico, Barba Spa", creada.getEspecialidadesPropuestas());
        assertEquals("1,5", creada.getServiciosIdsPropuestosCsv());
        verify(empleadosRepository, never()).save(any(EmpleadosEntity.class));
        verify(empleadoServiciosRepository, never()).saveAll(anyIterable());
    }

    @Test
    void resolverSolicitudAprobadaSincronizaServiciosYResumenEmpleado() {
        UsuariosEntity adminUser = new UsuariosEntity();
        adminUser.setId(1);
        adminUser.setId_roles(PermisosService.ROL_ADMIN);

        EmpleadosEntity empleado = new EmpleadosEntity();
        empleado.setId(3);
        empleado.setIdUsuario(15);
        empleado.setEspecialidades("Fade clásico");

        ServiciosEntity s1 = new ServiciosEntity();
        s1.setId(1);
        s1.setNombre("Fade clásico");
        ServiciosEntity s6 = new ServiciosEntity();
        s6.setId(6);
        s6.setNombre("Diseño de Cejas");

        SolicitudesCambioEmpleadoEntity solicitud = new SolicitudesCambioEmpleadoEntity();
        solicitud.setId(50);
        solicitud.setIdEmpleado(3);
        solicitud.setIdUsuario(15);
        solicitud.setEspecialidadesActuales("Fade clásico");
        solicitud.setEspecialidadesPropuestas("Fade clásico, Diseño de Cejas");
        solicitud.setServiciosIdsPropuestosCsv("1,6");
        solicitud.setEstado("PENDIENTE");

        when(usuariosRepository.findById(1)).thenReturn(Optional.of(adminUser));
        when(solicitudesRepository.findById(50)).thenReturn(Optional.of(solicitud));
        when(empleadosRepository.findById(3)).thenReturn(Optional.of(empleado));
        when(serviciosRepository.findAllById(anyIterable())).thenReturn(List.of(s1, s6));
        when(solicitudesRepository.save(any(SolicitudesCambioEmpleadoEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        SolicitudesCambioEmpleadoEntity resuelta = solicitudesService.resolverSolicitud(
                1, 50, "APROBADA", "Aprobado por admin");

        assertEquals("APROBADA", resuelta.getEstado());
        assertEquals("Fade clásico, Diseño de Cejas", empleado.getEspecialidades());
        verify(empleadoServiciosRepository).deleteByIdEmpleado(3);
        verify(empleadoServiciosRepository).saveAll(anyIterable());
        verify(empleadosRepository).save(empleado);
    }

    @Test
    void clienteNoPuedePasarValidacionDeAdminNiEmpleado() {
        UsuariosEntity cliente = new UsuariosEntity();
        cliente.setId(77);
        cliente.setId_roles(PermisosService.ROL_CLIENTE);

        when(usuariosRepository.findById(77)).thenReturn(Optional.of(cliente));

        ApiException exAdmin = assertThrows(ApiException.class, () -> permisosService.requerirAdmin(77));
        ApiException exEmp = assertThrows(ApiException.class, () -> permisosService.requerirEmpleado(77));

        assertEquals(HttpStatus.FORBIDDEN, exAdmin.getStatus());
        assertEquals(HttpStatus.FORBIDDEN, exEmp.getStatus());
    }

    @Test
    void citasServicesSoportaAceptadaYRechazadaYRechazaEstadosInvalidos() {
        CitasEntity cita = new CitasEntity();
        cita.setId(8);
        cita.setEstado("PENDIENTE");

        when(citasRepository.findById(8)).thenReturn(Optional.of(cita));
        when(citasRepository.save(any(CitasEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        CitasEntity aceptada = citasServices.CambiarEstado(8, "aceptada");
        assertEquals("ACEPTADA", aceptada.getEstado());

        CitasEntity rechazada = citasServices.CambiarEstado(8, "RECHAZADA");
        assertEquals("RECHAZADA", rechazada.getEstado());

        ApiException ex = assertThrows(ApiException.class, () -> citasServices.CambiarEstado(8, "INVENTADO"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void soloClientePuedeAgendarCitas() {
        UsuariosEntity cliente = new UsuariosEntity();
        cliente.setId(30);
        cliente.setId_roles(PermisosService.ROL_CLIENTE);

        UsuariosEntity empleado = new UsuariosEntity();
        empleado.setId(31);
        empleado.setId_roles(PermisosService.ROL_EMPLEADO);

        UsuariosEntity admin = new UsuariosEntity();
        admin.setId(32);
        admin.setId_roles(PermisosService.ROL_ADMIN);

        when(usuariosRepository.findById(30)).thenReturn(Optional.of(cliente));
        when(usuariosRepository.findById(31)).thenReturn(Optional.of(empleado));
        when(usuariosRepository.findById(32)).thenReturn(Optional.of(admin));

        UsuariosEntity validado = permisosService.requerirClienteParaAgendar(30);
        assertEquals(30, validado.getId());

        ApiException exEmp = assertThrows(ApiException.class, () -> permisosService.requerirClienteParaAgendar(31));
        assertEquals(HttpStatus.FORBIDDEN, exEmp.getStatus());
        assertEquals("Solo los clientes pueden agendar citas.", exEmp.getMessage());

        ApiException exAdmin = assertThrows(ApiException.class, () -> permisosService.requerirClienteParaAgendar(32));
        assertEquals(HttpStatus.FORBIDDEN, exAdmin.getStatus());
        assertEquals("Solo los clientes pueden agendar citas.", exAdmin.getMessage());

        ApiException exAnon = assertThrows(ApiException.class, () -> permisosService.requerirClienteParaAgendar(null));
        assertEquals(HttpStatus.UNAUTHORIZED, exAnon.getStatus());
    }

    @Test
    void validarDisponibilidadRechazaSiEmpleadoNoOfreceElServicio() {
        ServiciosEntity servicio = new ServiciosEntity();
        servicio.setId(2);
        servicio.setNombre("Corte Fade");
        servicio.setDuracionMinutos(30);
        servicio.setEstado(true);

        EmpleadosEntity empleado = new EmpleadosEntity();
        empleado.setId(3);
        empleado.setActivo(true);
        empleado.setHoraEntrada(LocalTime.of(8, 0));
        empleado.setHoraSalida(LocalTime.of(18, 0));

        when(usuariosRepository.existsById(1)).thenReturn(true);
        when(serviciosRepository.findById(2)).thenReturn(Optional.of(servicio));
        when(empleadosRepository.findById(3)).thenReturn(Optional.of(empleado));
        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(3, 2)).thenReturn(false);

        CitasEntity cita = new CitasEntity();
        cita.setIdCliente(1);
        cita.setIdServicio(2);
        cita.setIdEmpleado(3);
        cita.setFecha(LocalDate.now().plusDays(1));
        cita.setHora(LocalTime.of(10, 0));

        String error = citasServices.validarDisponibilidadPeluquero(cita);
        assertEquals("El empleado seleccionado no ofrece este servicio.", error);

        when(empleadoServiciosRepository.existsByIdEmpleadoAndIdServicio(3, 2)).thenReturn(true);
        when(diasLibreRepository.tienenDiasAprobados(3, cita.getFecha())).thenReturn(false);
        when(citasRepository.findByEmpleadoAndFecha(3, cita.getFecha())).thenReturn(List.of());

        assertNull(citasServices.validarDisponibilidadPeluquero(cita));
    }

    @Test
    void empleadosPorServicioDevuelveSoloActivosAsignados() {
        EmpleadosEntity activo = new EmpleadosEntity();
        activo.setId(1);
        activo.setActivo(true);
        EmpleadosEntity inactivo = new EmpleadosEntity();
        inactivo.setId(2);
        inactivo.setActivo(false);

        when(serviciosRepository.existsById(4)).thenReturn(true);
        when(empleadoServiciosRepository.findEmpleadoIdsByIdServicio(4)).thenReturn(List.of(1, 2));
        when(empleadosRepository.findAllById(List.of(1, 2))).thenReturn(List.of(activo, inactivo));

        List<EmpleadosEntity> compatibles = empleadosServices.getActivosPorServicio(4);
        assertEquals(1, compatibles.size());
        assertEquals(1, compatibles.get(0).getId());
    }
}
