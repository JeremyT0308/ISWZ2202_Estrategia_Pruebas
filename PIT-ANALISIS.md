# Analisis de Mutation Testing (PIT)

**ISWZ2202 — Ejercicio A**  
**Estudiante:** Jeremy Tomaselly  
**Fecha de ejecucion inicial:** 8 de diciembre de 2026 (21:27 hora -05:00)

## Resultado inicial verificado con evidencias reales

- Pruebas del proyecto en `mvn clean verify`: **32**, con **0 fallos, 0 errores y 0 omitidas** (`BUILD SUCCESS`).
- PIT sobre paquete `edu.udla.testing.commission`: **2 clases**, cobertura de lineas **24/24 = 100%**.
- Mutaciones generadas: **14**, eliminadas: **13**, supervivientes: **1**, sin cobertura: **0**.
- Mutation coverage y test strength: **13/14 = 93%** (redondeado).
- `TieredCommissionRateProvider.java`: **9/9 = 100%**.
- `CommissionService.java`: **4/5 = 80%**.

Los valores anteriores son anteriores a la prueba nueva y proceden de la salida real de Maven/PIT y de las capturas del informe HTML facilitadas por el estudiante.

## Analisis del mutante sobreviviente

**Clase:** `CommissionService.java`, **linea 21**.

```java
if (rate.signum() < 0) {
    throw new IllegalArgumentException("La tasa no puede ser negativa");
}
```

En el informe PIT, la linea 21 aparece en rojo. Una mutacion de limite probable en esa expresion sustituye `rate.signum() < 0` por `rate.signum() <= 0`. Para distinguir ambas condiciones, hay que probar una **tasa de exactamente cero**: la implementacion original debe permitirla, mientras que la mutada la rechazaria. Las pruebas anteriores incluian tasas positivas y negativas, pero ninguna tasa igual a cero retornada por el proveedor simulado.

**Correccion propuesta:** se agrego el test `acceptsZeroRateWithoutThrowingAndReturnsZeroCommission()` a `CommissionServiceTest.java`. Utiliza Mockito para devolver tasa `0.00`, ejecuta el calculo, comprueba resultado `0.00` a dos decimales y verifica que se consulto el proveedor.

**Nota de exactitud:** la captura mostraba la linea roja pero no el listado completo de mutaciones bajo esa linea; consultar la seccion `Mutations` de `CommissionService.java.html` para confirmar el nombre exacto del mutador. Aun no se ha reejecutado PIT despues de agregar el test. No debe anotarse **14/14 (100%)** sin obtenerlo realmente.

## Validacion pendiente del nuevo test

1. Ejecutar `mvn clean verify` con Docker activo. Se esperan **33 pruebas**, **0 errores**, **0 fallos**, **0 omitidas** y `BUILD SUCCESS`.
2. Ejecutar `mvn test-compile org.pitest:pitest-maven:mutationCoverage`.
3. Abrir `target/pit-reports/index.html` y `edu.udla.testing.commission/CommissionService.java.html`.
4. Capturar el nuevo resumen real. Si el mutante es el cambio de limite descrito, se espera **14/14 (100%)**, pero verificarlo antes de declararlo como resultado.

## Interpretacion

La cobertura de lineas del 100% no garantizaba que las pruebas detectaran todos los defectos: un cambio sutil de operador en la comprobacion de tasa negativa aun podia escapar. Se agrego un test dirigido al valor frontera cero, usando el patron preparar-ejecutar-verificar.
