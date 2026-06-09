package com.tuimportadoraRSP.importadoraRSP.service;

import com.tuimportadoraRSP.importadoraRSP.dto.RegistroClienteWebDTO;
import com.tuimportadoraRSP.importadoraRSP.model.ClienteWeb;
import com.tuimportadoraRSP.importadoraRSP.model.DireccionEnvio;

public interface ClienteWebService {

    ClienteWeb registrar(RegistroClienteWebDTO dto);

    ClienteWeb findByEmail(String email);

    void agregarDireccion(String email, DireccionEnvio direccion);

    void eliminarDireccion(String email, Long direccionId);

    void marcarDefaultDireccion(String email, Long direccionId);

    void actualizarPerfil(String email, String nombre, String apellido, String telefono, String dni);
}
