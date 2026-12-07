package com.sena.adso.peluqueria.adso.configuracion;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.sena.adso.peluqueria.adso.servicios.RolesServices;

@Component
public class RolesInitializer implements ApplicationRunner {

    private final RolesServices rolesServices;

    public RolesInitializer(RolesServices rolesServices) {
        this.rolesServices = rolesServices;
    }

    @Override
    public void run(ApplicationArguments args) {
        rolesServices.asegurarRolesBase();
    }
}
