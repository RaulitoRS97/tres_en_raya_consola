package tres_en_raya_consola;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

//Comprueba los textos de 'messages.properties'. Si falta una clave el juego no falla, muestra un aviso en su lugar:
class MessagesTest {
	private static final ResourceBundle TEXTOS = ResourceBundle.getBundle(Messages.class.getPackageName() + ".messages");

	@Test
	void losDosIdiomasTienenLasMismasClaves() {
		assertEquals(clavesDe("ES."), clavesDe("EN."));
	}

	//En el codigo las claves estan escritas enteras, sin el prefijo del idioma. No debe faltar ninguna, ni sobrar:
	@Test
	void lasClavesDelFicheroSonLasQueUsaElCodigo() throws Exception {
		Set<String> usadas = new TreeSet<>();
		for(String clase : List.of("UsoTresEnRaya", "LogicaTresEnRaya")) {
			String codigo = Files.readString(Path.of("src/main/java/tres_en_raya_consola/" + clase + ".java"));
			Pattern.compile("\"(" + clase + "\\.consola\\.[^\"]+)\"").matcher(codigo).results().forEach(clave -> usadas.add(clave.group(1)));
		}
		assertEquals(usadas, clavesDe("ES."));
	}

	@Test
	void losTextosEnInglesDicenAIEnVezDeIA() {
		Set<String> conIA = clavesDe("EN.");
		conIA.removeIf(clave -> !TEXTOS.getString("EN." + clave).matches(".*\\bIA\\b.*"));
		assertEquals(Set.of(), conIA);
	}

	//El fichero esta en UTF-8. Al guardarlo con otra codificacion, las tildes se pueden convertir en otros caracteres o en interrogaciones.
	//Si se guarda entero en ISO-8859-1, Java lo lee bien y en el juego no se nota, por eso se comprueba aparte:
	@Test
	void lasTildesNoEstanEstropeadas() {
		assertDoesNotThrow(() -> Files.readString(Path.of("src/main/resources/tres_en_raya_consola/messages.properties")), "El fichero no esta en UTF-8");
		Set<String> estropeados = new TreeSet<>(TEXTOS.keySet());
		estropeados.removeIf(clave -> TEXTOS.getString(clave).matches("[ -~¡¿áéíóúüñÁÉÍÓÚÜÑ]*") && !TEXTOS.getString(clave).matches(".*\\w\\?\\w.*"));
		assertEquals(Set.of(), estropeados);
	}

	//La interfaz tiene 58 de ancho, y los textos llevan un espacio delante. Las opciones de los menus llevan ademas su numero, y las mide UsoTresEnRayaTest:
	@Test
	void todosLosTextosCabenEnLaInterfaz() {
		Set<String> largos = new TreeSet<>(TEXTOS.keySet());
		largos.removeIf(clave -> TEXTOS.getString(clave).length() <= 57);
		assertEquals(Set.of(), largos);
	}

	//Devuelve las claves de un idioma, sin el prefijo del idioma:
	private static Set<String> clavesDe(String idioma) {
		Set<String> claves = new TreeSet<>();
		for(String clave : TEXTOS.keySet()) {
			if(clave.startsWith(idioma)) {claves.add(clave.substring(idioma.length()));}
		}
		return claves;
	}
}
