package com.tuimportadoraRSP.importadoraRSP.repository;


import com.tuimportadoraRSP.importadoraRSP.model.Categoria1;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria1, Long> {

    // Solo categorías activas para combos en formularios
    List<Categoria1> findByActivoTrue();

    // Verificar duplicado antes de crear
    boolean existsByNombre(String nombre);
}