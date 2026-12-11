# Estrategia de Pruebas

Ejecutar desde esta carpeta con Java 21. Para PostgreSQL, Docker Desktop debe estar activo con contenedores Linux. Los comandos usan el Maven Wrapper incluido.

## A. Unit + Mockito

`CommissionService` calcula comisiones con BigDecimal y redondeo HALF_UP a dos decimales. Se asumen tasas del 2% hasta 1000 inclusive, 3% hasta 5000 inclusive y 5% sobre 5000, aplicadas al total. JUnit 5 y Mockito prueban límites, redondeo, entradas inválidas y la fuente de ventas; PIT evalúa las mutaciones del servicio.

```powershell
.\mvnw.cmd "-Dtest=CommissionServiceTest" test
.\mvnw.cmd org.pitest:pitest-maven:mutationCoverage
```

## B. Integración + DB

`TransactionRepository` consulta rangos de fechas inclusivos mediante Spring Data JPA. Las pruebas `@DataJpaTest` verifican persistencia, recuperación y límites: primero con H2 y después con PostgreSQL real iniciado automáticamente por Testcontainers. Se conservan las configuraciones de compatibilidad de Docker en `src/test/resources`.

```powershell
.\mvnw.cmd "-Dtest=H2RepositoryTest" test
.\mvnw.cmd "-Dtest=H2RepositoryTest" "-Dit.test=PostgresRepositoryIT" verify
```

## C. Contratos + WireMock

`POST /payments/authorize` autoriza montos positivos hasta 1000 inclusive, devuelve DECLINED sobre ese límite y HTTP 400 para datos inválidos. Pact prueba el cliente HTTP, genera el contrato JSON y lo verifica contra el proveedor implementado. WireMock comprueba autorizaciones, rechazos y errores HTTP; MockMvc valida el endpoint.

```powershell
.\mvnw.cmd "-Dtest=PaymentConsumerTest,PaymentWireMockTest,PaymentEndpointTest" "-Dit.test=PaymentProviderIT" verify
```

El ciclo `verify` genera el contrato antes de verificar el proveedor. Maven genera automáticamente los resultados y reportes en `target/`.
