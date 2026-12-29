package tres_en_raya_consola;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

//Comprueba que la IA es invencible recorriendo todas las partidas posibles contra ella.
//Una partida es la lista de casillas (1-9) en el orden en que se juegan. Las X (jugador 1) empiezan siempre:
class LogicaTresEnRayaTest {
	//La IA elige al azar entre varias esquinas. Con estas repeticiones, que falte alguna de sus respuestas es practicamente imposible:
	private static final int REPETICIONES = 100;
	//El test tiene sus propias lineas ganadoras para no depender de la clase que esta probando:
	private static final int[][] LINEAS = {{1,2,3},{4,5,6},{7,8,9},{1,4,7},{2,5,8},{3,6,9},{1,5,9},{3,5,7}};

	@Test
	void laIaNoPierdeNuncaCuandoEmpiezaElJugador() {
		assertEquals(List.of(), partidasQuePierdeLaIa(2));
	}

	@Test
	void laIaNoPierdeNuncaCuandoEmpiezaElla() {
		assertEquals(List.of(), partidasQuePierdeLaIa(1));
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

	private static List<List<Integer>> partidasQuePierdeLaIa(int ia) {
		List<List<Integer>> derrotas = new ArrayList<>();
		explorar(new ArrayList<>(), ia, derrotas);
		return derrotas;
	}

	//Continua la partida con todos los movimientos posibles del jugador y todas las respuestas posibles de la IA:
	private static void explorar(List<Integer> partida, int ia, List<List<Integer>> derrotas) {
		if(gana(partida, 3 - ia)) {
			derrotas.add(List.copyOf(partida));
			return;
		}
		if(gana(partida, ia) || partida.size() == 9) {return;}
		for(int casilla : turnoDe(partida) == ia ? respuestasIa(partida, ia) : casillasLibres(partida)) {
			partida.add(casilla);
			explorar(partida, ia, derrotas);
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
