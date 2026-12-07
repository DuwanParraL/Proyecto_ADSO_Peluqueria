package com.sena.adso.peluqueria.adso.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sena.adso.peluqueria.adso.entidades.ServiciosEntity;
import com.sena.adso.peluqueria.adso.repositorios.ServiciosRepository;

@ExtendWith(MockitoExtension.class)
class ServiciosServicesTest {

    @Mock
    private ServiciosRepository repository;

    private ServiciosServices serviciosServices;
    private List<ServiciosEntity> bdSimulada;
    private int secuenciaId;

    @BeforeEach
    void setUp() {
        serviciosServices = new ServiciosServices(repository);
        bdSimulada = new ArrayList<>();
        secuenciaId = 1;

        when(repository.findAll()).thenAnswer(inv -> bdSimulada);
        when(repository.save(any(ServiciosEntity.class))).thenAnswer(inv -> {
            ServiciosEntity s = inv.getArgument(0);
            if (s.getId() == null) {
                s.setId(secuenciaId++);
                bdSimulada.add(s);
            }
            return s;
        });
    }

    @Test
    void sincronizarCatalogoInsertaLosNueveServiciosOficialesCuandoEstaVacio() {
        serviciosServices.sincronizarCatalogoOficial();

        long activos = bdSimulada.stream().filter(s -> Boolean.TRUE.equals(s.getEstado())).count();
        assertEquals(9, bdSimulada.size());
        assertEquals(9, activos);
        assertTrue(bdSimulada.stream().allMatch(s -> s.getCategoria() != null && !s.getCategoria().isBlank()));
    }

    @Test
    void sincronizarCatalogoEsIdempotenteYDesactivaServiciosObsoletosSinBorrarlos() {
        ServiciosEntity existenteSinTilde = new ServiciosEntity();
        existenteSinTilde.setId(10);
        existenteSinTilde.setNombre("corte clasico + barba");
        existenteSinTilde.setDescripcion("Vieja desc");
        existenteSinTilde.setPrecio(1000.0);
        existenteSinTilde.setPrecioPromocion(1000.0);
        existenteSinTilde.setDuracionMinutos(10);
        existenteSinTilde.setEstado(true);

        ServiciosEntity pruebaViejo = new ServiciosEntity();
        pruebaViejo.setId(99);
        pruebaViejo.setNombre("Servicio Prueba Borrable");
        pruebaViejo.setDescripcion("Test");
        pruebaViejo.setPrecio(5000.0);
        pruebaViejo.setPrecioPromocion(5000.0);
        pruebaViejo.setDuracionMinutos(15);
        pruebaViejo.setEstado(true);

        bdSimulada.add(existenteSinTilde);
        bdSimulada.add(pruebaViejo);
        secuenciaId = 100;

        serviciosServices.sincronizarCatalogoOficial();
        serviciosServices.sincronizarCatalogoOficial(); // Segunda ejecución idempotente

        assertEquals(10, existenteSinTilde.getId());
        assertEquals("Corte Clásico + Barba", existenteSinTilde.getNombre());
        assertEquals("Combos", existenteSinTilde.getCategoria());
        assertEquals(29750.0, existenteSinTilde.getPrecioPromocion());
        assertTrue(Boolean.TRUE.equals(existenteSinTilde.getEstado()));

        // El servicio de prueba viejo permanece en BD pero desactivado (estado = false)
        assertFalse(Boolean.TRUE.equals(pruebaViejo.getEstado()));
        long activos = bdSimulada.stream().filter(s -> Boolean.TRUE.equals(s.getEstado())).count();
        assertEquals(9, activos);
    }
}
