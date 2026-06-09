package com.tuimportadoraRSP.importadoraRSP.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuimportadoraRSP.importadoraRSP.model.Rol1;

@Repository
public interface RolRepository extends JpaRepository<Rol1, Long> {

    // Spring Security lo necesita para asignar roles al registrar usuarios
    Optional<Rol1> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
