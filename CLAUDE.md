# Tres en raya por consola

Juego personal en Java con Maven, en español e inglés. Funciona en Windows, macOS y Linux. El repositorio es público: ni datos personales, ni rutas del equipo, ni fallos de seguridad sin arreglar.

## Reglas absolutas

- **Los commits, las subidas, las etiquetas y las publicaciones los hace y firma el usuario.** No hacerlos ni ofrecerse a hacerlos.
- Mensajes de commit en español, con tipo (`feat`, `fix`, `docs`…) y sin `Co-Authored-By` ni líneas parecidas.
- Cada mejora sigue estos pasos: planear, programar, revisar los cambios, revisar los tests, actualizar los documentos y commit. Una mejora, un commit. Están en [docs/mejoras.md](docs/mejoras.md).
- Cada mejora va en su rama, que sale de la última terminada. Al publicar una versión, la última se fusiona en `master`, y `dev` se deja igual que `master`.

## No tocar sin preguntar

- **La máquina no pierde nunca** ([ADR 0003](docs/adr/0003-la-maquina-juega-con-reglas.md)). Los tests fijan también cómo juega: si fallan los números de `LogicaTresEnRayaTest`, ha cambiado alguna jugada. No se actualizan para que pasen.
- **Los textos** que ve quien juega, en los dos idiomas.
- **Los colores** ([ADR 0005](docs/adr/0005-colores-para-cualquier-fondo.md)).

## Ficha del flujo

- Hace falta Java 21 o superior y Maven.
- Compilar, probar y crear el JAR: `mvn package`
- Probar todo: `mvn test` · una parte: `mvn test -Dtest=LogicaTresEnRayaTest`
- Arrancar: `java -jar target/TresEnRaya.jar`, `./TresEnRaya.command` (macOS y Linux) o `TresEnRaya.bat` (Windows)
- Arrancar con datos de prueba: es lo mismo. No usa red, cuentas ni ficheros. Una partida entera sin teclado: `printf '1\n1\n4\n2\n5\n3\n\n0\n' | java -Djansi.mode=force -jar target/TresEnRaya.jar`
- Probar a mano: abrirlo con el script en una ventana de terminal y mirar la portada, el menú en los dos idiomas, una partida que gane alguien y un error al elegir casilla. Los marcos deben cuadrar.
- GitHub Actions repite `mvn package` y arranca el juego en Windows, Linux y macOS con cada subida. Si macOS falla con «not acquired by Runner», faltaban máquinas en GitHub y no es el código: se relanza más tarde con *Re-run failed jobs*.
- Documentación: ADR en `docs/adr/`, idioma español

## Convenciones

- Los nombres y los comentarios van en español. Los `.java` llevan tabuladores, y sus comentarios, por costumbre, no llevan tildes.
- Los `.java` y `messages.properties` están en UTF-8. Eclipse abre los `.properties` como ISO-8859-1 y puede estropear las tildes al guardar; el ajuste está en el README. Los tests avisan.
- Las claves de los textos se escriben enteras en el código, sin el prefijo `ES.` o `EN.`. No se montan a trozos: un test compara las del código con las del fichero.
- Los tests que usan `UsoTresEnRaya` en el mismo proceso llevan `@ResourceLock(Resources.SYSTEM_OUT)`, porque se ejecutan a la vez y comparten la consola y el idioma.
- Para comprobar que la pantalla no ha cambiado, comparar con el JAR publicado ejecutando los dos con `-Djansi.mode=force`. Sin eso, al redirigir la salida se pierden los colores y los borrados. El JAR está en el ZIP de la [última versión](https://github.com/RaulitoRS97/tres_en_raya_consola/releases/latest). La versión de la portada siempre será distinta, y la máquina empieza en una esquina al azar, así que contra ella hay que fijar el azar en los dos.

## Dónde está cada cosa

- [README.md](README.md): qué es, cómo se instala y cómo se juega.
- [docs/mejoras.md](docs/mejoras.md): mejoras pendientes, hechas y descartadas.
- [docs/adr/](docs/adr/README.md): decisiones que condicionan el trabajo, y su motivo.
