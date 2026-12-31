package tres_en_raya_consola;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

//La mayoria arrancan el juego de verdad en otro proceso, escriben por teclado y comprueban lo que muestra.
//Los que usan UsoTresEnRaya en este mismo proceso llevan todos el mismo bloqueo, porque comparten la consola y el idioma, que son estaticos:
class UsoTresEnRayaTest {
	//El 9 hace del Enter que se pide para continuar. Si el juego no lo esperara, el 9 llegaria al menu y daria error:
	private static final String ELEGIR_ESPANOL = "5\n1\n9\n", ELEGIR_INGLES = "5\n2\n9\n", CANCELAR_IDIOMA = "5\n0\n";
	//Partida entre dos jugadores en la que ganan las X, tambien con un 9 para continuar:
	private static final String PARTIDA = "1\n1\n4\n2\n5\n3\n9\n";
	//Lo que imprime 'borrarConsola':
	private static final String BORRADO = "\u001B[H\u001B[2J\u001B[3J";
	//Los recuadros que puede haber, con el borde izquierdo de cada linea. Los menus se quedan abiertos por abajo, porque esperan un dato.
	//El de idiomas sigue si se elige uno, y el tablero son 21 lineas seguidas de la peticion de casilla con sus errores, de los mensajes del final o de nada mas:
	private static final String MENU = "┌│├│{6}├", MENU_IDIOMAS = "┌│├││├│├(├(│├│└)?)?", TABLERO = "┌│{21}├│(├(├│├)*|├│)?└";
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

	//En el menu, en el de idiomas, al pedir una posicion y al esperar el Enter que mueve a la IA:
	@ParameterizedTest
	@ValueSource(strings = {"", "5\n", "1\n", "4\n"})
	void cerrarLaEntradaTerminaElJuegoSinError(String entradas) throws Exception {
		assertEquals(List.of(), buscar("Exception", ejecutar(entradas)));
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
		String pantalla = ejecutar("1\n0\n1\n5\n0\n" + "2\n0\n2\n5\n0\n" + "3\n0\n3\n\n0\n" + "4\n 0 \n4\n\n0\n" + PARTIDA + "0\n");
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

	//Quien no tenga el Java que hace falta solo se entera por estos avisos:
	@Test
	void losAvisosPidenElJavaDelPom() throws Exception {
		String java = buscar("(?<=<maven.compiler.release>)\\d+", Files.readString(Path.of("pom.xml"))).get(0);
		for(String fichero : List.of("TresEnRaya.bat", "TresEnRaya.command", "README.md", "CLAUDE.md")) {
			assertEquals(Set.of(java), Set.copyOf(buscar("(?<=Java )\\d+(?=\\W+o superior)", Files.readString(Path.of(fichero)))), fichero);
		}
		//GitHub prueba primero con la version minima:
		assertEquals(List.of(java), buscar("(?<=java: \\[)\\d+", Files.readString(Path.of(".github/workflows/tests.yml"))));
	}

	//Una partida que ganan las O y otra que acaba en empate:
	@Test
	void elTurnoNoAvanzaAlTerminarLaPartida() throws Exception {
		assertEquals(List.of("1", "2", "3", "4", "5", "6", "6", "1", "2", "3", "4", "5", "6", "7", "8", "9", "9"),
				buscar("(?<=Turno: )\\d+", ejecutar("1\n1\n4\n2\n5\n9\n6\n\n" + "1\n1\n5\n9\n2\n8\n7\n3\n6\n4\n\n" + "0\n")));
	}

	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void trasCadaErrorDeLosMenusVuelvenASalirSusOpciones() throws Exception {
		//De cada mensaje basta el primer caracter, 'I' del titulo, 'E' del error y '(' de cada opcion:
		String menu = "((((((", idiomas = "(((";
		assertEquals("I" + menu + ("E" + menu).repeat(3) + "I" + idiomas + ("E" + idiomas).repeat(3) + "I" + menu,
				mensajes("x\n6\n-1\n5\n" + "x\n3\n-1\n0\n").stream().map(mensaje -> mensaje.substring(0, 1)).collect(Collectors.joining()));
	}

	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void losMenusYLosErroresSalenEnLosDosIdiomas() throws Exception {
		//En cada idioma, un error en el menu, los dos errores que hay al elegir casilla y un error en el menu de idiomas:
		String errores = "9\n" + "1\nx\n5\n5\n0\n" + "5\n9\n";
		assertEquals(List.of(
				"Introduzca una de las siguientes opciones:", "(1) Jugador Vs Jugador.", "(2) Jugador Vs IA.", "(3) IA Vs Jugador.", "(4) IA Vs IA.", "(5) Cambiar el idioma.", "(0) Salir del juego.",
				"Error, reintroduzca una opción válida:",
				"Jugador X, introduzca su posición (0 = menú):", "Error, introduce un valor válido por favor:", "Jugador O, introduzca su posición (0 = menú):", "Error, esa casilla ya está ocupada, elige otra:",
				"(1) Español.", "(2) Inglés.", "(0) Salir sin cambiar idioma.",
				"It has been changed to English", "Press enter to continue ...",
				"Enter one of the following options:", "(1) Player Vs Player.", "(2) Player Vs AI.", "(3) AI Vs Player.", "(4) AI Vs AI.", "(5) Change the language.", "(0) Exit game.",
				"Error, re-enter a valid option:",
				"Player X, enter your position (0 = menu):", "Error, please enter a valid value:", "Player O, enter your position (0 = menu):", "Error, that square is already taken, choose another:",
				"(1) Spanish.", "(2) English.", "(0) Exit without changing language.",
				"Error, please enter a valid option:",
				"Se ha cambiado a Español", "Pulse enter para continuar ..."), mensajes(errores + "2\n\n" + errores + "1\n\n").stream().distinct().collect(Collectors.toList()));
	}

	//De cada linea que tiene un mensaje o espera un dato se miran los colores de sus trozos, en orden y con una letra para cada uno:
	//'B' blanco brillante, 'b' blanco, 'c' cian, 'r' rojo, 's' rojo subrayado y 'g' el gris del marco, que tambien se mira al empezar cada recuadro:
	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void losMenusYLosMensajesTienenSusColores() throws Exception {
		//Un error en el menu, una partida que ganan las X con los dos errores de casilla, y el menu de idiomas:
		String pantalla = capturar(() -> UsoTresEnRaya.ejecutarMenu(new Scanner("9\n" + "1\nx\n1\n1\n4\n2\n5\n3\n\n" + "5\n0\n" + "0\n"))).replace(BORRADO, "\n");
		for(Map.Entry<String, String> color : Map.of(UsoTresEnRaya.BLANCO_BRILLANTE, "B", UsoTresEnRaya.BLANCO, "b", UsoTresEnRaya.CYAN_BRILLANTE, "c", UsoTresEnRaya.ROJO_BRILLANTE, "r",
				UsoTresEnRaya.ROJO_SUBRAYADO_BRILLANTE, "s", UsoTresEnRaya.NEGRO_BRILLANTE, "g").entrySet()) {
			pantalla = pantalla.replace(color.getKey(), "<" + color.getValue() + ">");
		}
		String colores = buscar("(?<=[\r\n]|^)(<\\w>(?=┌)|│ <[^\r\n│├└]*)", pantalla).stream().map(linea -> linea.replaceAll("<(\\w)>|.", "$1")).collect(Collectors.joining(" "));
		String opciones = " BcBg BcBg BcBg BcBg BcBg BrBg b ", menu = "g Bg" + opciones, turno = "g Bg bg ", turnoConError = turno + "rg bg ";
		assertEquals(menu + "g sg" + opciones + turnoConError.repeat(2) + turno.repeat(3) + "g Bg Bg " + menu + "g Bg BcBg BcBg BrBg bg " + menu.trim(), colores);
	}

	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void cadaModoNombraASusJugadoresYAcabaConSuMensaje() throws Exception {
		comprobarPartidas(new String[] {"Jugador X, introduzca su posición (0 = menú):", "Jugador O, introduzca su posición (0 = menú):", "IA X moverá cuando pulse un enter (0 = menú):", "IA O moverá cuando pulse un enter (0 = menú):",
				"¡¡FELICIDADES!! Jugador X, usted ganó la partida.", "¡¡FELICIDADES!! Jugador O, usted ganó la partida.", "¡¡Se produjo un EMPATE!! Bien jugado.",
				"Has sido derrotado, la IA X te ha humillado...", "Has sido derrotado, la IA O te ha humillado...", "¡¡Se produjo un EMPATE!!, nadie gana contra esta IA...",
				"¡¡Se produjo un EMPATE!! Ni la IA PUEDE CONTRA LA IA.", "Pulse enter para continuar ..."});
		try {
			mensajes(ELEGIR_INGLES);
			comprobarPartidas(new String[] {"Player X, enter your position (0 = menu):", "Player O, enter your position (0 = menu):", "AI X will move when you press an enter (0 = menu):", "AI O will move when you press an enter (0 = menu):",
					"CONGRATULATIONS!! Player X, you won the game.", "CONGRATULATIONS!! Player O, you won the game.", "There was a TIE!! Well played.",
					"You have been defeated, the AI X has humiliated you ...", "You have been defeated, the AI O has humiliated you ...", "There was a TIE!! Nobody wins against this AI ...",
					"There was a TIE!! Not even the AI CAN BEAT THE AI.", "Press enter to continue ..."});
		} finally {mensajes(ELEGIR_ESPANOL);}
	}

	@Test
	@ResourceLock(Resources.SYSTEM_OUT)
	void laPortadaDibujaLasXEnDiagonal() {
		List<String> portada = List.of(UsoTresEnRaya.calcularPortada(2, UsoTresEnRaya.CYAN_BRILLANTE).replaceAll("\u001B\\[[0-9;]*m", "").split("\r\n"));
		//Las dos primeras lineas son el borde y la version, que cambia. De ella solo se mira el texto:
		assertTrue(portada.get(1).contains(" Versión: "), portada.get(1));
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
		String pantalla = capturar(UsoTresEnRaya::imprimirPortada);
		//De cada X se busca la linea del centro, que solo tiene un bloque, seguida del color de los bordes. La consola se borra entre un paso y el siguiente:
		List<List<Integer>> pasos = new ArrayList<>();
		for(String paso : pantalla.split(Pattern.quote(BORRADO))) {
			List<Integer> cianYVerde = new ArrayList<>();
			for(String color : List.of(UsoTresEnRaya.CYAN_BRILLANTE, UsoTresEnRaya.VERDE_BRILLANTE)) {
				cianYVerde.add(buscar(Pattern.quote(color) + " *██ *" + Pattern.quote(UsoTresEnRaya.BLANCO), paso).size());
			}
			pasos.add(cianYVerde);
		}
		assertEquals(List.of(List.of(0, 0), List.of(1, 0), List.of(2, 0), List.of(3, 0), List.of(0, 3)), pasos);
	}

	//Juega todos los finales posibles de cada modo. Contra la IA solo se puede perder o empatar, y las dos IA empatan siempre.
	//Recibe los turnos (jugador X, jugador O, IA X, IA O), los finales (gana X, gana O, empate, pierde contra X, pierde contra O, empate contra la IA, empate entre las IA) y el mensaje para continuar:
	private static void comprobarPartidas(String[] textos) throws Exception {
		String jugadorX = textos[0], jugadorO = textos[1], iaX = textos[2], iaO = textos[3], continuar = textos[11];
		comprobarPartida("1\n" + "1\n4\n2\n5\n3\n", 5, jugadorX, jugadorO, textos[4], continuar);
		comprobarPartida("1\n" + "1\n4\n2\n5\n9\n6\n", 6, jugadorX, jugadorO, textos[5], continuar);
		comprobarPartida("1\n" + "1\n5\n9\n2\n8\n7\n3\n6\n4\n", 9, jugadorX, jugadorO, textos[6], continuar);
		//Con el tablero lleno tambien se puede ganar, y no es un empate:
		comprobarPartida("1\n" + "1\n4\n2\n5\n6\n8\n7\n9\n3\n", 9, jugadorX, jugadorO, textos[4], continuar);
		comprobarPartida("2\n" + "1\n\n2\n\n4\n\n", 6, jugadorX, iaO, textos[8], continuar);
		comprobarPartida("2\n" + "1\n\n9\n\n8\n\n3\n\n4\n", 9, jugadorX, iaO, textos[9], continuar);
		//La IA X empieza en una esquina al azar, y estas casillas valen para las cuatro. En la segunda partida, segun la esquina,
		//el 7 puede estar ocupado y dar error, el 9, el 6 y el 4 son una casilla o hacen de Enter para la IA, y puede sobrar un Enter, que en el menu no cuenta:
		comprobarPartida("3\n" + "\n2\n\n5\n\n", 5, iaX, jugadorO, textos[7], continuar);
		comprobarPartida("3\n" + "\n5\n\n2\n\n7\n9\n6\n4\n\n", 9, iaX, jugadorO, textos[9], continuar);
		comprobarPartida("4\n" + "\n".repeat(9), 9, iaX, iaO, textos[10], continuar);
	}

	//Juega la partida y comprueba sus mensajes en orden, sin los errores ni el menu, que sale al principio y al final:
	private static void comprobarPartida(String entradas, int movimientos, String turnoX, String turnoO, String fin, String continuar) throws Exception {
		List<String> esperado = new ArrayList<>();
		for(int i = 0 ; i < movimientos ; i++) {esperado.add(i % 2 == 0 ? turnoX : turnoO);}
		esperado.addAll(List.of(fin, continuar));
		List<String> mensajes = mensajes(entradas + "\n");
		mensajes.removeIf(mensaje -> mensaje.matches("(\\(\\d\\)|Error,).*"));
		assertEquals(esperado, mensajes.subList(1, mensajes.size() - 1));
	}

	//Escribe las entradas en este mismo proceso, que es mas rapido porque no sale la portada, y despues sale por el menu.
	//Comprueba que la consola se borra cuando toca, que a los recuadros no les falta ninguna raya y que todas las lineas miden 60, contando los bordes. Devuelve las que tienen un mensaje, sin los bordes:
	private static List<String> mensajes(String entradas) throws Exception {
		//El principio de linea que espera un dato se quita, porque aqui no sale el Enter que lo separa de lo siguiente:
		String pantalla = capturar(() -> UsoTresEnRaya.ejecutarMenu(new Scanner(entradas + "0\n"))).replaceAll("(?<=[\r\n])│ " + Pattern.quote(UsoTresEnRaya.BLANCO), "").replaceAll("\u001B\\[[0-9;]*m", "");
		//Entre un borrado y el siguiente solo sale un recuadro, que empieza por su borde de arriba:
		for(String recuadro : pantalla.split(Pattern.quote(BORRADO))) {
			if(!recuadro.isEmpty()) {
				assertEquals(0, recuadro.lastIndexOf("┌" + "─".repeat(58) + "┐"), recuadro);
				String bordes = recuadro.lines().filter(linea -> !linea.isEmpty()).map(linea -> linea.substring(0, 1)).collect(Collectors.joining());
				assertTrue(bordes.matches(MENU + "|" + MENU_IDIOMAS + "|" + TABLERO), recuadro);
			}
		}
		List<String> lineas = pantalla.replace(BORRADO, "").lines().filter(linea -> !linea.isEmpty()).collect(Collectors.toList());
		assertEquals(List.of(), lineas.stream().filter(linea -> linea.length() != 60).collect(Collectors.toList()));
		return lineas.stream().filter(linea -> linea.matches("│ [^ ].*│")).map(linea -> linea.substring(1, 59).trim()).collect(Collectors.toList());
	}

	//Devuelve lo que se imprima al ejecutar la accion. Solo se puede usar con el bloqueo de la consola:
	private static String capturar(Runnable accion) throws Exception {
		ByteArrayOutputStream pantalla = new ByteArrayOutputStream();
		PrintStream consola = System.out;
		System.setOut(new PrintStream(pantalla, true, "UTF-8"));
		try {
			accion.run();
		} finally {System.setOut(consola);}
		return pantalla.toString("UTF-8");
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
