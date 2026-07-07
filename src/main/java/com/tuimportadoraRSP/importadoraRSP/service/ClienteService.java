package com.tuimportadoraRSP.importadoraRSP.service;

import com.tuimportadoraRSP.importadoraRSP.dto.ClienteRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.ClienteResponseDTO;
import com.tuimportadoraRSP.importadoraRSP.model.Cliente1;

import java.util.List;

public interface ClienteService {

    List<ClienteResponseDTO> listarTodos();
    ClienteResponseDTO buscarPorId(Long id);
    ClienteResponseDTO buscarPorDocumento(String numeroDocumento);
    List<ClienteResponseDTO> buscarPorNombre(String nombre);
    ClienteResponseDTO crear(ClienteRequestDTO dto);
    ClienteResponseDTO actualizar(Long id, ClienteRequestDTO dto);

    // Usado internamente por VentaService
    Cliente1 obtenerEntidad(Long id);
    ClienteResponseDTO toDTO(Cliente1 cliente);
}
