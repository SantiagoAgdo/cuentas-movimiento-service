package com.santiago.cuentasmovimientoservice.service;

import com.santiago.cuentasmovimientoservice.entity.Cuenta;

import java.util.List;
import java.util.Optional;

public interface CuentaService {
    Cuenta crearCuenta(Cuenta cuenta);
    Optional<Cuenta> obtenerCuentaPorId(Long id);
    Optional<Cuenta> obtenerCuentaPorNumero(String numeroCuenta);
    List<Cuenta> obtenerTodasLasCuentas();
    Cuenta actualizarCuenta(Long id, Cuenta cuentaDetalles);
    void eliminarCuenta(Long id);
    List<Cuenta> obtenerCuentasPorCliente(Long clienteId);
}