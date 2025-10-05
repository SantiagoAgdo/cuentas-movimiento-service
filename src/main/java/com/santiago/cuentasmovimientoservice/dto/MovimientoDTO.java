package com.santiago.cuentasmovimientoservice.dto;

import lombok.Data;

import java.util.Date;

@Data
public class MovimientoDTO {
    private Long id;
    private Date fecha;
    private String tipoMovimiento;
    private double valor;
    private double saldo;

    private String numeroCuenta;
}