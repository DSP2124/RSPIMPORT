package com.tuimportadoraRSP.importadoraRSP.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuimportadoraRSP.importadoraRSP.model.Proveedor1;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor1, Long> {

    // Solo proveedores activos para el formulario de orden de compra
    List<Proveedor1> findByActivoTrue();

    // Buscar por RUC para evitar duplicados al registrar
    Optional<Proveedor1> findByRuc(String ruc);

    boolean existsByRuc(String ruc);
}
