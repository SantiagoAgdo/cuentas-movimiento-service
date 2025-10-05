# Microservicio Cuentas y Movimientos


## Tecnologías
- Java 17
- Spring Boot 3.5.6
- PostgreSQL
- Maven
- Docker

## Requisitos Previos
- Java 17+
- Maven 3.6+
- PostgreSQL 12+


## Instalación y Configuración

- Usar img docker cuentas-movimiento-service.tar

### 1. Configurar Base de Datos
- ejecutar script

### 2. Configuración de Aplicación
```properties
server.port=8082
spring.datasource.url=jdbc:postgresql://localhost:5432/cuentas_db
spring.datasource.username=user
spring.datasource.password=devsu
spring.jpa.hibernate.ddl-auto=update
```

### 3. Ejecutar Aplicación

- run

## API Endpoints

### Cuentas
- `POST /cuentas` - Crear cuenta
- `GET /cuentas` - Listar cuentas
- `GET /cuentas/{id}` - Obtener por ID
- `PUT /cuentas/{id}` - Actualizar cuenta
- `DELETE /cuentas/{id}` - Eliminar cuenta

### Movimientos
- `POST /movimientos` - Registrar movimiento
- `GET /movimientos` - Listar movimientos
- `GET /movimientos/{id}` - Obtener por ID
- `PUT /movimientos/{id}` - Actualizar movimiento

### Reportes
- `GET /reportes?cliente={id}&fechaInicio={fecha}&fechaFin={fecha}` - Estado de cuenta

## Ejemplos de Uso

### 1. Crear Cuentas
```bash
# Cuenta de Ahorros - Jose Lema
curl -X POST http://localhost:8082/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "478758",
    "tipoCuenta": "Ahorros",
    "saldoInicial": 2000,
    "estado": true,
    "clienteId": 1
  }'

# Cuenta Corriente - Marianela Montalvo
curl -X POST http://localhost:8082/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "225487",
    "tipoCuenta": "Corriente",
    "saldoInicial": 100,
    "estado": true,
    "clienteId": 2
  }'

# Cuenta de Ahorros - Juan Osorio
curl -X POST http://localhost:8082/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "495878",
    "tipoCuenta": "Ahorros",
    "saldoInicial": 0,
    "estado": true,
    "clienteId": 3
  }'
```

### 2. Realizar Movimientos
```bash
# Retiro de 575 - Cuenta 478758
curl -X POST http://localhost:8082/movimientos \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "478758",
    "valor": -575
  }'

# Depósito de 600 - Cuenta 225487
curl -X POST http://localhost:8082/movimientos \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "225487",
    "valor": 600
  }'

# Depósito de 150 - Cuenta 495878
curl -X POST http://localhost:8082/movimientos \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "495878",
    "valor": 150
  }'
```

### 3. Consultar Reportes
```bash
# Reporte de estado de cuenta
curl -X GET "http://localhost:8082/reportes?cliente=2&fechaInicio=2024-01-01&fechaFin=2024-12-31"
```

### 4. Verificar Estado
```bash
# Ver todas las cuentas
curl -X GET http://localhost:8082/cuentas

# Ver todos los movimientos
curl -X GET http://localhost:8082/movimientos
```

## Pruebas

### Ejecutar Tests
```bash
# Tests unitarios
mvn test

# Solo tests unitarios de servicios
mvn test -Dtest=MovimientoServiceImplTest
```

## Manejo de Errores

### Saldo Insuficiente
```bash
# Intento de retiro mayor al saldo (retorna HTTP 400)
curl -X POST http://localhost:8082/movimientos \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "495878",
    "valor": -1000
  }'
```


