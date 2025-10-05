package com.santiago.cuentasmovimientoservice.service;

import com.santiago.cuentasmovimientoservice.entity.Cuenta;
import com.santiago.cuentasmovimientoservice.entity.Movimiento;
import com.santiago.cuentasmovimientoservice.exception.ResourceNotFoundException;
import com.santiago.cuentasmovimientoservice.exception.SaldoInsuficienteException;
import com.santiago.cuentasmovimientoservice.repository.CuentaRepository;
import com.santiago.cuentasmovimientoservice.repository.MovimientoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class MovimientoServiceImpl implements MovimientoService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Override
    @Transactional
    public Movimiento registrarMovimiento(Movimiento movimiento) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(movimiento.getCuenta().getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con número: " + movimiento.getCuenta().getNumeroCuenta()));

        movimiento.setCuenta(cuenta);

        double saldoActual = cuenta.getSaldoInicial();

        if (movimiento.getValor() < 0) { // Es  retiro
            if (saldoActual + movimiento.getValor() < 0) {
                throw new SaldoInsuficienteException("Saldo no disponible");
            }
        }

        double nuevoSaldo = saldoActual + movimiento.getValor();
        cuenta.setSaldoInicial(nuevoSaldo);
        cuentaRepository.save(cuenta);

        movimiento.setFecha(new Date());
        movimiento.setTipoMovimiento(movimiento.getValor() > 0 ? "Deposito" : "Retiro");
        movimiento.setSaldo(nuevoSaldo); //  después de la transacción

        return movimientoRepository.save(movimiento);
    }

    @Override
    public Optional<Movimiento> obtenerMovimientoPorId(Long id) {
        return Optional.ofNullable(movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id: " + id)));
    }

    @Override
    public List<Movimiento> obtenerTodosLosMovimientos() {
        return movimientoRepository.findAll();
    }

    @Override
    @Transactional
    public Movimiento actualizarMovimiento(Long id, Movimiento movimientoDetalles) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se puede actualizar. Movimiento no encontrado con id: " + id));

        movimiento.setValor(movimientoDetalles.getValor());
        movimiento.setTipoMovimiento(movimientoDetalles.getTipoMovimiento());

        return movimientoRepository.save(movimiento);
    }
}