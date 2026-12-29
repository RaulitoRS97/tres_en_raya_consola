package tres_en_raya_consola;
//Clase que contiene los dibujos del juego, que son iguales en todos los idiomas:
class Dibujos {
	//Lineas del tablero, que tiene 3 casillas de 12 caracteres de ancho:
	static final String BORDE_SUPERIOR = "┌────────────┬────────────┬────────────┐", BORDE_MEDIO = "├────────────┼────────────┼────────────┤",
						BORDE_INFERIOR = "└────────────┴────────────┴────────────┘", LINEA_VACIA = "│            │            │            │";
	//Separadores que van a los lados de las fichas, y el que va delante del numero de cada casilla:
	static final String SEPARADOR_IZQUIERDO = "│ ", SEPARADOR_CENTRAL = " │ ", SEPARADOR_DERECHO = " │", SEPARADOR_NUMERO = "│          ";
	//Fichas, que tienen 3 lineas de 10 caracteres de ancho:
	static final String[] FICHA_X = {"  ██  ██  ", "    ██    ", "  ██  ██  "}, FICHA_O = {"  ██████  ", "  ██  ██  ", "  ██████  "};
	static final String SIN_FICHA = "          ";
	//Constructor:
	private Dibujos() {
	}
}
