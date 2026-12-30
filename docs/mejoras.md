# Versión 1.4.0

Simplificar el código por dentro y arreglar tres fallos. Cada paso va en su rama.

- [ ] **1. Reforzar los tests**, para que avisen si algo cambia al simplificar. En la rama `reforzar-tests`, a falta de que pase en GitHub.
- [ ] **2. Unir los cuatro modos de juego, los dos menús y los textos.** La pantalla tiene que salir idéntica a la 1.3.0. Al comparar los dos JAR hay que usar `java -Djansi.mode=force`, porque sin eso se pierden los colores y los borrados.
- [ ] **3. Simplificar la máquina y el tablero** con una tabla de las 8 líneas, sin cambiar ninguna jugada.
- [ ] **4. Arreglar los fallos de la pantalla.**
- [ ] **5. Publicación, README y versión.** Que GitHub monte el ZIP al subir la etiqueta, no repetir las pruebas del mismo commit e incluir la licencia de Jansi.

Por decidir, porque cambian lo que se ve: decir en el menú quién empieza en cada modo, y repetir la partida con Enter sin volver al menú.

## Fallos pendientes

- **Con dos líneas ganadoras a la vez, solo una sale en verde** (paso 3). Pasa entre dos jugadores, por ejemplo con 2, 5, 3, 6, 4, 9, 7, 8, 1.
- **Cada error al elegir casilla baja la pantalla 4 líneas** (paso 4), y en una ventana pequeña el tablero se sale por arriba. Al arreglarlo, el test `cadaModoNombraASusJugadoresYAcabaConSuMensaje` puede fallar unas veces sí y otras no: en una de sus partidas, según la esquina en la que empiece la máquina, sale un error o no, y el turno se repetiría.
- **Al abrir el juego se borra el historial de la terminal** (paso 4). Hay que probarlo en Windows.
