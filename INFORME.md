# Informe de la practica: Estrategia de Pruebas

**Asignatura:** ISWZ2202 - Diseno y Arquitectura de Software  
**Facultad:** Ingenieria y Ciencias Aplicadas  
**Estudiante:** Jeremy Tomaselly  
**Fecha:** 8 de diciembre de 2026

## 1. Objetivo

Aplicar pruebas unitarias, de integracion y de contrato para validar reglas de negocio, persistencia de datos e integraciones HTTP. Se utilizan mutaciones para comprobar la capacidad de las pruebas de detectar errores, en lugar de limitarse a medir lineas ejecutadas.

## 2. Desarrollo del ejercicio A (3.5 puntos)

Se implementaron `CommissionService`, `CommissionRateProvider` y `TieredCommissionRateProvider`. Se supusieron tres tasas fijas por tramo: 5 % hasta 1.000, 7 % desde mas de 1.000 hasta 5.000 y 10 % por encima de 5.000. **El porcentaje se aplica a todo el monto**, no por bloques progresivos.

El uso de `BigDecimal` evita errores de precision binaria; se define el redondeo monetario `HALF_UP` a dos decimales.

| Monto | Tramo | Comision esperada |
|---:|---:|---:|
| 999.99 | 5 % | 50.00 |
| 1000.00 | 5 % | 50.00 |
| 1000.01 | 7 % | 70.00 |
| 4999.99 | 7 % | 350.00 |
| 5000.00 | 7 % | 350.00 |
| 5000.01 | 10 % | 500.00 |
| 0.10 | 5 % | 0.01 |
| -0.01 | Error | IllegalArgumentException |

Los tests siguen preparar, ejecutar y verificar. Mockito aísla el calculador de su fuente de tasas: se verifica que se llame al colaborador cuando corresponde y que no se invoque con un monto invalido. La bateria contiene casos concretos en todos los bordes para detectar mutaciones que cambien `<=` por `<` o alteren las tasas.

**PIT (primera ejecucion real):** 14 mutaciones, 13 eliminadas y 1 superviviente; cobertura de lineas 100% y mutation coverage 93%. El mutante pendiente esta en `CommissionService.java`, linea 21, en la condicion `rate.signum() < 0`. Se agrego la prueba `acceptsZeroRateWithoutThrowingAndReturnsZeroCommission()` que comprueba que la tasa cero es valida y ayuda a detectar cambios de limite (`< 0` frente a `<= 0`). **La nueva prueba esta pendiente de ejecutarse; no se afirma aun que PIT haya alcanzado 100%.** Ver `PIT-ANALISIS.md`.

## 3. Desarrollo del ejercicio B (3 puntos)

La entidad `PaymentTransaction` contiene identificador, referencia, monto y fecha de creacion. `TransactionRepository` deriva el metodo `findByCreatedAtBetweenOrderByCreatedAtAsc`. Se insertan registros antes, al inicio, en el interior, al final y despues del intervalo; el resultado esperado incluye los tres registros internos y sus extremos.

Se repite el **mismo caso** con H2 y PostgreSQL 16. En `TransactionRepositoryH2Test` se usa `@DataJpaTest` con BD embebida. En `TransactionRepositoryPostgresTest` se usa `@DataJpaTest`, `@AutoConfigureTestDatabase(replace = NONE)`, `@Testcontainers` y `@ServiceConnection` para probar contra una instancia real aislada.

H2 es mas rapido y no requiere contenedor, pero no reproduce siempre el dialecto ni las particularidades de PostgreSQL. Testcontainers evita depender de una base manual preexistente y permite ver las diferencias de tipos, restricciones y SQL frente a la base real. La prueba con PostgreSQL se **omite** cuando no hay Docker; para demostrar el criterio de la rubrica debe ejecutarse sin omisiones.

## 4. Desarrollo del ejercicio C (2.5 puntos)

El consumidor `PaymentClient` envia JSON a `POST /payments/authorize` y procesa una respuesta HTTP:

- Exito: solicitud `ORDER-001`, monto `120.00`; respuesta HTTP `200`, `approved: true`, `authorizationId: AUTH-123`.
- Error: solicitud `ORDER-INVALID`, monto `-1.00`; respuesta HTTP `400`, `approved: false`, `errorCode: INVALID_AMOUNT`.

`PaymentClientPactTest` expresa ambos casos como interacciones de consumidor y al ejecutarse genera el archivo del contrato. `PaymentClientWireMockTest` replica ambas respuestas usando stubs HTTP, verifica que el cliente realmente envia solicitudes y que interpreta los resultados.

La verificacion del proveedor requiere que el equipo de PaymentsAPI ejecute estos pacts contra su implementacion real mediante Pact Provider JUnit 5, creando estados de proveedor equivalentes a ambos escenarios y comprobando ruta, metodo, encabezados, cuerpos y estados HTTP. Al no disponerse de implementacion de proveedor, **no se afirma** que dicha verificacion se haya efectuado.

## 5. Resultados de ejecucion

**Resultados reales de la primera ejecucion, antes de agregar la prueba de tasa cero:**

| Evidencia | Resultado |
|---|---|
| `mvn clean verify` | BUILD SUCCESS (8-dic-2026, 21:26:51 -05:00) |
| Pruebas ejecutadas | 32 |
| Pruebas fallidas | 0 (errores: 0) |
| Pruebas omitidas | 0, incluidas pruebas con PostgreSQL/Testcontainers |
| Mutation coverage (PIT) | 93 % (13/14 eliminadas) |
| Mutantes sobrevivientes | 1, `CommissionService.java` linea 21 |
| Archivo Pact generado | Verificar ruta en `target/pacts/` y tomar captura |

## 6. Conclusiones

Las pruebas unitarias comprueban las reglas de los tramos y la consistencia del redondeo. Las pruebas de integracion confirman que el repositorio devuelve fechas de un intervalo inclusivo, tanto con una base embebida como con un motor real. Los contratos ayudan a detectar incompatibilidades entre consumidor y proveedor, mientras WireMock permite ensayar respuestas HTTP sin depender de un servicio externo. PIT agrega un criterio mas exigente: una prueba es util cuando puede fallar ante una alteracion incorrecta de la implementacion.

## 7. Uso de IA

**Adaptar a lo verdaderamente realizado:** Se utilizo ChatGPT como apoyo para organizar el proyecto, proponer el codigo inicial, definir casos de prueba y redactar explicaciones. Como decision propia, el estudiante debe revisar/ajustar los tramos supuestos, validar las respuestas del contrato, ejecutar las pruebas y agregar los casos que sean necesarios luego de interpretar el reporte de PIT. La ejecucion y los resultados se documentaran unicamente despues de obtener evidencias reales.

## Registro de validacion y ultima correccion

Durante la ejecucion del 8 de diciembre de 2026, el estudiante obtuvo 30 pruebas exitosas y un error de arranque de WireMock. H2, PostgreSQL con Testcontainers y los contratos Pact completaron sus pruebas. Se corrigio la dependencia Maven por `org.wiremock:wiremock-jetty12:3.13.2` para soportar Jetty 12. **Resultado posterior a esta correccion confirmado**: `mvn clean verify` reporto 32 pruebas, sin fallos ni errores ni omisiones, y `BUILD SUCCESS`. PIT reporto 13 de 14 mutantes eliminados (93%) con 100% de cobertura de lineas. Se agrego una prueba dirigida a una tasa de cero; su resultado esta pendiente de validacion local.
