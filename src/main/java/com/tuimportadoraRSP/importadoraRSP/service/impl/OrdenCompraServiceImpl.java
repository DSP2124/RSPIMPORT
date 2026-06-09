package com.tuimportadoraRSP.importadoraRSP.service.impl;

import com.tuimportadoraRSP.importadoraRSP.dto.*;
import com.tuimportadoraRSP.importadoraRSP.model.*;
import com.tuimportadoraRSP.importadoraRSP.model.OrdenCompra1.EstadoOrden;
import com.tuimportadoraRSP.importadoraRSP.repository.*;
import com.tuimportadoraRSP.importadoraRSP.service.OrdenCompraService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdenCompraServiceImpl implements OrdenCompraService {

    private final OrdenCompraRepository ordenCompraRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final KardexRepository kardexRepository;

    private static final BigDecimal IGV = new BigDecimal("0.18");

    @Override
    @Transactional
    public OrdenCompraResponseDTO crear(OrdenCompraRequestDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario1 usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Proveedor1 proveedor = proveedorRepository.findById(dto.getProveedorId())
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado"));

        List<DetalleCompra1> detalles = new ArrayList<>();
        BigDecimal subtotalOrden = BigDecimal.ZERO;

        for (DetalleCompraRequestDTO detalleDTO : dto.getDetalles()) {
            Producto1 producto = productoRepository.findById(detalleDTO.getProductoId())
                    .orElseThrow(() -> new RuntimeException(
                        "Producto no encontrado con id: " + detalleDTO.getProductoId()));

            BigDecimal subtotalDetalle = detalleDTO.getPrecioUnitario()
                    .multiply(BigDecimal.valueOf(detalleDTO.getCantidadSolicitada()))
                    .setScale(2, RoundingMode.HALF_UP);

            detalles.add(DetalleCompra1.builder()
                    .producto(producto)
                    .cantidadSolicitada(detalleDTO.getCantidadSolicitada())
                    .cantidadRecibida(0)
                    .precioUnitario(detalleDTO.getPrecioUnitario())
                    .subtotal(subtotalDetalle)
                    .build());

            subtotalOrden = subtotalOrden.add(subtotalDetalle);
        }

        BigDecimal igvOrden   = subtotalOrden.multiply(IGV).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalOrden = subtotalOrden.add(igvOrden).setScale(2, RoundingMode.HALF_UP);

        OrdenCompra1 orden = OrdenCompra1.builder()
                .numeroOrden(generarNumeroOrden())
                .fechaEmision(LocalDateTime.now())
                .fechaEntregaEstimada(dto.getFechaEntregaEstimada())
                .estado(EstadoOrden.PENDIENTE)
                .subtotal(subtotalOrden)
                .igv(igvOrden)
                .total(totalOrden)
                .proveedor(proveedor)
                .usuario(usuario)
                .observaciones(dto.getObservaciones())
                .build();

        for (DetalleCompra1 detalle : detalles) {
            detalle.setOrdenCompra(orden);
            orden.getDetalles().add(detalle);
        }

        return toDTO(ordenCompraRepository.save(orden));
    }

    @Override
    @Transactional
    public OrdenCompraResponseDTO recibirMercaderia(Long id, String comprobanteProveedor) {
        OrdenCompra1 orden = ordenCompraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con id: " + id));

        if (orden.getEstado() == EstadoOrden.RECIBIDA) {
            throw new RuntimeException("La orden ya fue recibida anteriormente");
        }
        if (orden.getEstado() == EstadoOrden.ANULADA) {
            throw new RuntimeException("No se puede recibir una orden anulada");
        }

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario1 usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        for (DetalleCompra1 detalle : orden.getDetalles()) {
            Producto1 producto = detalle.getProducto();
            int stockAnterior = producto.getStock();
            detalle.setCantidadRecibida(detalle.getCantidadSolicitada());
            producto.setStock(producto.getStock() + detalle.getCantidadSolicitada());
            productoRepository.save(producto);

            kardexRepository.save(Kardex2.builder()
                    .tipo(Kardex2.TipoMovimiento.ENTRADA_COMPRA)
                    .producto(producto)
                    .cantidad(detalle.getCantidadSolicitada())
                    .stockAnterior(stockAnterior)
                    .stockResultante(producto.getStock())
                    .costoUnitario(detalle.getPrecioUnitario())
                    .fechaHora(LocalDateTime.now())
                    .usuario(usuario)
                    .motivo("Recepción orden: " + orden.getNumeroOrden())
                    .ordenCompra(orden)
                    .build());
        }

        orden.setEstado(EstadoOrden.RECIBIDA);
        orden.setFechaRecepcion(LocalDate.now());
        orden.setComprobanteProveedor(comprobanteProveedor);
        return toDTO(ordenCompraRepository.save(orden));
    }

    @Override
    @Transactional
    public OrdenCompraResponseDTO anular(Long id) {
        OrdenCompra1 orden = ordenCompraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con id: " + id));
        if (orden.getEstado() != EstadoOrden.PENDIENTE) {
            throw new RuntimeException(
                "Solo se pueden anular órdenes PENDIENTES. Estado actual: " + orden.getEstado());
        }
        orden.setEstado(EstadoOrden.ANULADA);
        return toDTO(ordenCompraRepository.save(orden));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenCompraResponseDTO> listarTodas() {
        return ordenCompraRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenCompraResponseDTO> listarPendientes() {
        return ordenCompraRepository.findByEstado(EstadoOrden.PENDIENTE)
                .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrdenCompraResponseDTO buscarPorId(Long id) {
        return toDTO(ordenCompraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Orden no encontrada con id: " + id)));
    }

    private String generarNumeroOrden() {
        String ultimo = ordenCompraRepository.findUltimoNumeroOrden();
        int siguiente = ultimo != null
                ? Integer.parseInt(ultimo.split("-")[1]) + 1 : 1;
        return "OC-" + String.format("%06d", siguiente);
    }

    private OrdenCompraResponseDTO toDTO(OrdenCompra1 o) {
        List<DetalleCompraResponseDTO> detallesDTO = o.getDetalles().stream()
                .map(d -> DetalleCompraResponseDTO.builder()
                        .id(d.getId())
                        .productoNombre(d.getProducto().getNombre())
                        .productoCodigo(d.getProducto().getCodigo())
                        .productoMarca(d.getProducto().getMarca())
                       
                        
                        .cantidadSolicitada(d.getCantidadSolicitada())
                        .cantidadRecibida(d.getCantidadRecibida())
                        .cantidadPendiente(d.getCantidadSolicitada() - d.getCantidadRecibida())
                        .precioUnitario(d.getPrecioUnitario())
                        .subtotal(d.getSubtotal())
                        .build())
                .toList();

        return OrdenCompraResponseDTO.builder()
                .id(o.getId())
                .numeroOrden(o.getNumeroOrden())
                .fechaEmision(o.getFechaEmision())
                .fechaEntregaEstimada(o.getFechaEntregaEstimada())
                .fechaRecepcion(o.getFechaRecepcion())
                .estado(o.getEstado().name())
                .comprobanteProveedor(o.getComprobanteProveedor())
                .proveedorRazonSocial(o.getProveedor().getRazonSocial())
                .proveedorRuc(o.getProveedor().getRuc())
                .usuarioNombre(o.getUsuario().getNombreCompleto())
                .subtotal(o.getSubtotal())
                .igv(o.getIgv())
                .total(o.getTotal())
                .observaciones(o.getObservaciones())
                .detalles(detallesDTO)
                .build();
    }
}
