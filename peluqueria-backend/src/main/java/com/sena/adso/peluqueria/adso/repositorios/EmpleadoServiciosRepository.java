package com.sena.adso.peluqueria.adso.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.adso.peluqueria.adso.entidades.EmpleadoServiciosEntity;

public interface EmpleadoServiciosRepository extends JpaRepository<EmpleadoServiciosEntity, Integer> {

    List<EmpleadoServiciosEntity> findByIdEmpleado(Integer idEmpleado);

    List<EmpleadoServiciosEntity> findByIdServicio(Integer idServicio);

    boolean existsByIdEmpleadoAndIdServicio(Integer idEmpleado, Integer idServicio);

    void deleteByIdEmpleado(Integer idEmpleado);

    @Query("SELECT es.idEmpleado FROM EmpleadoServiciosEntity es WHERE es.idServicio = :idServicio")
    List<Integer> findEmpleadoIdsByIdServicio(@Param("idServicio") Integer idServicio);
}
