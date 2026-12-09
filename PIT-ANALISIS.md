# Analisis de Mutation Testing (PIT)

**Seccion A / CommissionService + TieredCommissionRateProvider**

## Objetivo

Comprobar que la suite no solo ejecuta lineas, sino que detecta cambios incorrectos en condiciones de borde, tasas, validaciones y operaciones monetarias.

## Metodo de ejecucion

1. `mvn clean verify` (confirmar verde).
2. `mvn test-compile org.pitest:pitest-maven:mutationCoverage`.
3. Abrir `target/pit-reports/index.html` y consultar `commission`.

## Resultados reales (COMPLETAR tras ejecutar)

- Fecha de ejecucion: _______________________________
- Mutantes totales: _________________________________
- Killed: __________________________________________
- Survived: ________________________________________
- No coverage: _____________________________________
- Mutation coverage: _______________________________%
- Test strength: ___________________________________%

> Sin ejecutar PIT no es correcto asignar datos a esta tabla. No confundir cobertura de lineas con cobertura de mutacion.

## Investigacion de mutantes sobrevivientes

| Clase / linea | Mutacion exacta observada | Por que sobrevivia | Test nuevo que la mato | Resultado antes/despues |
|---|---|---|---|---|
| (agregar) | (agregar) | (agregar) | (agregar) | (agregar) |

### Casos candidatos para nuevos tests

- Si sobrevive una sustitucion de comparacion en `1000` o `5000`, reforzar `1000.00` y `5000.00` y verificar porcentaje **y monto**.
- Si sobrevive cambio de redondeo, probar mitad exacta (ej. `0.10 * 0.05 = 0.005` -> `0.01`) y justo abajo (`0.09 * 0.05 = 0.0045` -> `0.00`).
- Si sobrevive eliminar validacion negativa, `assertThrows` con `-0.01` y Mockito `verify(..., never())`.
- Si sobrevive una mutacion en una rama no cubierta, agregar un caso que fuerce esa rama y compare el resultado concreto.

## Conclusion propuesta (editar despues del reporte real)

Las pruebas de limites distinguen los tres tramos de comision; las de redondeo detectan cambios en la politica monetaria; y las de entradas invalidas detectan errores de validacion. El puntaje real de PIT, los mutantes sobrevivientes y las mejoras realizadas se reportan arriba.
