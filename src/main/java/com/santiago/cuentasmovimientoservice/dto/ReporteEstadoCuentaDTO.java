package com.santiago.cuentasmovimientoservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ReporteEstadoCuentaDTO {

    @JsonProperty("Fecha")
    private String fecha;

    @JsonProperty("Cliente")
    private String cliente;

    @JsonProperty("Numero Cuenta")
    private String numeroCuenta;

    @JsonProperty("Tipo")
    private String tipo;

    @JsonProperty("Saldo Inicial")
    private double saldoInicial;

    @JsonProperty("Estado")
    private boolean estado;

    @JsonProperty("Movimiento")
    private double movimiento;

    @JsonProperty("Saldo Disponible")
    private double saldoDisponible;
}
