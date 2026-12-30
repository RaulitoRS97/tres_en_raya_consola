# 0001 — Jansi y scripts de arranque en lugar de la Lanzadera

Estado: Aceptado (2026-12-28). Retrospectivo; el motivo sale del commit 205f9eb.

## Contexto
El juego usa colores ANSI, y la consola de Windows no los muestra si no se activan. Hasta la 1.2 lo hacía la clase `Lanzadera`, que escribía una clave en el registro de Windows y abría el juego en otra consola. Solo reconocía Windows 10 y Linux: en macOS, y en Windows 11 con un Java reciente, terminaba sin abrir el juego ni avisar.

## Decisión
Activar los colores con la librería Jansi al arrancar y dejar la consola como estaba al salir. Abrir el juego con doble clic mediante `TresEnRaya.bat` y `TresEnRaya.command`.

## Consecuencias
- No se toca el registro de Windows.
- El juego depende de Jansi, que lleva una parte nativa para cada sistema.
- Hay dos scripts que mantener. Avisan si falta Java o el JAR.
- Si la salida no es una consola, Jansi quita los colores. Para conservarlos: `-Djansi.mode=force`.
