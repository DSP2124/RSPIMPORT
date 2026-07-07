package com.tuimportadoraRSP.importadoraRSP.service;

import com.tuimportadoraRSP.importadoraRSP.dto.UsuarioRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.UsuarioResponseDTO;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponseDTO> listarTodos();
    UsuarioResponseDTO buscarPorId(Long id);
    UsuarioResponseDTO crear(UsuarioRequestDTO dto);
    void desactivar(Long id);
}
