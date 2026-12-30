# Descripción
Clásico Juego del *Tres En Raya*.
# Funcionamiento
El juego se lleva a cabo por **consola**, el usuario a través de un menú dispone de dos opciones principales, jugar contra un jugador o contra la máquina (La máquina no tiene diferentes niveles de inteligencia, dispone solo de uno, y es el máximo, no se le puede ganar, como mucho empatar, independientemente de que se empiece primero o no).

En cada turno se escribe el número de la casilla (del **1** al **9**) y se pulsa **Enter**; cuando le toca a la máquina, basta con pulsar **Enter** para que mueva. En cualquier turno se puede escribir **0** para abandonar la partida y volver al menú, y en el menú el **0** cierra el juego.

El juego está en **español** e **inglés**, y el idioma se cambia con la opción **5** del menú.
# Cómo ejecutarlo
Hace falta **Java 21** o superior. Descarga el ZIP de la [última versión](https://github.com/RaulitoRS97/tres_en_raya_consola/releases/latest), descomprímelo y, para jugar:

- **Windows:** doble clic en `TresEnRaya.bat`.
- **macOS y Linux:** doble clic en `TresEnRaya.command` (en Linux, según el escritorio, hay que elegir *Ejecutar en un terminal*).
- **Desde cmd, PowerShell, Windows Terminal o la terminal de macOS y Linux:** `java -jar TresEnRaya.jar`. En Git Bash, para que los marcos se vean bien: `java -Dstdout.encoding=UTF-8 -jar TresEnRaya.jar`

Si macOS bloquea `TresEnRaya.command` por venir de Internet, abre Terminal en esa carpeta y ejecuta `java -jar TresEnRaya.jar`, o autorízalo en *Ajustes del Sistema > Privacidad y seguridad*.

También puedes generar el juego a partir del código, con [Maven](https://maven.apache.org) instalado:

```bash
mvn package
```

Esto crea `target/TresEnRaya.jar`, que ya lleva dentro todo lo necesario. Los dos scripts lo encuentran ahí, así que se abre igual, con doble clic. Para pasarle el juego a otra persona basta con el JAR y el script de su sistema en la misma carpeta.
# Capturas
### 1. Portada inicial al ejecutar el programa:
![Captura portada](https://raw.githubusercontent.com/RaulitoRS97/tres_en_raya_consola/master/capturas/CapturaPortada.png)
### 2. Menú con las diferentes opciones:
![Captura menú](https://raw.githubusercontent.com/RaulitoRS97/tres_en_raya_consola/master/capturas/CapturaMenu.png)  
### 3. Tablero en mitad de la partida:
![Captura mitad partida](https://raw.githubusercontent.com/RaulitoRS97/tres_en_raya_consola/master/capturas/CapturaMitadPartida.png)  
### 4. Tablero al finalizar la partida:
![Captura final partida](https://raw.githubusercontent.com/RaulitoRS97/tres_en_raya_consola/master/capturas/CapturaFinalPartida.png)  
# Notas
Aunque está hecho en consola, la **interfaz es muy intuitiva y vistosa**, hace uso de caracteres **ASCII extendido**, y usa distintos colores gracias a los **códigos de escape ANSI**, los cuales por defecto se soportan en la mayoría de consolas de **Linux**, y en **Windows 10 y 11** el propio juego los activa al arrancar mediante la librería [Jansi](https://github.com/fusesource/jansi), sin modificar el registro, y deja la consola como estaba al salir. Los colores están elegidos para que se lean tanto con fondo oscuro como con fondo claro.

Importante decir que la ejecución del programa funcionará correctamente en consola *cmd* o *bash*, pero en las consolas de los *IDE's* normalmente se verá sin colores, porque su salida no es un terminal; si tu IDE interpreta los **códigos ANSI** (Eclipse lo hace desde la versión 2022-09), añade `-Djansi.mode=force` a los argumentos de la máquina virtual (*VM arguments*). Además, a la hora de desarrollar, hay que tener cierto cuidado con la codificación que le damos a nuestros *.java* debido a que puede reemplazar los caracteres **ASCII extendido** utilizados. Los *.java* y *messages.properties*, que contiene los textos del juego, están en **UTF-8**; si al guardar los textos se estropean las tildes, los tests avisan. **Eclipse** abre los *.properties* como **ISO-8859-1**: para ver bien las tildes, haz clic derecho en el fichero, entra en *Properties > Resource > Text file encoding* y elige *Other: UTF-8*.
# Licencia
Este proyecto se distribuye bajo la licencia [GNU GPL v3](LICENSE).
