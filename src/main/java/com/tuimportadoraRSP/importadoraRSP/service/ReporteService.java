package com.tuimportadoraRSP.importadoraRSP.service;

import com.tuimportadoraRSP.importadoraRSP.dto.DashboardDTO;
import com.tuimportadoraRSP.importadoraRSP.service.impl.ReporteServiceImpl.*;

public interface ReporteService {

    ReporteVentasMesDTO reporteVentasPorMes(int mes, int anio);
    ReporteClientesDTO reporteVentasPorCliente(int mes, int anio);
    ReporteProductosDTO reporteVentasPorProducto(int mes, int anio);
    DashboardDTO dashboard();
}
