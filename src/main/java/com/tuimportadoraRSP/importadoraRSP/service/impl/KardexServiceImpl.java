package com.tuimportadoraRSP.importadoraRSP.service.impl;

import com.tuimportadoraRSP.importadoraRSP.exception.RecursoNoEncontradoException;
import com.tuimportadoraRSP.importadoraRSP.dto.KardexResponseDTO;
import com.tuimportadoraRSP.importadoraRSP.model.Kardex;
import com.tuimportadoraRSP.importadoraRSP.model.Producto;
import com.tuimportadoraRSP.importadoraRSP.repository.KardexRepository;
import com.tuimportadoraRSP.importadoraRSP.repository.ProductoRepository;
import com.tuimportadoraRSP.importadoraRSP.service.KardexService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KardexServiceImpl implements KardexService {

    private final KardexRepository kardexRepository;
    private final ProductoRepository productoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<KardexResponseDTO> historialPorProducto(Long productoId) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + productoId));
        return kardexRepository.findByProductoOrderByFechaHoraDesc(producto)
                .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<KardexResponseDTO> ultimosMovimientos(Long productoId) {
        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + productoId));
        return kardexRepository.findTop10ByProductoOrderByFechaHoraDesc(producto)
                .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<KardexResponseDTO> movimientosPorRango(LocalDateTime inicio, LocalDateTime fin) {
        return kardexRepository.findByFechaHoraBetweenOrderByFechaHoraDesc(inicio, fin)
                .stream().map(this::toDTO).toList();
    }

    private KardexResponseDTO toDTO(Kardex k) {
        String documentoOrigen = null;
        if (k.getVenta() != null) {
            documentoOrigen = k.getVenta().getNumeroComprobante();
        } else if (k.getOrdenCompra() != null) {
            documentoOrigen = k.getOrdenCompra().getNumeroOrden();
        }
        return KardexResponseDTO.builder()
                .id(k.getId())
                .tipo(k.getTipo().name())
                .productoNombre(k.getProducto().getNombre())
                .productoCodigo(k.getProducto().getCodigo())
                .cantidad(k.getCantidad())
                .stockAnterior(k.getStockAnterior())
                .stockResultante(k.getStockResultante())
                .costoUnitario(k.getCostoUnitario())
                .fechaHora(k.getFechaHora())
                .usuarioNombre(k.getUsuario().getNombreCompleto())
                .motivo(k.getMotivo())
                .documentoOrigen(documentoOrigen)
                .build();
    }
}
