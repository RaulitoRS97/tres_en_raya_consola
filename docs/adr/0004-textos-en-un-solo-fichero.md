# 0004 — Los textos de los dos idiomas, en un solo fichero

Estado: Aceptado (2021). Retrospectivo; sale de los commits efd75c1, que saca los textos del código, y 05461ec y d041072, que añaden el cambio de idioma.

## Contexto
En la 1.2 los textos se sacaron del código para poder traducir el juego y cambiar de idioma desde el menú.

## Decisión
Guardar los dos idiomas en `messages.properties`, con el prefijo `ES.` o `EN.` en cada clave. El juego guarda el prefijo elegido y lo pone delante de la clave.

No consta por qué no se usó un fichero por idioma, que es lo habitual en Java.

## Consecuencias
- Cambiar de idioma es cambiar un prefijo, sin reiniciar.
- Una clave que falta no cierra el juego: sale un aviso en su lugar. Por eso `MessagesTest` comprueba que los dos idiomas tienen las mismas claves y que son las que usa el código.
- Los dibujos no van aquí: son iguales en los dos idiomas y están en `Dibujos.java`.
- El fichero está en UTF-8 desde la 1.4.0. Antes estaba en ISO-8859-1, sin que conste el motivo. Java lee bien las dos, así que `MessagesTest` comprueba que no cambie sin querer.
