package com.sena.adso.peluqueria.adso.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;



public interface UsuariosRepository  extends JpaRepository<UsuariosEntity, Integer> {
    
  List<UsuariosEntity> findByNombreLike(String nombre);

  @Query("SELECT u FROM UsuariosEntity u WHERE LOWER(u.user) = LOWER(:credencial) OR LOWER(u.correo) = LOWER(:credencial)")
  Optional<UsuariosEntity> findByUserOrCorreo(@Param("credencial") String credencial);

  @Query("SELECT u FROM UsuariosEntity u WHERE LOWER(u.user) = LOWER(:user)")
  Optional<UsuariosEntity> findByUserIgnoreCase(@Param("user") String user);

  @Query("SELECT u FROM UsuariosEntity u WHERE LOWER(u.correo) = LOWER(:correo)")
  Optional<UsuariosEntity> findByCorreoIgnoreCase(@Param("correo") String correo);

  @Query("SELECT u FROM UsuariosEntity u WHERE u.id_roles = :id_roles")
  List<UsuariosEntity> findByIdRoles(@Param("id_roles") Integer id_roles);
 
  

}
