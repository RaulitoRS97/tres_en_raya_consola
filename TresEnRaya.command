#!/bin/sh
# Arranca el juego en macOS y Linux, también con doble clic.
script=$(readlink -f "$0" 2>/dev/null) || script=$0
carpeta=$(CDPATH= cd -- "$(dirname "$script")" && pwd) || exit 1

fallo() {
    [ -n "$1" ] && echo "$1"
    printf 'Pulsa Enter para cerrar...'
    read -r _
    exit 1
}

# Busca el JAR junto a este script o en la carpeta target de Maven:
jar="$carpeta/TresEnRaya.jar"
[ -f "$jar" ] || jar="$carpeta/target/TresEnRaya.jar"
[ -f "$jar" ] || fallo "No se encuentra TresEnRaya.jar. Puedes crearlo con: mvn package"
java -version >/dev/null 2>&1 || fallo "No se encuentra Java. Instala Java 21 o superior y vuelve a intentarlo."

# El código 130 es una salida con Ctrl+C, que no es un fallo:
java -jar "$jar" || [ $? -eq 130 ] || fallo "Si el juego no ha llegado a abrirse, comprueba que tienes Java 21 o superior."
