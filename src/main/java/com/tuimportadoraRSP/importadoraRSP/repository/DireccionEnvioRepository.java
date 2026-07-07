package com.tuimportadoraRSP.importadoraRSP.repository;

import com.tuimportadoraRSP.importadoraRSP.model.DireccionEnvio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DireccionEnvioRepository extends JpaRepository<DireccionEnvio, Long> {
    List<DireccionEnvio> findByClienteWebId(Long clienteWebId);
}
