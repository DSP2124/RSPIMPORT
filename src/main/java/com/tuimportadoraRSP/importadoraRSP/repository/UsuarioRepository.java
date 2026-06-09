package com.tuimportadoraRSP.importadoraRSP.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuimportadoraRSP.importadoraRSP.model.Usuario1;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario1, Long> {

    // Spring Security lo necesita para el login
    Optional<Usuario1> findByUsername(String username);

    // Verificar duplicados antes de registrar
    boolean existsByUsername(String username);
    boolean existsByCorreo(String correo);

    // Solo usuarios activos para el módulo de administración
    List<Usuario1> findByActivoTrue();
}
