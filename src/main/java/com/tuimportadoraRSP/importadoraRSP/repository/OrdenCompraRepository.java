package com.tuimportadoraRSP.importadoraRSP.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.tuimportadoraRSP.importadoraRSP.model.OrdenCompra1;
import com.tuimportadoraRSP.importadoraRSP.model.OrdenCompra1.EstadoOrden;
import com.tuimportadoraRSP.importadoraRSP.model.Proveedor1;

@Repository
public interface OrdenCompraRepository extends JpaRepository<OrdenCompra1, Long> {

    Optional<OrdenCompra1> findByNumeroOrden(String numeroOrden);

    // Órdenes pendientes de recibir (módulo de almacén)
    List<OrdenCompra1> findByEstado(EstadoOrden estado);

    // Historial de compras por proveedor
    List<OrdenCompra1> findByProveedorOrderByFechaEmisionDesc(Proveedor1 proveedor);

    // Último número de orden para generar el siguiente (OC-000002)
    @Query("SELECT MAX(o.numeroOrden) FROM OrdenCompra1 o")
    String findUltimoNumeroOrden();

    // Cantidad de órdenes pendientes (para dashboard y alertas)
    long countByEstado(EstadoOrden estado);
}
