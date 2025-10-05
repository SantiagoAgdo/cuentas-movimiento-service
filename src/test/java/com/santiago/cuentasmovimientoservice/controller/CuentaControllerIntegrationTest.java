package com.santiago.cuentasmovimientoservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.santiago.cuentasmovimientoservice.dto.CuentaDTO;
import com.santiago.cuentasmovimientoservice.entity.Cuenta;
import com.santiago.cuentasmovimientoservice.repository.CuentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=password",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "cliente.service.url=http://localhost:8080/clientes"
})
@Transactional
class CuentaControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        cuentaRepository.deleteAll();
    }

    @Test
    void crearCuenta_DeberiaCrearCuentaExitosamente() throws Exception {
        CuentaDTO cuentaDTO = new CuentaDTO();
        cuentaDTO.setNumeroCuenta("478758");
        cuentaDTO.setTipoCuenta("Ahorros");
        cuentaDTO.setSaldoInicial(2000.0);
        cuentaDTO.setEstado(true);
        cuentaDTO.setClienteId(1L);

        mockMvc.perform(post("/cuentas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(cuentaDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.tipoCuenta").value("Ahorros"))
                .andExpect(jsonPath("$.saldoInicial").value(2000.0))
                .andExpect(jsonPath("$.estado").value(true))
                .andExpect(jsonPath("$.clienteId").value(1L));
    }

    @Test
    void obtenerCuentas_DeberiaRetornarTodasLasCuentas() throws Exception {
        Cuenta cuenta1 = new Cuenta();
        cuenta1.setNumeroCuenta("478758");
        cuenta1.setTipoCuenta("Ahorros");
        cuenta1.setSaldoInicial(2000.0);
        cuenta1.setEstado(true);
        cuenta1.setClienteId(1L);

        Cuenta cuenta2 = new Cuenta();
        cuenta2.setNumeroCuenta("225487");
        cuenta2.setTipoCuenta("Corriente");
        cuenta2.setSaldoInicial(100.0);
        cuenta2.setEstado(true);
        cuenta2.setClienteId(2L);

        cuentaRepository.save(cuenta1);
        cuentaRepository.save(cuenta2);

        mockMvc.perform(get("/cuentas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$[1].numeroCuenta").value("225487"));
    }

    @Test
    void obtenerCuentaPorId_DeberiaRetornarCuentaCuandoExiste() throws Exception {
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta("Ahorros");
        cuenta.setSaldoInicial(2000.0);
        cuenta.setEstado(true);
        cuenta.setClienteId(1L);

        Cuenta cuentaGuardada = cuentaRepository.save(cuenta);

        mockMvc.perform(get("/cuentas/{id}", cuentaGuardada.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.tipoCuenta").value("Ahorros"));
    }

    @Test
    void obtenerCuentaPorId_DeberiaRetornar404CuandoNoExiste() throws Exception {
        mockMvc.perform(get("/cuentas/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}