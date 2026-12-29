package tres_en_raya_consola;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

//Comprueba los textos de 'messages.properties'. Si falta una clave el juego no falla, muestra un aviso en su lugar:
class MessagesTest {
	private static final ResourceBundle TEXTOS = ResourceBundle.getBundle(Messages.class.getPackageName() + ".messages");

	@Test
	void losDosIdiomasTienenLasMismasClaves() {
		assertEquals(clavesDe("ES."), clavesDe("EN."));
	}

	@Test
	void losTextosEnInglesDicenAIEnVezDeIA() {
		Set<String> conIA = clavesDe("EN.");
		conIA.removeIf(clave -> !TEXTOS.getString("EN." + clave).matches(".*\\bIA\\b.*"));
		assertEquals(Set.of(), conIA);
	}

	//El fichero esta en ISO-8859-1. Al guardarlo con otra codificacion, las tildes se pueden convertir en otros caracteres o en interrogaciones:
	@Test
	void lasTildesNoEstanEstropeadas() {
		Set<String> estropeados = new TreeSet<>(TEXTOS.keySet());
		estropeados.removeIf(clave -> TEXTOS.getString(clave).matches("[ -~¡¿áéíóúüñÁÉÍÓÚÜÑ─-█]*") && !TEXTOS.getString(clave).matches(".*\\w\\?\\w.*"));
		assertEquals(Set.of(), estropeados);
	}

	//La interfaz tiene 58 de ancho, y los textos llevan un espacio delante:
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
