package com.santiago.cuentasmovimientoservice.repository;

import com.santiago.cuentasmovimientoservice.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    List<Movimiento> findByCuentaClienteIdAndFechaBetween(Long clienteId, Date fechaInicio, Date fechaFin);
}
