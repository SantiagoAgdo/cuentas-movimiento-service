package com.santiago.cuentasmovimientoservice.service;

import com.santiago.cuentasmovimientoservice.dto.ClienteDTO;
import com.santiago.cuentasmovimientoservice.dto.ReporteEstadoCuentaDTO;
import com.santiago.cuentasmovimientoservice.entity.Movimiento;
import com.santiago.cuentasmovimientoservice.exception.ResourceNotFoundException;
import com.santiago.cuentasmovimientoservice.repository.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired
    private MovimientoRepository movimientoRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${cliente.service.url}")
    private String clienteServiceUrl;

    @Override
    public List<ReporteEstadoCuentaDTO> generarReporte(Long clienteId, Date fechaInicio, Date fechaFin) {

        ClienteDTO cliente;
        try {
            String url = clienteServiceUrl + "/" + clienteId;
            cliente = restTemplate.getForObject(url, ClienteDTO.class);
        } catch (Exception e) {

            throw new ResourceNotFoundException("No se pudo obtener el cliente con id: " + clienteId + ". Error: " + e.getMessage());
        }

        if (cliente == null) {
            throw new ResourceNotFoundException("Cliente no encontrado con id: " + clienteId);
        }

        List<Movimiento> movimientos = movimientoRepository.findByCuentaClienteIdAndFechaBetween(clienteId, fechaInicio, fechaFin);

        String nombreCliente = cliente.getNombre();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

        return movimientos.stream().map(mov -> {
            ReporteEstadoCuentaDTO dto = new ReporteEstadoCuentaDTO();
            dto.setFecha(dateFormat.format(mov.getFecha()));
            dto.setCliente(nombreCliente);
            dto.setNumeroCuenta(mov.getCuenta().getNumeroCuenta());
            dto.setTipo(mov.getCuenta().getTipoCuenta());
            dto.setEstado(mov.getCuenta().isEstado());
            dto.setMovimiento(mov.getValor());
            dto.setSaldoDisponible(mov.getSaldo());

            // Cálculo del Saldo Inicial
            // Saldo Inicial = Saldo Disponible - Valor del Movimiento
            double saldoInicial = mov.getSaldo() - mov.getValor();
            dto.setSaldoInicial(saldoInicial);

            return dto;
        }).collect(Collectors.toList());
    }
}