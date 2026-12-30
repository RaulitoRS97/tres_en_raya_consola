# 0002 — Un único JAR generado con Maven

Estado: Aceptado (2026-12-28). Retrospectivo; el motivo sale de los commits 205f9eb y 6fb039c, y del README de la 1.2.

## Contexto
Hasta la 1.2 el JAR se montaba a mano: había que borrar la primera línea de cada `.java`, compilar y escribir el manifiesto. La única librería, commons-lang3, se guardaba en el repositorio, en `jarsExternos`.

## Decisión
Usar Maven con la estructura `src/main` y `src/test`, y generar con `maven-shade-plugin` un solo JAR con las librerías dentro.

## Consecuencias
- Para jugar bastan Java, el JAR y el script de cada sistema.
- Las librerías se declaran en el `pom.xml` y no se suben al repositorio.
- La versión se escribe solo en el `pom.xml`. Maven la copia en `version.properties`, de donde la lee la portada.
- La versión mínima de Java se fijó en la 11 sin que conste el motivo. Desde la 1.4.0 es la 21 ([ADR 0006](0006-java-21-como-minimo.md)).
