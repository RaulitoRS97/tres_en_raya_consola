package tres_en_raya_consola;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

//Arranca el juego de verdad en otro proceso, escribe por teclado y comprueba lo que muestra:
class UsoTresEnRayaTest {
	private static final String ELEGIR_ESPANOL = "5\n1\n\n", ELEGIR_INGLES = "5\n2\n\n", CANCELAR_IDIOMA = "5\n0\n";
	//Partida entre dos jugadores en la que ganan las X, con el Enter que se pide al terminar:
	private static final String PARTIDA = "1\n1\n4\n2\n5\n3\n\n";
	//Textos que dependen del idioma. No tienen tildes ni eñes para no depender de la codificacion de cada sistema operativo:
	private static final String TEXTOS = "Se ha cambiado a Espa|It has been changed to English|TABLERO|BOARD|Turno:|Turn:|no ha podido ser encontrada|reintroduzca una opci|re-enter a valid";

	@Test
	void alElegirInglesLaConfirmacionYElTableroSalenEnIngles() throws Exception {
		assertEquals(List.of("It has been changed to English", "BOARD", "Turn:", "re-enter a valid"), jugar(ELEGIR_INGLES + PARTIDA));
	}

	@Test
	void alVolverAEspanolLaConfirmacionYElTableroSalenEnEspanol() throws Exception {
		assertEquals(List.of("It has been changed to English", "Se ha cambiado a Espa", "TABLERO", "Turno:", "reintroduzca una opci"), jugar(ELEGIR_INGLES + ELEGIR_ESPANOL + PARTIDA));
	}

	@Test
	void alCancelarElCambioSeMantieneElIdioma() throws Exception {
		assertEquals(List.of("TABLERO", "Turno:", "It has been changed to English", "BOARD", "Turn:", "re-enter a valid"), jugar(CANCELAR_IDIOMA + PARTIDA + ELEGIR_INGLES + CANCELAR_IDIOMA + PARTIDA));
	}

	@Test
	void laPartidaEntreLasDosIASaleEnElIdiomaElegido() throws Exception {
		//Son 9 movimientos, cada uno con su Enter, y otro Enter al terminar:
		assertEquals(List.of("It has been changed to English", "BOARD", "Turn:", "re-enter a valid"), jugar(ELEGIR_INGLES + "4\n" + "\n".repeat(10)));
	}

	@Test
	void cerrarLaEntradaTerminaElJuegoSinError() throws Exception {
		//En el menu, en el de idiomas, al pedir una posicion y al esperar el Enter que mueve a la IA:
		for(String entradas : List.of("", "5\n", "1\n", "4\n")) {assertEquals(List.of(), buscar("Exception", ejecutar(entradas)));}
	}

	@Test
	void losEnterDeMasNoSonUnError() throws Exception {
		String pantalla = ejecutar("\n \n5\n\n0\n" + "1\n\n1\n\n4\n\n2\n\n5\n\n3\n\n" + "\n0\n");
		assertEquals(List.of("FELICIDADES"), buscar("Error,|FELICIDADES", pantalla));
	}

	@Test
	void laCasillaOcupadaTieneSuPropioError() throws Exception {
		//Tras cada error se sigue en el mismo turno:
		String pantalla = ejecutar("1\n10\n5\n5\n-1\n0\n0\n");
		assertEquals(List.of("Turno: 1", "Error, introduce un valor", "Turno: 2", "Error, esa casilla", "Error, introduce un valor"), buscar("Turno: \\d|Error, introduce un valor|Error, esa casilla", pantalla));
	}

	@Test
	void elCeroAbandonaLaPartidaEnCualquierTurno() throws Exception {
		//En cada modo se abandona una vez en el primer turno y otra en el segundo. Despues se juega una partida normal:
		String pantalla = ejecutar("1\n0\n1\n5\n0\n" + "2\n0\n2\n5\n0\n" + "3\n0\n3\n\n0\n" + "4\n0\n4\n\n0\n" + PARTIDA + "0\n");
		List<String> esperado = new ArrayList<>();
		for(int modo = 1 ; modo <= 4 ; modo++) {
			esperado.addAll(List.of("Introduzca una", "Turno: 1", "Introduzca una", "Turno: 1", "Turno: 2"));
		}
		esperado.addAll(List.of("Introduzca una", "Turno: 1", "Turno: 2", "Turno: 3", "Turno: 4", "Turno: 5", "Turno: 5", "FELICIDADES", "Pulse enter para", "Introduzca una"));
		assertEquals(esperado, buscar("Introduzca una|Turno: \\d|Error,|FELICIDADES|Pulse enter para", pantalla));
	}

	@Test
	void laPortadaMuestraLaVersionDelPom() throws Exception {
		String version = buscar("(?<=<artifactId>tres-en-raya-consola</artifactId>\\s{1,9}<version>)[^<]+", Files.readString(Path.of("pom.xml"))).get(0);
		//La portada se dibuja 5 veces. La tilde de 'Versión' puede ocupar mas de un caracter, segun la codificacion. Los colores pueden salir o no:
		assertEquals(Collections.nCopies(5, version), buscar("(?<=Versi.{1,3}n: )\\S+", ejecutar("0\n").replaceAll("\u001B\\[[0-9;]*m", "")));
	}

	@Test
	void laPortadaDibujaLasXEnDiagonal() {
		List<String> portada = List.of(UsoTresEnRaya.calcularPortada(2, UsoTresEnRaya.CYAN_BRILLANTE).replaceAll("\u001B\\[[0-9;]*m", "").split("\r\n"));
		//Las dos primeras lineas son el borde y la version:
		assertEquals(List.of(
				"│         ┌────────────┬────────────┬────────────┐         │",
				"│         │            │            │            │         │",
				"│         │   ██  ██   │            │            │         │",
				"│         │     ██     │            │            │         │",
				"│         │   ██  ██   │            │            │         │",
				"│         │            │            │            │         │",
				"│         ├────────────┼────────────┼────────────┤         │",
				"│         │            │            │            │         │",
				"│         │            │   ██  ██   │            │         │",
				"│         │            │     ██     │            │         │",
				"│         │            │   ██  ██   │            │         │",
				"│         │            │            │            │         │",
				"│         ├────────────┼────────────┼────────────┤         │",
				"│         │            │            │            │         │",
				"│         │            │            │            │         │",
				"│         │            │            │            │         │",
				"│         │            │            │            │         │",
				"│         │            │            │            │         │",
				"│         └────────────┴────────────┴────────────┘         │",
				"│                                                          │",
				"│  Autor: Raul Ramos Serrano   │   github.com/RaulitoRS97  │",
				"└──────────────────────────────────────────────────────────┘"), portada.subList(2, portada.size()));
	}

	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void lasXDeLaPortadaSalenUnaAUnaYAlFinalEnVerde() throws Exception {
		ByteArrayOutputStream pantalla = new ByteArrayOutputStream();
		PrintStream consola = System.out;
		System.setOut(new PrintStream(pantalla, true, "UTF-8"));
		try {
			UsoTresEnRaya.imprimirPortada();
		} finally {System.setOut(consola);}
		//De cada X se busca la linea del centro, que solo tiene un bloque, seguida del color de los bordes. La consola se borra entre un paso y el siguiente:
		List<List<Integer>> pasos = new ArrayList<>();
		for(String paso : pantalla.toString("UTF-8").split(Pattern.quote("\u001B[H\u001B[2J\u001B[3J"))) {
			List<Integer> cianYVerde = new ArrayList<>();
			for(String color : List.of(UsoTresEnRaya.CYAN_BRILLANTE, UsoTresEnRaya.VERDE_BRILLANTE)) {
				cianYVerde.add(buscar(Pattern.quote(color) + " *██ *" + Pattern.quote(UsoTresEnRaya.BLANCO), paso).size());
			}
			pasos.add(cianYVerde);
		}
		assertEquals(List.of(List.of(0, 0), List.of(1, 0), List.of(2, 0), List.of(3, 0), List.of(0, 3)), pasos);
	}

	//Escribe las entradas, sale por el menu y devuelve los textos que dependen del idioma en el orden en que aparecen por primera vez.
	//Antes de salir escribe un 9, que en el menu da error, para comprobar que las entradas terminan justo en el menu:
	private static List<String> jugar(String entradas) throws Exception {
		return buscar(TEXTOS, ejecutar(entradas + "9\n0\n")).stream().distinct().collect(Collectors.toList());
	}

	//Arranca el juego, escribe las entradas, cierra el teclado y devuelve todo lo que ha salido por pantalla:
	private static String ejecutar(String entradas) throws Exception {
		String java = ProcessHandle.current().info().command().orElseThrow();
		Process juego = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), UsoTresEnRaya.class.getName()).redirectErrorStream(true).start();
		try(OutputStream teclado = juego.getOutputStream()) {
			teclado.write(entradas.getBytes());
		}
		String pantalla = new String(juego.getInputStream().readAllBytes());
		assertEquals(0, juego.waitFor(), () -> "El juego ha terminado mal:\n" + pantalla);
		return pantalla;
	}

	private static List<String> buscar(String textos, String pantalla) {
		return Pattern.compile(textos).matcher(pantalla).results().map(MatchResult::group).collect(Collectors.toList());
	}
}
