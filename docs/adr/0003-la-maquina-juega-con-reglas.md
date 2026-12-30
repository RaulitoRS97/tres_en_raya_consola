# 0003 — La máquina juega con reglas propias y no pierde nunca

Estado: Aceptado (2020). Retrospectivo; sale del README de la 1.0, de los commits 4d2c47b y 41ba88e, y de las medidas del 2026-12-29.

## Contexto
Desde la primera versión la máquina tiene un solo nivel, «el máximo»: como mucho se le puede empatar. Decide con reglas escritas a mano: ganar, tapar, evitar que el contrario prepare dos caminos a la vez y elegir esquina, centro o borde. En la 1.2 aún perdía cinco partidas; se corrigió en la 1.3.0.

Se midió la alternativa habitual, minimax, contra dos rivales: uno que juega al azar y otro que gana o tapa siempre que puede. Ninguna de las dos pierde nunca. Cuando empieza la máquina, minimax eligiendo al azar entre las mejores jugadas gana menos: 96,8 % frente a 99,0 % contra el primero, y 77,5 % frente a 91,7 % contra el segundo. Cuando empieza el jugador gana menos contra el primero (77,8 % frente a 86,4 %) y más contra el segundo (16,5 % frente a 7,0 %).

## Decisión
Mantener las reglas propias. Que no pierda nunca es un requisito.

## Consecuencias
- `LogicaTresEnRayaTest` recorre todas las partidas posibles y comprueba que no pierde ninguna.
- También fija cuántas partidas hay, cuántas gana y cuáles son. Se puede reescribir el código, pero sin que cambie ninguna jugada, salvo que se decida a propósito.
