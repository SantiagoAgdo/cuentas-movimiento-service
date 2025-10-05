package com.santiago.cuentasmovimientoservice.service;

import com.santiago.cuentasmovimientoservice.entity.Movimiento;

import java.util.List;
import java.util.Optional;

public interface MovimientoService {
    Movimiento registrarMovimiento(Movimiento movimiento);
    Optional<Movimiento> obtenerMovimientoPorId(Long id);
    List<Movimiento> obtenerTodosLosMovimientos();
    Movimiento actualizarMovimiento(Long id, Movimiento movimientoDetalles);
}