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

	//Devuelve las claves de un idioma, sin el prefijo del idioma:
	private static Set<String> clavesDe(String idioma) {
		Set<String> claves = new TreeSet<>();
		for(String clave : TEXTOS.keySet()) {
			if(clave.startsWith(idioma)) {claves.add(clave.substring(idioma.length()));}
		}
		return claves;
	}
}
