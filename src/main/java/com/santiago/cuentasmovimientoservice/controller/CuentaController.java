package com.santiago.cuentasmovimientoservice.controller;

import com.santiago.cuentasmovimientoservice.dto.CuentaDTO;
import com.santiago.cuentasmovimientoservice.entity.Cuenta;
import com.santiago.cuentasmovimientoservice.service.CuentaService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cuentas")
public class CuentaController {

    @Autowired
    private CuentaService cuentaService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public ResponseEntity<CuentaDTO> crearCuenta(@RequestBody CuentaDTO cuentaDTO) {
        Cuenta cuenta = modelMapper.map(cuentaDTO, Cuenta.class);
        Cuenta nuevaCuenta = cuentaService.crearCuenta(cuenta);
        CuentaDTO responseDto = modelMapper.map(nuevaCuenta, CuentaDTO.class);
        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaDTO> obtenerCuentaPorId(@PathVariable Long id) {
        return cuentaService.obtenerCuentaPorId(id)
                .map(cuenta -> {
                    CuentaDTO dto = modelMapper.map(cuenta, CuentaDTO.class);
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<CuentaDTO>> obtenerTodasLasCuentas() {
        List<CuentaDTO> cuentas = cuentaService.obtenerTodasLasCuentas().stream()
                .map(cuenta -> modelMapper.map(cuenta, CuentaDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/numero/{numeroCuenta}")
    public ResponseEntity<CuentaDTO> obtenerCuentaPorNumero(@PathVariable String numeroCuenta) {
        return cuentaService.obtenerCuentaPorNumero(numeroCuenta)
                .map(cuenta -> {
                    CuentaDTO dto = modelMapper.map(cuenta, CuentaDTO.class);
                    return ResponseEntity.ok(dto);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<CuentaDTO>> obtenerCuentasPorCliente(@PathVariable Long clienteId) {
        List<CuentaDTO> cuentas = cuentaService.obtenerCuentasPorCliente(clienteId).stream()
                .map(cuenta -> modelMapper.map(cuenta, CuentaDTO.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(cuentas);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaDTO> actualizarCuenta(@PathVariable Long id, @RequestBody CuentaDTO cuentaDTO) {
        Cuenta cuentaDetalles = modelMapper.map(cuentaDTO, Cuenta.class);
        Cuenta cuentaActualizada = cuentaService.actualizarCuenta(id, cuentaDetalles);
        CuentaDTO responseDto = modelMapper.map(cuentaActualizada, CuentaDTO.class);
        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCuenta(@PathVariable Long id) {
        cuentaService.eliminarCuenta(id);
        return ResponseEntity.noContent().build();
    }
}