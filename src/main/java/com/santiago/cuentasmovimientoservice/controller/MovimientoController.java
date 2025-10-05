package com.santiago.cuentasmovimientoservice.controller;

import com.santiago.cuentasmovimientoservice.dto.MovimientoDTO;
import com.santiago.cuentasmovimientoservice.entity.Cuenta;
import com.santiago.cuentasmovimientoservice.entity.Movimiento;
import com.santiago.cuentasmovimientoservice.service.MovimientoService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/movimientos")
public class MovimientoController {

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public ResponseEntity<MovimientoDTO> registrarMovimiento(@RequestBody MovimientoDTO movimientoDTO) {

        Movimiento movimiento = new Movimiento();
        movimiento.setValor(movimientoDTO.getValor());

        Cuenta cuentaAsociada = new Cuenta();
        cuentaAsociada.setNumeroCuenta(movimientoDTO.getNumeroCuenta());
        movimiento.setCuenta(cuentaAsociada);

        Movimiento nuevoMovimiento = movimientoService.registrarMovimiento(movimiento);

        MovimientoDTO responseDto = modelMapper.map(nuevoMovimiento, MovimientoDTO.class);
        responseDto.setNumeroCuenta(nuevoMovimiento.getCuenta().getNumeroCuenta());

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoDTO> obtenerMovimientoPorId(@PathVariable Long id) {
        return movimientoService.obtenerMovimientoPorId(id)
                .map(mov -> {
                    MovimientoDTO dto = modelMapper.map(mov, MovimientoDTO.class);
                    dto.setNumeroCuenta(mov.getCuenta().getNumeroCuenta());
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<MovimientoDTO>> obtenerTodos() {
        List<MovimientoDTO> movimientos = movimientoService.obtenerTodosLosMovimientos().stream()
                .map(mov -> {
                    MovimientoDTO dto = modelMapper.map(mov, MovimientoDTO.class);
                    dto.setNumeroCuenta(mov.getCuenta().getNumeroCuenta());
                    return dto;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(movimientos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoDTO> actualizarMovimiento(@PathVariable Long id, @RequestBody MovimientoDTO movimientoDTO) {
        Movimiento movimientoDetalles = modelMapper.map(movimientoDTO, Movimiento.class);
        Movimiento movimientoActualizado = movimientoService.actualizarMovimiento(id, movimientoDetalles);

        MovimientoDTO responseDto = modelMapper.map(movimientoActualizado, MovimientoDTO.class);
        responseDto.setNumeroCuenta(movimientoActualizado.getCuenta().getNumeroCuenta());

        return ResponseEntity.ok(responseDto);
    }
}