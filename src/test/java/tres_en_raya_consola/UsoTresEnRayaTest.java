package tres_en_raya_consola;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.OutputStream;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

//Arranca el juego de verdad en otro proceso, escribe por teclado y comprueba en que idioma sale lo que muestra:
class UsoTresEnRayaTest {
	private static final String ELEGIR_ESPANOL = "5\n1\n\n", ELEGIR_INGLES = "5\n2\n\n", CANCELAR_IDIOMA = "5\n0\n";
	//Partida entre dos jugadores en la que ganan las X, con el Enter que se pide al terminar:
	private static final String PARTIDA = "1\n1\n4\n2\n5\n3\n\n";
	//Textos que se buscan en la pantalla. No tienen tildes ni eñes para no depender de la codificacion de cada sistema operativo:
	private static final Pattern TEXTOS = Pattern.compile("Se ha cambiado a Espa|It has been changed to English|TABLERO|BOARD|Turno:|Turn:|no ha podido ser encontrada");

	@Test
	void alElegirInglesLaConfirmacionYElTableroSalenEnIngles() throws Exception {
		assertEquals(List.of("It has been changed to English", "BOARD", "Turn:"), jugar(ELEGIR_INGLES + PARTIDA));
	}

	@Test
	void alVolverAEspanolLaConfirmacionYElTableroSalenEnEspanol() throws Exception {
		assertEquals(List.of("It has been changed to English", "Se ha cambiado a Espa", "TABLERO", "Turno:"), jugar(ELEGIR_INGLES + ELEGIR_ESPANOL + PARTIDA));
	}

	@Test
	void alCancelarElCambioSeMantieneElIdioma() throws Exception {
		assertEquals(List.of("TABLERO", "Turno:", "It has been changed to English", "BOARD", "Turn:"), jugar(CANCELAR_IDIOMA + PARTIDA + ELEGIR_INGLES + CANCELAR_IDIOMA + PARTIDA));
	}

	@Test
	void laPartidaEntreLasDosIASaleEnElIdiomaElegido() throws Exception {
		//Son 9 movimientos, cada uno con su Enter, y otro Enter al terminar:
		assertEquals(List.of("It has been changed to English", "BOARD", "Turn:"), jugar(ELEGIR_INGLES + "4\n" + "\n".repeat(10)));
	}

	//Escribe las entradas, sale por el menu y devuelve los textos buscados en el orden en que aparecen por primera vez:
	private static List<String> jugar(String entradas) throws Exception {
		String java = ProcessHandle.current().info().command().orElseThrow();
		Process juego = new ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), UsoTresEnRaya.class.getName()).redirectErrorStream(true).start();
		try(OutputStream teclado = juego.getOutputStream()) {
			teclado.write((entradas + "0\n").getBytes());
		}
		String pantalla = new String(juego.getInputStream().readAllBytes());
		assertEquals(0, juego.waitFor(), () -> "El juego ha terminado mal:\n" + pantalla);
		return TEXTOS.matcher(pantalla).results().map(MatchResult::group).distinct().collect(Collectors.toList());
	}
}
