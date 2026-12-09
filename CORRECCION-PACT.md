# Correccion de los errores de `mvn clean verify`

**Estudiante:** Jeremy Tomaselly  
**Fecha:** 8 de diciembre de 2026

La ejecucion aportada por el estudiante confirma que Java 21, Maven 3.10.0 y Docker Desktop estan funcionando. El proyecto compilo sus nueve fuentes principales, pero fallaron cinco errores de compilacion en la clase `PaymentClientPactTest.java`.

## Cambios aplicados

1. El import `au.com.dius.pact.consumer.Pact` fue sustituido por `au.com.dius.pact.core.model.annotations.Pact`.
2. Los cuatro llamados a `.headers("Content-Type", "application/json")` fueron sustituidos por `.headers(Map.of("Content-Type", "application/json"))`.
3. Se agrego `import java.util.Map`.

Ambas correcciones corresponden a la API de Pact JVM 4.6.19.

## Comprobacion posterior a la correccion

Desde el directorio que contiene `pom.xml`:

```cmd
mvn clean verify
```

**Estado:** se requiere ejecutar el proyecto en la computadora del estudiante. No se afirma que la suite completa haya pasado porque este entorno no tiene Maven ni Docker para efectuar la ejecucion.

Luego, con el build verde:

```cmd
mvn test-compile org.pitest:pitest-maven:mutationCoverage
```

Abrir `target\pit-reports\index.html` y documentar los resultados reales.

Fuentes: https://docs.pact.io/implementation_guides/jvm/consumer/junit5 y https://docs.pact.io/implementation_guides/jvm/consumer/junit
