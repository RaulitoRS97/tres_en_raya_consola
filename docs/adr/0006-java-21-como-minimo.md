# 0006 — Java 21 como mínimo

Estado: Aceptado (2026-12-30)

## Contexto
El juego pedía Java 11 sin que constara el motivo. No había prisa por seguridad: Temurin mantiene Java 11 al menos hasta 2032. El usuario quiere poder escribir el código con un Java más moderno, y la 1.4.0 va a reescribir buena parte de él.

## Decisión
Pedir Java 21, que tiene soporte largo.

Se descartó pedir Java 25, el más reciente con soporte largo: al decidirlo, Temurin no lo ofrecía para Windows ARM, y el 21 sí. Quien tenga la 25 también puede jugar.

## Consecuencias
- Quien juega no gana nada con el cambio, y quien tenga un Java anterior debe actualizarlo o quedarse en la 1.3.0.
- El código puede usar todo lo que trae Java 21, y nada posterior.
- GitHub prueba con la 21, que es la mínima, y con la 25.
- La versión está escrita en varios sitios. Si se cambia en el `pom.xml`, el test `losAvisosPidenElJavaDelPom` falla hasta que coinciden todos.
