# ISWZ2202 - Estrategia de Pruebas

**Facultad de Ingenieria y Ciencias Aplicadas / Ingenieria de Software**  
**Estudiante:** Jeremy Tomaselly

Proyecto Java 21 + Maven para los tres ejercicios de la tarea. Se usa JUnit 5, Mockito, PIT, Spring Data JPA, H2, PostgreSQL con Testcontainers, Pact y WireMock.

> **Estado de validacion:** el estudiante confirmo en su Windows una primera ejecucion de **32 pruebas, 0 fallos, 0 errores, 0 omitidas y `BUILD SUCCESS`**, y una primera ejecucion de PIT con **13/14 mutantes eliminados (93%)**. Esta edicion agrega **un nuevo test** para la tasa cero y **aun requiere repetir Maven y PIT** en la PC. No se inventan resultados posteriores ni capturas.

## 1. Prerrequisitos

- JDK 21: `java -version`
- Maven 3.9+: `mvn -version`
- Docker Desktop en Windows o Docker Engine en Linux: `docker info`
- Conexion a Internet en la primera ejecucion para descargar dependencias Maven y la imagen `postgres:16-alpine`.
- Con **Podman**: Testcontainers necesita un socket Docker-compatible configurado; la alternativa mas sencilla para este proyecto es Docker Desktop.

## 2. Un solo comando para todas las pruebas

Desde la carpeta que contiene `pom.xml`, iniciar el motor Docker y ejecutar:

```bash
mvn clean verify
```

- `CommissionServiceTest` y `TieredCommissionRateProviderTest`: unitarias + Mockito.
- `TransactionRepositoryH2Test`: integracion con H2 y `@DataJpaTest`.
- `TransactionRepositoryPostgresTest`: **mismo escenario**, en PostgreSQL 16 con Testcontainers.
- `PaymentClientPactTest`: contrato consumidor exitoso y fallido.
- `PaymentClientWireMockTest`: respuestas HTTP 200 y 400 simuladas.

**Importante:** el test PostgreSQL tiene `@Testcontainers(disabledWithoutDocker = true)`. Si falta Docker, JUnit puede **omitirlo**. La ejecucion no puede contarse como evidencia del ejercicio B en Postgres si aparece `Skipped`. Comprobar que el reporte indique `0 skipped` y `0 failures` antes de entregar.

Reportes unitarios: `target/surefire-reports/`.
Contrato generado: `target/pacts/checkoutweb-paymentsapi.json` (nombre generado por Pact, comprobar la ruta real).

## 3. Ejercicio A: reglas de negocio y mutation testing

La consigna no proporciona porcentajes. Para tener resultados verificables, se adopta esta **suposicion explicita**:

| Tramo segun monto total | Tasa fija del tramo |
|---|---:|
| `0 <= monto <= 1000.00` | 5 % |
| `1000.00 < monto <= 5000.00` | 7 % |
| `monto > 5000.00` | 10 % |

La comision se calcula sobre el **monto completo** con la tasa del tramo (no es una tabla progresiva). Entradas monetarias son `BigDecimal`, con redondeo `HALF_UP` a **dos** decimales. Monto negativo es invalido y `null` provoca excepcion.

### Casos cubiertos

- Primer limite: `999.99`, `1000.00`, `1000.01`.
- Segundo limite: `4999.99`, `5000.00`, `5000.01`.
- Redondeo: `0.09 -> 0.00`, `0.10 -> 0.01`, `0.30 -> 0.02`.
- Cero, negativos, `null`, tasa nula o negativa y delegacion verificada con Mockito. Nueva prueba: **tasa cero devuelta por el proveedor**.
- Arrange/Act/Assert (preparar, ejecutar, verificar) y nombres de pruebas que expresan el comportamiento.

### PIT

Despues de `mvn clean verify`, ejecutar:

```bash
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Abrir `target/pit-reports/index.html` y luego las clases de `commission`.

**Que revisar:** puntaje de mutacion, mutantes `KILLED`, `SURVIVED` y `NO_COVERAGE`. Para sobrevivientes, copiar la linea y el mutador concreto al archivo `PIT-ANALISIS.md`, agregar un nuevo test que falle si esa mutacion existiera, reejecutar PIT y documentar el cambio del resultado real. Ejemplos de mutantes relevantes son cambiar `<=` por `<`, cambiar valores de tasas, eliminar el rechazo al negativo o alterar el redondeo. Los test de bordes y redondeo estan disenados para detectarlos, pero no se declara un numero de mutantes sin haber ejecutado PIT.

## 4. Ejercicio B: `@DataJpaTest` y PostgreSQL

`TransactionRepository` usa la consulta derivada:

```java
findByCreatedAtBetweenOrderByCreatedAtAsc(LocalDateTime start, LocalDateTime end)
```

El rango es **inclusivo** por ambos lados. Cada test inserta exactamente cinco transacciones: una anterior, una en inicio, una dentro, una en fin y una posterior. Debe regresar `START, INSIDE, END`.

| Aspecto | H2 | PostgreSQL/Testcontainers |
|---|---|---|
| Ejecucion | BD ligera en memoria | BD real efimera en contenedor |
| Fidelidad SQL | Emula la mayor parte de JPA, no todas las particularidades | Replica comportamiento PostgreSQL |
| Tipos/fechas | Conversiones y dialecto H2 pueden diferir | Tipos, dialecto y restricciones PostgreSQL reales |
| Rapidez | Generalmente mayor | Arranque mas lento |
| Dependencia | No necesita Docker | Necesita motor de contenedores |

Se usan `LocalDateTime` en vez de conversiones entre zonas horarias para aislar el objetivo: comprobar exactamente los bordes del intervalo. El test postgres impide que Spring sustituya la BD real por H2 con `replace = NONE`.

## 5. Ejercicio C: contrato y simulacion

**POST** `/payments/authorize`, `Content-Type: application/json`

Solicitud correcta:

```json
{"orderId":"ORDER-001","amount":120.00}
```

Respuesta `200`:

```json
{"approved":true,"authorizationId":"AUTH-123"}
```

Solicitud incorrecta:

```json
{"orderId":"ORDER-INVALID","amount":-1.00}
```

Respuesta `400`:

```json
{"approved":false,"errorCode":"INVALID_AMOUNT"}
```

`PaymentClientPactTest` genera/verifica **dos interacciones de consumidor** y escribe un archivo Pact. `PaymentClientWireMockTest` configura **dos stubs** y prueba el mismo consumidor HTTP. Estas pruebas no verifican por si solas un proveedor real.

### Como verificar el contrato desde el proveedor

1. Entregar a PaymentsAPI el JSON producido en `target/pacts` o publicarlo en un Pact Broker.
2. Levantar la implementacion real del proveedor en un entorno aislado.
3. Configurar la verificacion del proveedor mediante Pact JVM Provider JUnit 5 (`@Provider`, `@PactFolder`/Pact Broker, `@TestTemplate` y `PactVerificationInvocationContextProvider`).
4. Crear el estado `existe una orden aprobable` para que ORDER-001 acepte 120.00 y devuelva `AUTH-123` (o ajustar los ejemplos al sistema real). Crear el estado `existe una orden con monto invalido` para que devuelva `400 INVALID_AMOUNT`.
5. Ejecutar la verificacion para comprobar metodo, ruta, contenido y respuesta de **ambas interacciones**. Si una interaccion no coincide, el proveedor incumple el contrato.

Nota: el alcance del enunciado pide **definir un contrato de consumidor** y **describir** como verificar el proveedor; el codigo de proveedor no fue proporcionado en la consigna, por lo que no se finge una verificacion de un proveedor inexistente.

## 6. Evidencias para entregar

Crear la carpeta `evidencias/` con capturas propias:

1. `01-mvn-verify-verde.png`: terminal `mvn clean verify` con `BUILD SUCCESS` y resumen, sin errores.
2. `02-tests-ide.png`: todas las clases de pruebas verdes, incluido PostgreSQL (no omitido).
3. `03-pit-index.png`: pagina de PIT con puntaje real.
4. `04-pit-mutantes.png`: mutantes sobrevivientes/muertos del ejercicio A.
5. `05-contrato-pact.png`: `target/pacts` con las 2 interacciones JSON.
6. `06-postgres-container.png`: contenedor PostgreSQL activo durante la prueba (opcional pero recomendable).

Actualizar `PIT-ANALISIS.md` con resultados reales antes de la entrega. **No presentar capturas o metricas creadas artificialmente**.

## 7. Declaracion de uso de IA (editar para reflejar el trabajo real)

> Para la elaboracion de esta tarea utilice ChatGPT como apoyo en la organizacion del proyecto Maven, la propuesta inicial de clases y pruebas y la explicacion de JUnit, Mockito, PIT, JPA, Testcontainers, Pact y WireMock. Revise los limites de comisiones propuestos, los casos de fechas y las respuestas de la API, y modifique los ejemplos y comentarios de acuerdo con las reglas que decidi implementar. Ejecute las pruebas en mi entorno y analice los resultados antes de entregar. [**Conservar esta ultima frase solo si realmente se hizo**].

## 8. Fuentes tecnicas

- Spring Boot 3.5 dependency coordinates: https://docs.spring.io/spring-boot/3.5/appendix/dependency-versions/coordinates.html
- PIT Maven: https://pitest.org/quickstart/maven/
- Pact JVM JUnit 5 consumer: https://docs.pact.io/implementation_guides/jvm/consumer/junit5
- Pact JVM JUnit 5 provider: https://docs.pact.io/implementation_guides/jvm/provider/junit5
- WireMock Jupiter: https://wiremock.org/docs/junit-jupiter/
- Testcontainers: https://java.testcontainers.org/modules/databases/postgres/

## 9. Archivos adicionales

- `INFORME.md`: informe tecnico listo para completar con resultados y evidencias propias.
- `pacts-ejemplo/checkoutweb-paymentsapi.json`: ejemplo **escrito manualmente** de la estructura Pact V3; no debe confundirse con el artefacto generado automaticamente por `PaymentClientPactTest` en `target/pacts/`.

## 10. Correccion de compilacion Pact (8 de diciembre de 2026)

La primera distribucion contenia un error de compilacion en `PaymentClientPactTest.java` (anotacion `@Pact` y el argumento de `.headers(...)`). Esta version lo corrige:

- Importa `au.com.dius.pact.core.model.annotations.Pact`.
- Usa `.headers(Map.of("Content-Type", "application/json"))` como requiere Pact JVM 4.6.19.

Si ya extrajiste el proyecto y lo subiste a GitHub Desktop, **no es necesario volver a crear el repositorio**. Sustituye solamente `src/test/java/edu/udla/testing/payment/PaymentClientPactTest.java`, ejecuta `mvn clean verify` y, cuando compile y pase, registra el cambio con GitHub Desktop (Commit y Push).

## 11. Correccion WireMock / Jetty 12 (8 de diciembre de 2026)

En la primera ejecucion completa tras corregir Pact, la maquina del estudiante reporto **30 pruebas exitosas y 1 error de inicializacion** en `PaymentClientWireMockTest` (Jetty 11 no encontrado). Las pruebas de PostgreSQL con Testcontainers se ejecutaron y pasaron.

La nueva version de `pom.xml` sustituye `org.wiremock:wiremock` por `org.wiremock:wiremock-jetty12` (version 3.13.2), modulo oficialmente documentado para Jetty 12. Ver `CORRECCION-WIREMOCK.md`. Esa correccion fue **validada** por el estudiante: `mvn clean verify` completo exitosamente las 32 pruebas.


## 12. Test adicional basado en PIT (8 de diciembre de 2026)

**Resultado inicial real:** 14 mutantes, 13 eliminados, 1 superviviente, mutation coverage 93% y line coverage 100%. El mutante rojo estaba en `CommissionService.java` linea 21: `rate.signum() < 0`.

Se agrego `acceptsZeroRateWithoutThrowingAndReturnsZeroCommission()` a `CommissionServiceTest.java` usando Mockito. Esta prueba diferencia una tasa nula de una tasa **igual a cero** y pretende eliminar un cambio de frontera `rate.signum() <= 0`.

Para validar **esta version**:

```bash
mvn clean verify
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Se esperan **33 pruebas** y, si el mutante coincide con ese cambio de frontera, **14/14 mutantes eliminados**; esto es una expectativa, **no un resultado comprobado**. Actualizar `PIT-ANALISIS.md` y las evidencias con los resultados reales.
