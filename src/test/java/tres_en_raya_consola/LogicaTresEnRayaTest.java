package tres_en_raya_consola;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

//Comprueba que la IA es invencible recorriendo todas las partidas posibles contra ella.
//Una partida es la lista de casillas (1-9) en el orden en que se juegan. Las X (jugador 1) empiezan siempre:
class LogicaTresEnRayaTest {
	//La IA elige al azar entre varias esquinas. Con estas repeticiones, que falte alguna de sus respuestas es practicamente imposible:
	private static final int REPETICIONES = 100;
	//El test tiene sus propias lineas ganadoras para no depender de la clase que esta probando:
	private static final int[][] LINEAS = {{1,2,3},{4,5,6},{7,8,9},{1,4,7},{2,5,8},{3,6,9},{1,5,9},{3,5,7}};

	//Ademas de no perder, se comprueba cuantas partidas distintas hay y cuantas gana, para enterarse si la IA empieza a jugar mejor o peor.
	//El 'hashCode' resume la lista entera, y cambia si alguna jugada es distinta. Estos numeros solo hay que cambiarlos si se cambia a proposito como juega:
	@Test
	void laIaNoPierdeNuncaCuandoEmpiezaElJugador() {
		List<List<Integer>> partidas = partidasContraLaIa(2);
		assertEquals(List.of(), ganadasPor(1, partidas));
		assertEquals(652, partidas.size());
		assertEquals(436, ganadasPor(2, partidas).size());
		assertEquals(-436378783, partidas.hashCode());
	}

	@Test
	void laIaNoPierdeNuncaCuandoEmpiezaElla() {
		List<List<Integer>> partidas = partidasContraLaIa(1);
		assertEquals(List.of(), ganadasPor(2, partidas));
		assertEquals(472, partidas.size());
		assertEquals(456, ganadasPor(1, partidas).size());
		assertEquals(570883521, partidas.hashCode());
	}

	//Una partida se puede abandonar a medias, y la siguiente no debe heredar nada de ella, tampoco la estrategia de la IA:
	@Test
	void alReiniciarQuedaIgualQueUnJuegoNuevo() throws Exception {
		LogicaTresEnRaya nuevo = new LogicaTresEnRaya(), reiniciado = new LogicaTresEnRaya();
		//Con estos tres movimientos cambian todos los atributos:
		reiniciado.setMueveJugador(1, 1);
		reiniciado.setMueveOrdenador(2, 1);
		reiniciado.setMueveOrdenador(1, 2);
		reiniciado.setIniciar();
		for(Field atributo : LogicaTresEnRaya.class.getDeclaredFields()) {
			atributo.setAccessible(true);
			assertArrayEquals(new Object[] {atributo.get(nuevo)}, new Object[] {atributo.get(reiniciado)}, atributo.getName());
		}
	}

	//Los codigos de color no ocupan sitio en la pantalla, asi que no deben contar al calcular los espacios:
	@Test
	void losColoresNoDescuadranLaInterfaz() {
		for(String color : List.of(UsoTresEnRaya.ROJO_BRILLANTE, UsoTresEnRaya.ROJO_SUBRAYADO_BRILLANTE, UsoTresEnRaya.VERDE_BRILLANTE, UsoTresEnRaya.CYAN_BRILLANTE,
				UsoTresEnRaya.BLANCO, UsoTresEnRaya.BLANCO_BRILLANTE, UsoTresEnRaya.NEGRO_BRILLANTE, UsoTresEnRaya.AMARILLO_BRILLANTE)) {
			String linea = LogicaTresEnRaya.calcularMensajesInterfaz("──────────", color + "texto", 0);
			assertEquals("│ texto    │", quitarColores(linea));
			//Centrado, si sobra un espacio impar va a la derecha:
			String centrada = LogicaTresEnRaya.calcularMensajesInterfaz("──────────", color + "texto", 1);
			assertEquals("│  texto   │", quitarColores(centrada));
		}
	}

	//Dibuja el tablero tras cada movimiento de dos partidas, una que ganan las X y otra que ganan las O:
	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void elTableroQuedaCuadradoConTodasLasFichas() throws Exception {
		ByteArrayOutputStream pantalla = new ByteArrayOutputStream();
		PrintStream consola = System.out;
		System.setOut(new PrintStream(pantalla, true, "UTF-8"));
		try {
			for(String idioma : List.of("ES.", "EN.")) {
				for(List<Integer> partida : List.of(List.of(1, 4, 2, 5, 3), List.of(1, 4, 2, 5, 9, 6))) {
					LogicaTresEnRaya juego = new LogicaTresEnRaya();
					juego.getDibujaTablero("─".repeat(58), idioma);
					for(int i = 0 ; i < partida.size() ; i++) {
						juego.setMueveJugador(partida.get(i), turnoDe(partida.subList(0, i)));
						juego.getDibujaTablero("─".repeat(58), idioma);
					}
				}
			}
		} finally {System.setOut(consola);}
		//De cada linea se dejan solo los bordes. Unas tienen los de la interfaz, y otras ademas los de las casillas:
		Set<String> bordes = new TreeSet<>();
		for(String linea : quitarColores(pantalla.toString("UTF-8")).split("\\R")) {
			bordes.add(linea.replaceAll("[┌┬┐├┼┤└┴┘]", "│").replaceAll("[^│]", " "));
		}
		assertEquals(Set.of("│                                                          │", "│         │            │            │            │         │"), bordes);
	}

	//Las X ganan en diagonal y les sobra una ficha:
	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void elTableroDibujaCadaFichaEnSuCasillaYConSuColor() throws Exception {
		assertEquals(List.of(
				"│         ┌────────────┬────────────┬────────────┐         │",
				"│         │            │            │            │         │",
				"│         │   vv  vv   │   cc  cc   │   rrrrrr   │         │",
				"│         │     vv     │     cc     │   rr  rr   │         │",
				"│         │   vv  vv   │   cc  cc   │   rrrrrr   │         │",
				"│         │          1 │          2 │          3 │         │",
				"│         ├────────────┼────────────┼────────────┤         │",
				"│         │            │            │            │         │",
				"│         │   rrrrrr   │   vv  vv   │            │         │",
				"│         │   rr  rr   │     vv     │            │         │",
				"│         │   rrrrrr   │   vv  vv   │            │         │",
				"│         │          4 │          5 │          6 │         │",
				"│         ├────────────┼────────────┼────────────┤         │",
				"│         │            │            │            │         │",
				"│         │   rrrrrr   │            │   vv  vv   │         │",
				"│         │   rr  rr   │            │     vv     │         │",
				"│         │   rrrrrr   │            │   vv  vv   │         │",
				"│         │          7 │          8 │          9 │         │",
				"│         └────────────┴────────────┴────────────┘         │"), dibujar(List.of(2, 3, 1, 4, 5, 7, 9)));
	}

	//Las O ganan en la otra diagonal y tambien les sobra una ficha. Aqui bastan las lineas que tienen fichas:
	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void lasFichasGanadorasDeLasOTambienSalenEnVerde() throws Exception {
		assertEquals(List.of(
				"│         │   cc  cc   │   cc  cc   │   vvvvvv   │         │",
				"│         │     cc     │     cc     │   vv  vv   │         │",
				"│         │   cc  cc   │   cc  cc   │   vvvvvv   │         │",
				"│         │   rrrrrr   │   vvvvvv   │   cc  cc   │         │",
				"│         │   rr  rr   │   vv  vv   │     cc     │         │",
				"│         │   rrrrrr   │   vvvvvv   │   cc  cc   │         │",
				"│         │   vvvvvv   │   cc  cc   │            │         │",
				"│         │   vv  vv   │     cc     │            │         │",
				"│         │   vvvvvv   │   cc  cc   │            │         │"), dibujar(List.of(1, 4, 2, 3, 6, 5, 8, 7)).stream().filter(linea -> linea.matches(".*[crv].*")).collect(Collectors.toList()));
	}

	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void lasOchoLineasGanadorasSalenEnVerde() throws Exception {
		for(int[] linea : LINEAS) {
			for(int jugador = 1 ; jugador <= 2 ; jugador++) {
				LogicaTresEnRaya juego = new LogicaTresEnRaya();
				for(int casilla : linea) {juego.setMueveJugador(casilla, jugador);}
				assertEquals(List.of(linea[0], linea[1], linea[2]), casillasVerdes(dibujar(juego)));
			}
		}
	}

	//Cada casilla ocupa 12 caracteres, y la primera linea de su ficha es la tercera del tablero:
	private static List<Integer> casillasVerdes(List<String> tablero) {
		List<Integer> verdes = new ArrayList<>();
		for(int i = 0 ; i < 9 ; i++) {
			int columna = 11 + i % 3 * 13;
			if(tablero.get(2 + i / 3 * 6).substring(columna, columna + 12).contains("v")) {verdes.add(i + 1);}
		}
		return verdes;
	}

	private static List<String> dibujar(List<Integer> partida) throws Exception {
		LogicaTresEnRaya juego = new LogicaTresEnRaya();
		for(int i = 0 ; i < partida.size() ; i++) {juego.setMueveJugador(partida.get(i), turnoDe(partida.subList(0, i)));}
		return dibujar(juego);
	}

	//Devuelve las 19 lineas del tablero, sin el borde, el titulo ni el turno.
	//Las fichas salen con la inicial de su color, 'c' de cian, 'r' de rojo y 'v' de verde, y los bordes tambien si se colorean por error:
	private static List<String> dibujar(LogicaTresEnRaya juego) throws Exception {
		ByteArrayOutputStream pantalla = new ByteArrayOutputStream();
		PrintStream consola = System.out;
		System.setOut(new PrintStream(pantalla, true, "UTF-8"));
		try {
			juego.getDibujaTablero("─".repeat(58), "ES.");
		} finally {System.setOut(consola);}
		String tablero = pantalla.toString("UTF-8");
		for(Map.Entry<String, String> color : Map.of(UsoTresEnRaya.CYAN_BRILLANTE, "c", UsoTresEnRaya.ROJO_BRILLANTE, "r", UsoTresEnRaya.VERDE_BRILLANTE, "v").entrySet()) {
			tablero = Pattern.compile(Pattern.quote(color.getKey()) + "[^\u001B]*").matcher(tablero).replaceAll(trozo -> trozo.group().replaceAll("[█│]", color.getValue()));
		}
		return List.of(quitarColores(tablero).split("\\R")).subList(2, 21);
	}

	private static String quitarColores(String texto) {
		return texto.replaceAll("\u001B\\[[0-9;]*m", "");
	}

	private static List<List<Integer>> partidasContraLaIa(int ia) {
		List<List<Integer>> partidas = new ArrayList<>();
		explorar(new ArrayList<>(), ia, partidas);
		return partidas;
	}

	private static List<List<Integer>> ganadasPor(int jugador, List<List<Integer>> partidas) {
		return partidas.stream().filter(partida -> gana(partida, jugador)).collect(Collectors.toList());
	}

	//Continua la partida con todos los movimientos posibles del jugador y todas las respuestas posibles de la IA, y guarda las terminadas:
	private static void explorar(List<Integer> partida, int ia, List<List<Integer>> partidas) {
		if(gana(partida, 1) || gana(partida, 2) || partida.size() == 9) {
			partidas.add(List.copyOf(partida));
			return;
		}
		for(int casilla : turnoDe(partida) == ia ? respuestasIa(partida, ia) : casillasLibres(partida)) {
			partida.add(casilla);
			explorar(partida, ia, partidas);
			partida.remove(partida.size() - 1);
		}
	}

	private static Set<Integer> respuestasIa(List<Integer> partida, int ia) {
		Set<Integer> respuestas = new TreeSet<>();
		for(int i = 0 ; i < REPETICIONES ; i++) {
			LogicaTresEnRaya juego = reproducir(partida, ia);
			respuestas.add(mueveIa(juego, partida, ia));
		}
		return respuestas;
	}

	//Juega la partida desde el principio. Si la IA elige al azar otra casilla distinta, se empieza de nuevo:
	private static LogicaTresEnRaya reproducir(List<Integer> partida, int ia) {
		while(true) {
			LogicaTresEnRaya juego = new LogicaTresEnRaya();
			int jugadas = 0;
			while(jugadas < partida.size()) {
				List<Integer> anteriores = partida.subList(0, jugadas);
				int casilla = partida.get(jugadas);
				if(turnoDe(anteriores) != ia) {juego.setMueveJugador(casilla, 3 - ia);}
				else if(mueveIa(juego, anteriores, ia) != casilla) {break;}
				jugadas++;
			}
			if(jugadas == partida.size()) {return juego;}
		}
	}

	//Hace mover a la IA y devuelve la casilla que ha ocupado, comprobando que es una sola:
	private static int mueveIa(LogicaTresEnRaya juego, List<Integer> partida, int ia) {
		juego.setMueveOrdenador(ia, 3 - ia);
		List<Integer> ocupadas = casillasLibres(partida);
		ocupadas.removeIf(juego::getMovimientoValido);
		assertEquals(1, ocupadas.size(), () -> "La IA debe ocupar una casilla libre tras " + partida);
		return ocupadas.get(0);
	}

	private static int turnoDe(List<Integer> partida) {
		return partida.size() % 2 + 1;
	}

	private static List<Integer> casillasLibres(List<Integer> partida) {
		List<Integer> libres = new ArrayList<>();
		for(int casilla = 1 ; casilla <= 9 ; casilla++) {
			if(!partida.contains(casilla)) {libres.add(casilla);}
		}
		return libres;
	}

	private static boolean gana(List<Integer> partida, int jugador) {
		List<Integer> suyas = new ArrayList<>();
		for(int i = jugador - 1 ; i < partida.size() ; i += 2) {suyas.add(partida.get(i));}
		for(int[] linea : LINEAS) {
			if(suyas.contains(linea[0]) && suyas.contains(linea[1]) && suyas.contains(linea[2])) {return true;}
		}
		return false;
	}
}
