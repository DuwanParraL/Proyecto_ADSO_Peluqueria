package com.sena.adso.peluqueria.adso.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.sena.adso.peluqueria.adso.entidades.EmpleadosEntity;
import com.sena.adso.peluqueria.adso.entidades.RolesEntity;
import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadoServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.EmpleadosRepository;
import com.sena.adso.peluqueria.adso.repositorios.RolesRepository;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@ExtendWith(MockitoExtension.class)
class UsuariosServicesTest {

    @Mock
    private UsuariosRepository usuariosRepository;

    @Mock
    private EmpleadosRepository empleadosRepository;

    @Mock
    private RolesRepository rolesRepository;

    @Mock
    private ServiciosRepository serviciosRepository;

    @Mock
    private EmpleadoServiciosRepository empleadoServiciosRepository;

    private PasswordService passwordService;
    private PermisosService permisosService;
    private EmpleadosServices empleadosServices;
    private UsuariosServices usuariosServices;

    @BeforeEach
    void setUp() {
        passwordService = new PasswordService();
        permisosService = new PermisosService(usuariosRepository, rolesRepository, empleadosRepository);
        empleadosServices = new EmpleadosServices(
                empleadosRepository, usuariosRepository, serviciosRepository, empleadoServiciosRepository);
        usuariosServices = new UsuariosServices(
                usuariosRepository, passwordService, empleadosRepository, permisosService, empleadosServices);
    }

    @Test
    void registrarClientePublicoFuerzaRolClienteYHasheaPassword() {
        UsuariosEntity entrada = new UsuariosEntity();
        entrada.setNombre("Carlos");
        entrada.setApellido("Pérez");
        entrada.setIdentification("123456");
        entrada.setCorreo("carlos@gmail.com");
        entrada.setUser("carlos_p");
        entrada.setPassword("clave123");
        entrada.setId_roles(3); // Intento de escalación que debe ser ignorado

        when(usuariosRepository.findByUserIgnoreCase("carlos_p")).thenReturn(Optional.empty());
        when(usuariosRepository.findByCorreoIgnoreCase("carlos@gmail.com")).thenReturn(Optional.empty());
        when(usuariosRepository.save(any(UsuariosEntity.class))).thenAnswer(inv -> {
            UsuariosEntity u = inv.getArgument(0);
            u.setId(10);
            return u;
        });
        RolesEntity rolCliente = new RolesEntity();
        rolCliente.setId(1);
        rolCliente.setNombre("CLIENTE");
        when(rolesRepository.findById(1)).thenReturn(Optional.of(rolCliente));
        when(empleadosRepository.findByUsuario(10)).thenReturn(Optional.empty());

        UsuariosEntity guardado = usuariosServices.registrarClientePublico(entrada);

        assertEquals(PermisosService.ROL_CLIENTE, guardado.getId_roles());
        assertEquals("CLIENTE", guardado.getRolNombre());
        assertTrue(passwordService.isHashed(guardado.getPassword()));
        assertTrue(passwordService.matches("clave123", guardado.getPassword()));
        assertNotEquals("clave123", guardado.getPassword());
    }

    @Test
    void registrarFallaConConflictSiUsuarioYaExiste() {
        UsuariosEntity entrada = new UsuariosEntity();
        entrada.setNombre("Ana");
        entrada.setApellido("Ruiz");
        entrada.setIdentification("987654");
        entrada.setCorreo("ana@gmail.com");
        entrada.setUser("ana_r");
        entrada.setPassword("clave123");

        UsuariosEntity existente = new UsuariosEntity();
        existente.setId(5);
        existente.setUser("ana_r");

        when(usuariosRepository.findByUserIgnoreCase("ana_r")).thenReturn(Optional.of(existente));

        ApiException ex = assertThrows(ApiException.class, () -> usuariosServices.registrarClientePublico(entrada));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void registrarFallaConConflictSiCorreoYaExiste() {
        UsuariosEntity entrada = new UsuariosEntity();
        entrada.setNombre("Ana");
        entrada.setApellido("Ruiz");
        entrada.setIdentification("987654");
        entrada.setCorreo("ana@gmail.com");
        entrada.setUser("ana_nueva");
        entrada.setPassword("clave123");

        UsuariosEntity existente = new UsuariosEntity();
        existente.setId(6);
        existente.setCorreo("ana@gmail.com");

        when(usuariosRepository.findByUserIgnoreCase("ana_nueva")).thenReturn(Optional.empty());
        when(usuariosRepository.findByCorreoIgnoreCase("ana@gmail.com")).thenReturn(Optional.of(existente));

        ApiException ex = assertThrows(ApiException.class, () -> usuariosServices.registrarClientePublico(entrada));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void crearCuentaPorAdminEmpleadoCreaUsuarioPerfilYServiciosReales() {
        ServiciosEntity s1 = new ServiciosEntity();
        s1.setId(1);
        s1.setNombre("Corte Clásico");

        ServiciosEntity s2 = new ServiciosEntity();
        s2.setId(5);
        s2.setNombre("Barba Spa");

        when(usuariosRepository.findByUserIgnoreCase("laura_emp")).thenReturn(Optional.empty());
        when(usuariosRepository.findByCorreoIgnoreCase("laura@urbanlook.com")).thenReturn(Optional.empty());
        when(usuariosRepository.save(any(UsuariosEntity.class))).thenAnswer(inv -> {
            UsuariosEntity u = inv.getArgument(0);
            u.setId(22);
            return u;
        });
        when(serviciosRepository.findAllById(anyIterable())).thenReturn(List.of(s1, s2));
        when(empleadosRepository.save(any(EmpleadosEntity.class))).thenAnswer(inv -> {
            EmpleadosEntity e = inv.getArgument(0);
            e.setId(7);
            return e;
        });
        when(empleadosRepository.findById(7)).thenAnswer(inv -> {
            EmpleadosEntity e = new EmpleadosEntity();
            e.setId(7);
            e.setIdUsuario(22);
            e.setEspecialidades("Corte Clásico, Barba Spa");
            return Optional.of(e);
        });

        Map<String, Object> payload = Map.of(
                "id_roles", 2,
                "nombre", "Laura",
                "apellido", "Gómez",
                "identification", "1098765",
                "correo", "laura@urbanlook.com",
                "user", "laura_emp",
                "password", "secreta12",
                "serviciosIds", List.of(1, 5),
                "telefono", "3180001122"
        );

        Map<String, Object> resultado = usuariosServices.crearCuentaPorAdmin(payload);

        UsuariosEntity u = (UsuariosEntity) resultado.get("usuario");
        EmpleadosEntity e = (EmpleadosEntity) resultado.get("empleado");

        assertNotNull(u);
        assertNotNull(e);
        assertEquals(2, u.getId_roles());
        assertEquals(22, e.getIdUsuario());
        assertEquals("Corte Clásico, Barba Spa", e.getEspecialidades());
        verify(empleadoServiciosRepository).saveAll(anyIterable());
    }

    @Test
    void crearCuentaPorAdminEmpleadoFallaSiNoTieneServiciosSeleccionados() {
        when(usuariosRepository.findByUserIgnoreCase("sin_servicios")).thenReturn(Optional.empty());
        when(usuariosRepository.findByCorreoIgnoreCase("sin@urbanlook.com")).thenReturn(Optional.empty());
        when(usuariosRepository.save(any(UsuariosEntity.class))).thenAnswer(inv -> {
            UsuariosEntity u = inv.getArgument(0);
            u.setId(33);
            return u;
        });

        Map<String, Object> payload = Map.of(
                "id_roles", 2,
                "nombre", "Pedro",
                "apellido", "López",
                "identification", "223344",
                "correo", "sin@urbanlook.com",
                "user", "sin_servicios",
                "password", "clave123"
        );

        ApiException ex = assertThrows(ApiException.class, () -> usuariosServices.crearCuentaPorAdmin(payload));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }
}
