package com.santiago.cuentasmovimientoservice.service;

import com.santiago.cuentasmovimientoservice.entity.Cuenta;
import com.santiago.cuentasmovimientoservice.entity.Movimiento;
import com.santiago.cuentasmovimientoservice.exception.ResourceNotFoundException;
import com.santiago.cuentasmovimientoservice.exception.SaldoInsuficienteException;
import com.santiago.cuentasmovimientoservice.repository.CuentaRepository;
import com.santiago.cuentasmovimientoservice.repository.MovimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class comoMovimientoServiceImplTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @InjectMocks
    private MovimientoServiceImpl movimientoService;

    private Cuenta cuenta;
    private Movimiento movimiento;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta("Ahorros");
        cuenta.setSaldoInicial(2000.0);
        cuenta.setEstado(true);
        cuenta.setClienteId(1L);

        movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setValor(500.0);
    }

    @Test
    void registrarMovimiento_Deposito_ExitosoCuandoSaldoSuficiente() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(Movimiento.class))).thenReturn(movimiento);
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);

        Movimiento resultado = movimientoService.registrarMovimiento(movimiento);

        assertNotNull(resultado);
        assertEquals("Deposito", resultado.getTipoMovimiento());
        assertEquals(2500.0, resultado.getSaldo());
        verify(cuentaRepository).save(cuenta);
        verify(movimientoRepository).save(movimiento);
    }

    @Test
    void registrarMovimiento_Retiro_ExitosoCuandoSaldoSuficiente() {
        movimiento.setValor(-575.0);
        
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.of(cuenta));
        when(movimientoRepository.save(any(Movimiento.class))).thenReturn(movimiento);
        when(cuentaRepository.save(any(Cuenta.class))).thenReturn(cuenta);

        Movimiento resultado = movimientoService.registrarMovimiento(movimiento);

        assertNotNull(resultado);
        assertEquals("Retiro", resultado.getTipoMovimiento());
        assertEquals(1425.0, resultado.getSaldo());
        verify(cuentaRepository).save(cuenta);
        verify(movimientoRepository).save(movimiento);
    }

    @Test
    void registrarMovimiento_Retiro_LanzaExcepcionCuandoSaldoInsuficiente() {
        movimiento.setValor(-2500.0);
        
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.of(cuenta));

        SaldoInsuficienteException exception = assertThrows(SaldoInsuficienteException.class, 
            () -> movimientoService.registrarMovimiento(movimiento));

        assertEquals("Saldo no disponible", exception.getMessage());
        verify(cuentaRepository, never()).save(any());
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void registrarMovimiento_LanzaExcepcionCuandoCuentaNoEncontrada() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, 
            () -> movimientoService.registrarMovimiento(movimiento));

        assertTrue(exception.getMessage().contains("Cuenta no encontrada"));
        verify(cuentaRepository, never()).save(any());
        verify(movimientoRepository, never()).save(any());
    }
}