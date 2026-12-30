# 0005 — Colores que se leen con cualquier fondo

Estado: Aceptado (2026-12-29). Retrospectivo; el motivo sale del commit a1f7487.

## Contexto
Los textos eran blancos, y el amarillo y el cian, muy claros. En una terminal de fondo claro casi no se leía nada, y en algunas el marco salía negro sobre negro.

## Decisión
Usar el color de texto de la propia consola en lugar del blanco, los tonos normales de cian, verde y amarillo en lugar de los brillantes, y un gris fijo para el marco. El rojo sigue siendo el brillante. Todos se definen una sola vez, en `UsoTresEnRaya`.

## Consecuencias
- Se lee con fondo oscuro y claro, aunque en oscuro los colores quedan algo más apagados.
- Los nombres de algunas constantes ya no describen su color: `BLANCO` es el color de texto de la consola, y `CYAN_BRILLANTE` ya no es el tono brillante.
