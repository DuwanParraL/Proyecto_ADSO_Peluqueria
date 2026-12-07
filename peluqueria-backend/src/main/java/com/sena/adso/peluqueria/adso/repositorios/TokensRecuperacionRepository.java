package com.sena.adso.peluqueria.adso.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sena.adso.peluqueria.adso.entidades.TokensRecuperacionEntity;

public interface TokensRecuperacionRepository extends JpaRepository<TokensRecuperacionEntity, Integer> {

    List<TokensRecuperacionEntity> findByIdUsuarioAndUsadoFalse(Integer idUsuario);

    Optional<TokensRecuperacionEntity> findTopByIdUsuarioAndCodigoOrderByIdDesc(Integer idUsuario, String codigo);
}
