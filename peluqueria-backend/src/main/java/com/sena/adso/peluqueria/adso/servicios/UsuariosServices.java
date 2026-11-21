package com.sena.adso.peluqueria.adso.servicios;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@Service
public class UsuariosServices  {

private final UsuariosRepository repositorio;
private final PasswordService passwordService;

  UsuariosServices(UsuariosRepository repositorio, PasswordService passwordService) {
    this.repositorio = repositorio;
    this.passwordService = passwordService;
  }  

public List<UsuariosEntity> getdAll(){
    return repositorio.findAll();
}


public Optional<UsuariosEntity> getById(Integer id){
    return repositorio.findById(id);
}

public UsuariosEntity save(UsuariosEntity entity) {
    if (entity.getPassword() != null && !passwordService.isHashed(entity.getPassword())) {
        entity.setPassword(passwordService.hash(entity.getPassword()));
    }
    return repositorio.save(entity);
}

public UsuariosEntity update(UsuariosEntity entity) {
    Optional<UsuariosEntity> usuarioOpt = repositorio.findById(entity.getId());
    if (usuarioOpt.isEmpty()) {
        return null;
    }

    UsuariosEntity existente = usuarioOpt.get();

    if (entity.getNombre() != null) existente.setNombre(entity.getNombre());
    if (entity.getApellido() != null) existente.setApellido(entity.getApellido());
    if (entity.getIdentification() != null) existente.setIdentification(entity.getIdentification());
    if (entity.getCorreo() != null) existente.setCorreo(entity.getCorreo());
    if (entity.getUser() != null) existente.setUser(entity.getUser());
    if (entity.getId_roles() != null) existente.setId_roles(entity.getId_roles());

    if (entity.getPassword() != null && !entity.getPassword().isBlank()) {
        existente.setPassword(passwordService.isHashed(entity.getPassword())
                ? entity.getPassword()
                : passwordService.hash(entity.getPassword()));
    }

    return repositorio.save(existente);
}

public void delete(Integer id) {
    repositorio.deleteById(id);
}
public List<UsuariosEntity> getByNombres(String nombres){
    return repositorio.findByNombreLike('%'+ nombres +'%');
}


}

/* CRUD
CREATE--save
READ--getAll, getById
UPDATE--update
DELETE--delete
*/