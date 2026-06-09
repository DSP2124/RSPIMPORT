package com.tuimportadoraRSP.importadoraRSP.service;

import com.tuimportadoraRSP.importadoraRSP.dto.ProveedorRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.ProveedorResponseDTO;

import java.util.List;

public interface ProveedorService {

    List<ProveedorResponseDTO> listarTodos();
    List<ProveedorResponseDTO> listarActivos();
    ProveedorResponseDTO buscarPorId(Long id);
    ProveedorResponseDTO crear(ProveedorRequestDTO dto);
    ProveedorResponseDTO actualizar(Long id, ProveedorRequestDTO dto);
    void desactivar(Long id);
}
