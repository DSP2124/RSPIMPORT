package com.tuimportadoraRSP.importadoraRSP.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuimportadoraRSP.importadoraRSP.model.Kardex2;
import com.tuimportadoraRSP.importadoraRSP.model.Kardex2.TipoMovimiento;
import com.tuimportadoraRSP.importadoraRSP.model.Producto1;

@Repository
public interface KardexRepository extends JpaRepository<Kardex2, Long> {

    // Historial completo de un producto ordenado por fecha (vista de ficha)
    List<Kardex2> findByProductoOrderByFechaHoraDesc(Producto1 producto);

    // Últimos 10 movimientos de un producto (resumen rápido)
    List<Kardex2> findTop10ByProductoOrderByFechaHoraDesc(Producto1 producto);

    // Movimientos por tipo para análisis (ej: solo mermas del mes)
    List<Kardex2> findByProductoAndTipo(Producto1 producto, TipoMovimiento tipo);

    // Movimientos en un rango de fechas para reportes de inventario
    List<Kardex2> findByFechaHoraBetweenOrderByFechaHoraDesc(
            LocalDateTime inicio,
            LocalDateTime fin
    );
}
