package com.tuimportadoraRSP.importadoraRSP.service;

import java.util.List;

import com.tuimportadoraRSP.importadoraRSP.dto.ProductoRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.ProductoResponseDTO;
import com.tuimportadoraRSP.importadoraRSP.model.Producto;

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

    void actualizarImagen(Long id, String ruta);

    // Usado internamente por VentaService y OrdenCompraService
    Producto obtenerEntidad(Long id);

    ProductoResponseDTO toDTO(Producto producto);
}
