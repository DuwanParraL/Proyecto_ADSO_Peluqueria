package com.sena.adso.peluqueria.adso.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sena.adso.peluqueria.adso.entidades.SolicitudesCambioEmpleadoEntity;

public interface SolicitudesCambioEmpleadoRepository extends JpaRepository<SolicitudesCambioEmpleadoEntity, Integer> {

    List<SolicitudesCambioEmpleadoEntity> findAllByOrderByFechaSolicitudDesc();

    List<SolicitudesCambioEmpleadoEntity> findByEstadoOrderByFechaSolicitudDesc(String estado);

    List<SolicitudesCambioEmpleadoEntity> findByIdEmpleadoOrderByFechaSolicitudDesc(Integer idEmpleado);

    long countByEstado(String estado);
}
