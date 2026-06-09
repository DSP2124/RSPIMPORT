package com.tuimportadoraRSP.importadoraRSP.service;

import com.tuimportadoraRSP.importadoraRSP.dto.ReclamacionRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.ReclamacionResponseDTO;

import java.util.List;

public interface ReclamacionService {

    ReclamacionResponseDTO registrar(ReclamacionRequestDTO dto);

    List<ReclamacionResponseDTO> listarTodas();

    ReclamacionResponseDTO atender(Long id);

    long contarPendientes();
}
