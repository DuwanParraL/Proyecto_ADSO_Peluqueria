package com.sena.adso.peluqueria.adso.configuracion;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.sena.adso.peluqueria.adso.servicios.ServiciosServices;

@Component
public class CatalogoServiciosInitializer implements ApplicationRunner {

    private final ServiciosServices serviciosServices;

    public CatalogoServiciosInitializer(ServiciosServices serviciosServices) {
        this.serviciosServices = serviciosServices;
    }

    @Override
    public void run(ApplicationArguments args) {
        serviciosServices.sincronizarCatalogoOficial();
    }
}
