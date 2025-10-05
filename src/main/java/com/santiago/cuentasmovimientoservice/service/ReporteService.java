package com.santiago.cuentasmovimientoservice.service;

import com.santiago.cuentasmovimientoservice.dto.ReporteEstadoCuentaDTO;

import java.util.Date;
import java.util.List;

public interface ReporteService {
    List<ReporteEstadoCuentaDTO> generarReporte(Long clienteId, Date fechaInicio, Date fechaFin);
}