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

## Integración continua

[![CI Spring Boot](https://github.com/JosueRamses/Estrategia-de-Pruebas/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/JosueRamses/Estrategia-de-Pruebas/actions/workflows/ci.yml)

Trabaja en `desarrollo` y abre un pull request hacia `main`. GitHub Actions valida cada propuesta y cada push a `main`, incluidas las fusiones. Con Java 21, Maven ejecuta `clean verify` (Surefire para *Test y Failsafe para *IT). Si las pruebas pasan, Docker empaqueta el JAR ejecutable.

En Actions, abre la ejecución del push y descarga el artefacto de la imagen durante los siguientes siete días. Extrae el ZIP y ejecuta `docker load -i imagen.tar.gz`. La etiqueta de `estrategia-pruebas` es el SHA completo del commit. Al ejecutar el contenedor, configura SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME y SPRING_DATASOURCE_PASSWORD para una base PostgreSQL accesible con el esquema de la aplicación. El flujo no publica credenciales ni despliega a un servidor.
