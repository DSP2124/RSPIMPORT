package com.tuimportadoraRSP.importadoraRSP.service;

import com.tuimportadoraRSP.importadoraRSP.dto.CategoriaRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.CategoriaResponseDTO;

import java.util.List;

public interface CategoriaService {

    List<CategoriaResponseDTO> listarTodas();
    List<CategoriaResponseDTO> listarActivas();
    CategoriaResponseDTO buscarPorId(Long id);
    CategoriaResponseDTO crear(CategoriaRequestDTO dto);
    CategoriaResponseDTO actualizar(Long id, CategoriaRequestDTO dto);
    void desactivar(Long id);
}
