# Mejoras

Última revisión: 2026-12-29 · completa · commit b5dfcd4. La M7 y la M8 las pidió el usuario el 2026-12-30.

Estados: **pendiente**; **planeada**, con el plan aprobado o ya programada; **hecha**, cuando el usuario confirma que funciona; **descartada**.

Orden propuesto para lo que queda de la 1.4.0: la M6, que termina de simplificar el código; después los fallos M4, M3 y M2; y al final lo que afecta a la publicación, M9 a M12 y M16. M13, M14 y M15 cambian lo que se ve y hay que decidirlas antes.

## Resumen
| # | Mejora | Tipo | Utilidad | Esfuerzo | Estado |
|---|---|---|---|---|---|
| M1 | Reforzar los tests antes de simplificar | Pruebas | Alta | Medio | Hecha |
| M2 | No borrar el historial de la terminal | Fallo | Alta | Pequeño | Pendiente |
| M3 | Que los errores al elegir casilla no muevan el tablero | Fallo | Alta | Pequeño | Pendiente |
| M4 | Pintar en verde las dos líneas si se gana con ambas | Fallo | Media | Pequeño | Pendiente |
| M5 | Unir los cuatro modos, los dos menús y los textos | Arquitectura | Alta | Medio | Hecha |
| M6 | Simplificar la máquina, el ganador y el dibujo | Arquitectura | Alta | Medio | Pendiente |
| M7 | Subir la versión mínima de Java | Mantenimiento | Media | Pequeño | Hecha |
| M8 | Pasar los textos a UTF-8 | Mantenimiento | Media | Pequeño | Hecha |
| M9 | Que GitHub monte el ZIP al subir la etiqueta | Mantenimiento | Media | Pequeño | Pendiente |
| M10 | No repetir las pruebas del mismo commit | Mantenimiento | Media | Pequeño | Pendiente |
| M11 | Incluir la licencia de Jansi en el JAR | Mantenimiento | Media | Pequeño | Pendiente |
| M12 | Quitar los avisos al repetir `mvn package` | Mantenimiento | Baja | Pequeño | Pendiente |
| M13 | Decir en el menú quién empieza | Uso | Media | Pequeño | Pendiente |
| M14 | Repetir partida con Enter | Novedad | Media | Pequeño | Pendiente |
| M15 | Tratar siempre de usted | Uso | Baja | Pequeño | Pendiente |
| M16 | Completar el README | Mantenimiento | Baja | Pequeño | Pendiente |

## Pendientes

### M2 — No borrar el historial de la terminal
- **Hoy:** quien abre el juego desde una terminal en uso pierde todo lo que había antes en ella.
- **Propuesta:** usar la pantalla alternativa de la terminal, como hacen `vim` o `less`, y volver a la normal al salir.
- **Dónde:** en `UsoTresEnRaya`, la secuencia `ESC[3J` de `borrarConsola` y el arranque en `main`.
- **A quién afecta:** a quien lo abre con `java -jar` o con el script desde una terminal abierta. Con doble clic no se nota.
- **Prueba:** reproducido. De 77 líneas de historial quedan 0.
- **Riesgo:** en ventanas muy bajas ya no se podría subir a ver el tablero, y si el juego fallara no se vería el error. Hay que probarlo en Windows.

### M3 — Que los errores al elegir casilla no muevan el tablero
- **Hoy:** cada error se escribe debajo y baja la pantalla 4 líneas. En una ventana de 24 filas, con un solo error ya no se ve casi toda la primera fila del tablero.
- **Propuesta:** borrar y volver a dibujar el tablero antes de mostrar el error, como ya hacen los menús.
- **Dónde:** `mostrarErrorPosicion`, en `UsoTresEnRaya`.
- **A quién afecta:** a cualquiera que se equivoque de casilla en una ventana pequeña.
- **Prueba:** reproducido en un terminal simulado de 24x80.
- **Riesgo:** mientras se ve el error no se lee a quién le toca. Cambian tres tests: `laCasillaOcupadaTieneSuPropioError`, `losMenusYLosErroresSalenEnLosDosIdiomas` y `cadaModoNombraASusJugadoresYAcabaConSuMensaje`, que podría fallar unas veces sí y otras no según la esquina en la que empiece la máquina.

### M4 — Pintar en verde las dos líneas si se gana con ambas
- **Hoy:** si la última ficha cierra dos líneas, solo una sale en verde.
- **Propuesta:** marcar todas las casillas de las líneas completas.
- **Dónde:** `getDibujaTablero`, en `LogicaTresEnRaya`, donde elige `pos1`, `pos2` y `pos3`.
- **A quién afecta:** a dos jugadores. Contra la máquina no puede pasar.
- **Prueba:** reproducido con 2, 5, 3, 6, 4, 9, 7, 8, 1: las X hacen 1-2-3 y 1-4-7, y la segunda no se marca entera.
- **Riesgo:** bajo; solo cambia el color. Sale casi sola al hacer M6.

### M6 — Simplificar la máquina, el ganador y el dibujo
- **Hoy:** la máquina usa unas 40 condiciones escritas a mano solo para ganar, tapar y defenderse, y elige las demás casillas con pasos numerados como 1.1 y 2.1. Buscar un ganador ocupa 50 líneas.
- **Propuesta:** una tabla con las 8 líneas y métodos cortos que la recorran. Es el código que cambia, no las reglas ([ADR 0003](adr/0003-la-maquina-juega-con-reglas.md)).
- **Dónde:** en `LogicaTresEnRaya`, `getGanaJugador`, `getDibujaTablero`, `calcularMensajesInterfaz` y lo que usa `setMueveOrdenador`.
- **A quién afecta:** a quien mantiene el código.
- **Prueba:** comprobado con un prototipo anterior a la M5: de 516 a 173 líneas, y 0 jugadas distintas en todas las partidas posibles. Hoy el fichero tiene 502.
- **Riesgo:** cambiar alguna jugada sin querer. Lo detectan los tests de M1, que dicen que algo ha cambiado pero no qué: para verlo hay que comparar la lista de partidas con la de la versión anterior.

### M9 — Que GitHub monte el ZIP al subir la etiqueta
- **Hoy:** el ZIP de cada versión se monta a mano, y nada impide publicar una etiqueta que no coincida con el `pom.xml`.
- **Propuesta:** un workflow que, al subir una etiqueta `v*`, compruebe la versión, monte el ZIP y deje la publicación en borrador para escribir las notas.
- **Dónde:** `.github/workflows/`, un fichero nuevo.
- **A quién afecta:** a quien publica, una vez por versión.
- **Prueba:** los pasos se simularon en local. El workflow no se puede probar sin subirlo.
- **Riesgo:** compila de nuevo solo en Linux, así que antes de etiquetar hay que esperar a que `master` esté en verde.

### M10 — No repetir las pruebas del mismo commit
- **Hoy:** el mismo commit se prueba en `master`, en `dev` y en la etiqueta, y también cuando solo cambia el README. Los trabajos de macOS se quedan en cola, y a veces GitHub los cancela y sale en rojo sin motivo.
- **Propuesta:** no lanzar las pruebas en `dev`, en las etiquetas ni con cambios que solo toquen documentos.
- **Dónde:** `.github/workflows/tests.yml:5`.
- **A quién afecta:** a quien sube cambios.
- **Prueba:** comprobado en el historial de ejecuciones.
- **Riesgo:** un commit que solo toque documentos quedará sin marca de pruebas.

### M11 — Incluir la licencia de Jansi en el JAR
- **Hoy:** el JAR lleva Jansi dentro, con licencia Apache 2.0, que pide entregar una copia. No está ni en el JAR ni en el ZIP.
- **Propuesta:** añadir el texto en `src/main/resources/META-INF/` y nombrarla en el README.
- **Dónde:** `src/main/resources/META-INF/`, un fichero nuevo, y el README.
- **A quién afecta:** a quien recibe el juego.
- **Prueba:** comprobado: ningún fichero de licencia dentro del JAR.
- **Riesgo:** ninguno conocido.

### M12 — Quitar los avisos al repetir `mvn package`
- **Hoy:** la segunda vez que se compila sin `clean` salen 19 avisos. El JAR sale bien, pero asustan.
- **Propuesta:** una propiedad en el `pom.xml`, `maven.jar.forceCreation`.
- **Dónde:** `pom.xml:15`.
- **A quién afecta:** a quien compila.
- **Prueba:** reproducido; con la propiedad salen 0.
- **Riesgo:** ninguno conocido.

### M13 — Decir en el menú quién empieza
- **Hoy:** «Jugador Vs IA» e «IA Vs Jugador» solo se diferencian en quién mueve primero, y no se explica.
- **Propuesta:** «Jugador Vs IA (empieza el jugador).» y «IA Vs Jugador (empieza la IA).», también en inglés.
- **Dónde:** `messages.properties`, `menu.mensajeOpc2` y `menu.mensajeOpc3`, en los dos idiomas.
- **A quién afecta:** a quien juega por primera vez.
- **Prueba:** opinión. Cabe en el recuadro.
- **Riesgo:** hay que rehacer la captura del menú.

### M14 — Repetir partida con Enter
- **Hoy:** para jugar otra igual hay que volver al menú y elegir el mismo modo.
- **Propuesta:** al terminar, Enter juega otra y 0 vuelve al menú.
- **Dónde:** el final de `jugarPartida`, en `UsoTresEnRaya`, y el texto `esperarEnter.mensajeContinuar`.
- **A quién afecta:** a quien juega varias seguidas.
- **Prueba:** opinión, con un prototipo que funciona.
- **Riesgo:** quien pulse Enter sin leer empieza otra partida. Hay que rehacer la captura del final.

### M15 — Tratar siempre de usted
- **Hoy:** el juego dice «introduzca su posición» y, si hay un error, «introduce un valor válido».
- **Propuesta:** pasar a usted los tres textos que tutean.
- **Dónde:** `messages.properties`, `jugarPartida.mensaje.pierde.jugador` y los dos errores de `recogerPosicion`.
- **A quién afecta:** a quien juega en español.
- **Prueba:** comprobado en el fichero.
- **Riesgo:** bajo; cambian varios textos esperados en los tests.

### M16 — Completar el README
- **Hoy:** habla de «dos opciones principales» y el menú tiene cuatro modos. Tampoco dice el tamaño mínimo de la ventana.
- **Propuesta:** nombrar los cuatro modos, y avisar de que hacen falta 60 columnas y de que con 30 filas se ve todo.
- **Dónde:** `README.md:4` y el apartado «Cómo ejecutarlo».
- **A quién afecta:** a quien llega al proyecto.
- **Prueba:** comprobado: con 59 columnas el borde derecho salta de línea.
- **Riesgo:** ninguno conocido.

## Hechas

Lo hecho en la 1.3.0 está en [su publicación](https://github.com/RaulitoRS97/tres_en_raya_consola/releases/tag/v1.3.0).

### M1 — Reforzar los tests antes de simplificar
- **Hoy:** programada y subida en la rama `reforzar-tests` (commit 93088af). De 23 tests se pasa a 31.
- **Prueba:** en GitHub pasan en los tres sistemas (commit 10ba893, que los incluye).
- **Confirmada por el usuario** el 2026-12-31.
- **Riesgo:** ninguno para quien juega; el juego no cambia.

### M5 — Unir los cuatro modos, los dos menús y los textos
- **Hoy:** en la 1.3.0, los cuatro modos son el mismo código copiado cuatro veces, y los dos menús también se repiten. Cada cambio hay que hacerlo en varios sitios.
- **Plan aprobado el 2026-12-30**, desde el commit 0ce7753: un solo método para jugar, `jugarPartida`, que recibe si la máquina mueve las X y si mueve las O; un solo `menu`; un texto por opción o mensaje, con la ficha aparte como `%s`; y un tablero nuevo en cada partida en lugar de reiniciar siempre el mismo.
- **A quién afecta:** a quien mantiene el código. Quien juega no nota nada.
- **Prueba:** programada en la rama `unir-partidas`. `UsoTresEnRaya` baja de 463 a 255 líneas y los textos de 167 a 98. La pantalla sale idéntica a la 1.3.0, con colores, en miles de sesiones al azar. Se quita el test `alReiniciarQuedaIgualQueUnJuegoNuevo`, porque ya no hay nada que reiniciar.
- **Riesgo:** cambiar un mensaje, un color o un borde sin querer. Lo vigilan los tests; el de los colores de los menús y los mensajes, `losMenusYLosMensajesTienenSusColores`, es nuevo.
- **Confirmada por el usuario** el 2026-12-31. Falta que pase en GitHub.

### M7 — Subir la versión mínima de Java
- **Hoy:** la 1.3.0 pide Java 11, sin que conste el motivo.
- **Plan aprobado el 2026-12-30**, desde el commit 10ba893: pedir Java 21 en el `pom.xml`, en GitHub (que probará con la 21 y la 25), en los avisos de los dos scripts y en los documentos. El motivo, en el [ADR 0006](adr/0006-java-21-como-minimo.md).
- **A quién afecta:** a quien juega con un Java anterior. La 1.3.0 le sigue funcionando.
- **Prueba:** programada en la rama `java-21`. La pantalla sale idéntica y pasan los 32 tests, con uno nuevo que comprueba que todos los avisos piden el Java del `pom.xml`. No hace falta actualizar los plugins ni JUnit.
- **Riesgo:** quien tenga un Java anterior verá un error técnico, `UnsupportedClassVersionError`. Los scripts añaden debajo que hace falta Java 21; con `java -jar` no sale ese aviso.
- **En GitHub** (commit 0ce7753, que la incluye): pasa con Java 21 en los tres sistemas, y con la 25 en Windows y Linux. El trabajo de macOS con la 25 se canceló por falta de máquinas.
- **Confirmada por el usuario** el 2026-12-31.

### M8 — Pasar los textos a UTF-8
- **Hoy:** en la 1.3.0, `messages.properties` está en ISO-8859-1 y el resto del proyecto en UTF-8. `git diff` y muchos editores enseñan mal las tildes.
- **Plan aprobado el 2026-12-30**, desde el commit d53926d: convertir el fichero, comprobar en `MessagesTest` que sigue en UTF-8 y corregir lo que dice que está en ISO-8859-1.
- **A quién afecta:** a quien edite los textos. Quien juega no nota nada.
- **Prueba:** programada en la rama `textos-utf8`. La pantalla sale idéntica en los dos idiomas, y los tests detectan las siete formas de estropear los textos que se probaron.
- **Riesgo:** Eclipse abre los `.properties` como ISO-8859-1 y enseña mal las tildes si no se le indica. El ajuste está en el README.
- **En GitHub** (commit 0ce7753): el mismo resultado que la M7.
- **Confirmada por el usuario** el 2026-12-31.

## Descartadas
- Cambiar la máquina por minimax. Ganaría menos veces en general ([ADR 0003](adr/0003-la-maquina-juega-con-reglas.md)).
- Elegir el idioma según el sistema. Quien habla español con el sistema en inglés, catalán o gallego vería el juego en inglés.
- Dependabot. Solo hay dos librerías, y basta con mirarlas al preparar cada versión.
- Actualizar los plugins de Maven y JUnit. Funcionan también con Java 21 y no tienen avisos de seguridad.
