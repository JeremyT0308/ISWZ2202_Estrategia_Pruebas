# Correccion del arranque WireMock / Jetty 12

**Estudiante:** Jeremy Tomaselly

## Evidencia observada (ejecucion local del estudiante, 8 de diciembre de 2026)

`mvn clean verify` compilo el proyecto y ejecuto 31 pruebas: 30 correctamente, sin fallos de asercion, y una con error de inicializacion de WireMock (`FatalStartup: Jetty 11 is not present and no suitable HttpServerFactory extension was found`). Las pruebas JPA sobre H2 y PostgreSQL 16 (Testcontainers) pasaron; las dos interacciones Pact tambien pasaron.

## Causa y correccion

Se utilizaba `org.wiremock:wiremock:3.13.2`, que espera Jetty 11 en esa configuracion. Se reemplazo la dependencia en `pom.xml` por `org.wiremock:wiremock-jetty12:3.13.2`, que incorpora la implementacion del servidor HTTP para Jetty 12. No fue necesario modificar las pruebas de `PaymentClientWireMockTest.java`.

Referencia: https://wiremock.org/docs/jetty-12/

## Validacion pendiente

Esta correccion **aun no se ha ejecutado** en la maquina del estudiante. Para comprobarla, abrir CMD desde la carpeta del `pom.xml` con Docker Desktop encendido y ejecutar:

```cmd
mvn clean verify
```

Confirmar que el resultado sea `BUILD SUCCESS`, `Tests run: 32` si se ejecutan los dos tests WireMock, y `Failures: 0, Errors: 0, Skipped: 0`. **No afirmar que se hayan superado las 32 pruebas antes de disponer del log real.**

Luego ejecutar PIT:

```cmd
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Revisar `target/pit-reports/index.html` y documentar los mutantes supervivientes en `PIT-ANALISIS.md`. Guardar capturas autenticas en `evidencias/`.
