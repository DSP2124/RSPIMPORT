package com.tuimportadoraRSP.importadoraRSP.service;

import java.util.List;

import com.tuimportadoraRSP.importadoraRSP.dto.ProductoRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.ProductoResponseDTO;
import com.tuimportadoraRSP.importadoraRSP.model.Producto1;

public interface ProductoService {

    List<ProductoResponseDTO> listarTodos();

    ProductoResponseDTO buscarPorId(Long id);

    ProductoResponseDTO buscarPorCodigo(String codigo);

    List<ProductoResponseDTO> buscarPorNombre(String nombre);

    List<ProductoResponseDTO> listarConStockBajo();

    List<ProductoResponseDTO> listarSinStock();

    ProductoResponseDTO crear(ProductoRequestDTO dto);

    ProductoResponseDTO actualizar(Long id, ProductoRequestDTO dto);

    void desactivar(Long id);

    /**
     * 🔄 CORREGIDO: Se renombró el método para mantener la consistencia con el
     * campo 'imagen' de la entidad Producto.
     */
    void actualizarImagen(Long id, String ruta);

    // Usado internamente por VentaService y OrdenCompraService
    Producto1 obtenerEntidad(Long id);

    ProductoResponseDTO toDTO(Producto1 producto);
}
