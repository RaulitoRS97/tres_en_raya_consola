package tres_en_raya_consola;
//Importamos los siguientes paquetes:
import java.util.NoSuchElementException;
import java.util.ResourceBundle;
import java.util.Scanner;
import org.fusesource.jansi.AnsiConsole;
import org.fusesource.jansi.AnsiMode;
import org.fusesource.jansi.AnsiType;

//Clase principal:
public class UsoTresEnRaya {
	//Codigos de escape ANSI que representan diferentes colores, destacar que cada codigo tiene delante el codigo de reinicio '\u0001B[0m':
	//Se usan tonos que se leen tanto en fondo oscuro como en fondo claro. Los dos blancos son en realidad el color de texto de la propia consola (39):
	protected static final String ROJO_BRILLANTE="\u001B[0m\033[0;91m", ROJO_SUBRAYADO_BRILLANTE="\u001B[0m\033[4;91m", VERDE_BRILLANTE="\u001B[0m\033[0;32m",
								CYAN_BRILLANTE="\u001B[0m\033[0;36m", BLANCO="\u001B[0m\033[39m", BLANCO_BRILLANTE="\u001B[0m\033[1;39m",
								NEGRO_BRILLANTE="\u001B[0m\033[0;90m", AMARILLO_BRILLANTE="\u001B[0m\033[0;33m";
	//Version del juego, que esta en 'version.properties' y sale del pom.xml:
	private static final String VERSION = ResourceBundle.getBundle(UsoTresEnRaya.class.getPackageName() + ".version").getString("version");
	//String para parametrizar el idioma de los textos externalizados (por defecto es español):
	private static String idioma="ES.";
	//Separador de interfaz que se va a usar:
	private static final String separadorInterfaz ="──────────────────────────────────────────────────────────";
	//Lineas del marco de la interfaz, sin su color, que es NEGRO_BRILLANTE y se queda puesto despues de cada linea de texto:
	private static final String MARCO_SUPERIOR="┌"+separadorInterfaz+"┐", MARCO_MEDIO="├"+separadorInterfaz+"┤", MARCO_INFERIOR="└"+separadorInterfaz+"┘";
	//Metodo principal:
	public static void main(String[] args) {
		//Activamos los codigos ANSI en la consola (necesario en Windows 10 y 11), y al terminar el programa la dejamos como estaba:
		AnsiConsole.systemInstall();
		//Si Jansi no puede cargar su parte nativa quita los colores, pero fuera de Windows no hace falta para que se vean:
		if(AnsiConsole.out().getType() == AnsiType.Unsupported && !System.getProperty("os.name").startsWith("Windows")) {
			AnsiConsole.out().setMode(AnsiMode.Force);
		}
		Runtime.getRuntime().addShutdownHook(new Thread(AnsiConsole::systemUninstall));
		//Imprimimos la portada llamando al siguiente metodo:
		imprimirPortada();
		borrarConsola();
		Scanner in = new Scanner(System.in);	//Creamos nuestro objeto scanner para poder leer por teclado.
		try {
			ejecutarMenu(in);
		}catch(NoSuchElementException e) {	//Se ha cerrado la entrada de datos (Ctrl+D, o Ctrl+Z en Windows), asi que salimos igual que con la opcion '0':
			borrarConsola();
		}
	}
	//Metodo estatico que mostrara el menu y ejecutara la opcion elegida por el usuario hasta que decida salir:
	static void ejecutarMenu(Scanner in) {
		//Claves de las opciones del menu, cada una en la posicion de su numero, que es el mismo del 'switch':
		String[] opciones = {"UsoTresEnRaya.consola.menu.mensajeOpc0", "UsoTresEnRaya.consola.menu.mensajeOpc1", "UsoTresEnRaya.consola.menu.mensajeOpc2",
							"UsoTresEnRaya.consola.menu.mensajeOpc3", "UsoTresEnRaya.consola.menu.mensajeOpc4", "UsoTresEnRaya.consola.menu.mensajeOpc5"};
		int opc;		//Variable que contendra la opcion elegida por el usuario referente al menu.
		//Bucle 'do While' que se mantendra iterando hasta que el usuario elija la opcion '0'.
		do {
			opc=menu(in, opciones, "UsoTresEnRaya.consola.menu.error.opcionNoValida", false);
			borrarConsola();
			switch(opc) {
				case 1 -> jugarPartida(in, false, false);	//JugadorX vs JugadorO.
				case 2 -> jugarPartida(in, false, true);	//JugadorX vs IAO.
				case 3 -> jugarPartida(in, true, false);	//IAX vs JugadorO.
				case 4 -> jugarPartida(in, true, true);		//IAX vs IAO.
				case 5 -> menuIdiomas(in);
			}
			if(opc!=0) {borrarConsola();}
		}while(opc!=0);
	}
	//Metodo estatico que mostrara un menu para recoger y devolver la opcion elegida por el usuario. Lo usan el menu principal y el de idiomas.
	//Recibe las claves de las opciones, cada una en la posicion de su numero, la clave del error, y si hay que separar con una raya la opcion '0', que sale la ultima:
	private static int menu(Scanner in, String[] opciones, String claveError, boolean separarSalida) {
		//Strings para guardar el texto procesado a mostrar e imprimirlo del tiron y asi que no se vea el cursor moverse como locooo:
		String cuerpo = "", cabeceraError = "";
		int opc;		//Variable opcion que guardara el valor de la opcion elegida, o un -1 si no es valida.
		for(int i = 1 ; i < opciones.length ; i++) {
			cuerpo+=calcularLinea(BLANCO_BRILLANTE+"("+CYAN_BRILLANTE+i+BLANCO_BRILLANTE+") "+getTexto(opciones[i]))+"\r\n";
		}
		if(separarSalida) {cuerpo+=MARCO_MEDIO+"\r\n";}
		cuerpo+=calcularLinea(BLANCO_BRILLANTE+"("+ROJO_BRILLANTE+0+BLANCO_BRILLANTE+") "+getTexto(opciones[0]))+"\r\n";
		cuerpo+=MARCO_MEDIO+"\r\n│ "+BLANCO;
		cabeceraError+=NEGRO_BRILLANTE+MARCO_SUPERIOR+"\r\n";
		cabeceraError+=calcularLinea(ROJO_SUBRAYADO_BRILLANTE+getTexto(claveError))+"\r\n";
		cabeceraError+=MARCO_MEDIO+"\r\n";
		System.out.println(NEGRO_BRILLANTE+MARCO_SUPERIOR);
		System.out.println(calcularLinea(BLANCO_BRILLANTE+getTexto("UsoTresEnRaya.consola.menu.mensajeIntroducirDatos")));
		System.out.println(MARCO_MEDIO);
		do {
			System.out.print(cuerpo);
			opc=leerNumero(in, opciones.length-1);
			if(opc == -1) {	//Si no es valida, borramos y mostramos el error en lugar del titulo:
				borrarConsola();
				System.out.print(cabeceraError);
			}
		}while(opc == -1);
		return opc;
	}
	//Metodo estatico que mostrara el menu de idiomas, y si se elige uno pasara a usarlo:
	private static void menuIdiomas(Scanner in) {
		String[] opciones = {"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc0", "UsoTresEnRaya.consola.menuIdiomas.mensajeOpc1", "UsoTresEnRaya.consola.menuIdiomas.mensajeOpc2"};
		int opc = menu(in, opciones, "UsoTresEnRaya.consola.menuIdiomas.error.opcionNoValida", true);
		System.out.println(NEGRO_BRILLANTE+MARCO_MEDIO);
		if(opc!=0) {
			//Cambiamos el idioma antes de mostrar el mensaje, para que salga ya en el idioma elegido:
			idioma = opc == 1 ? "ES." : "EN.";
			System.out.println(calcularLinea(BLANCO_BRILLANTE+getTexto("UsoTresEnRaya.consola.menuIdiomas.idiomaElegido")));
			esperarEnter(in);
		}
	}
	//Metodo estatico que jugara una partida entera, hasta que termine o el usuario la abandone con un '0'.
	//Recibe si la IA mueve las X y si mueve las O. Las X son el jugador 1 y empiezan siempre, y las O son el jugador 2:
	private static void jugarPartida(Scanner in, boolean iaX, boolean iaO) {
		LogicaTresEnRaya miJuego = new LogicaTresEnRaya();		//Cada partida tiene su propio tablero.
		boolean terminada = false;		//Variable que indicara si ha ganado alguien o no quedan movimientos.
		borrarConsola();
		miJuego.getDibujaTablero(separadorInterfaz, idioma);
		//En cada vuelta mueve un jugador. Con '3-jugador' se obtiene el contrario, que es al que le toca en la siguiente:
		for(int jugador = 1 ; !terminada ; jugador = 3-jugador) {
			boolean mueveIA = jugador == 1 ? iaX : iaO;
			String ficha = jugador == 1 ? "X" : "O";
			//La IA mueve cuando el usuario pulsa enter, y al jugador se le pide la posicion:
			if(mueveIA) {
				mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.mueve.IA", ficha);
				System.out.println(MARCO_INFERIOR);
				if(in.nextLine().trim().equals("0")) {return;}
				miJuego.setMueveOrdenador(jugador, 3-jugador);
			}
			else {
				mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.mueve.jugador", ficha);
				int pos = recogerPosicion(in, miJuego);
				if(pos == 0) {return;}
				miJuego.setMueveJugador(pos, jugador);
			}
			borrarConsola();
			miJuego.getDibujaTablero(separadorInterfaz, idioma);
			//Solo puede haber ganado el que acaba de mover. El mensaje del final depende tambien de quienes juegan:
			boolean gana = miJuego.getGanaJugador(jugador);
			terminada = gana || !miJuego.getQuedanMovimientos();
			if(gana) {
				if(!mueveIA) {mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.gana.jugador", ficha);}
				else if(iaX && iaO) {mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.gana.IA", ficha);}
				else {mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.pierde.jugador", ficha);}
			}
			else if(terminada) {
				if(iaX && iaO) {mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.empate.entreIA", ficha);}
				else if(iaX || iaO) {mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.empate.contraIA", ficha);}
				else {mostrarMensaje("UsoTresEnRaya.consola.jugarPartida.mensaje.empate.jugadores", ficha);}
			}
		}
		esperarEnter(in);
	}
	//Metodo estatico que mostrara debajo del tablero el mensaje de la clave recibida. Si lleva un '%s', se cambia por la ficha:
	private static void mostrarMensaje(String clave, String ficha) {
		System.out.println(NEGRO_BRILLANTE+MARCO_MEDIO);
		System.out.println(calcularLinea(BLANCO_BRILLANTE+getTexto(clave).replace("%s", ficha)));
	}
	//Metodo estatico que mostrara el mensaje de continuar, cerrara el recuadro y esperara a que el usuario pulse enter:
	private static void esperarEnter(Scanner in) {
		System.out.println(MARCO_MEDIO);
		System.out.println(calcularLinea(BLANCO_BRILLANTE+getTexto("UsoTresEnRaya.consola.esperarEnter.mensajeContinuar")));
		System.out.println(MARCO_INFERIOR);
		in.nextLine();
	}
	//Metodo estatico que recogera la posicion elegida por el usuario, que sera una casilla libre, o un 0 si quiere abandonar la partida:
	private static int recogerPosicion(Scanner in, LogicaTresEnRaya miJuego) {
		int pos;		//Variable que contendra la posicion elegida, o un -1 si hay que volver a pedirla.
		System.out.print(MARCO_MEDIO+"\n│ "+BLANCO);
		do {
			pos = leerNumero(in, 9);
			if(pos == -1) {mostrarErrorPosicion("UsoTresEnRaya.consola.recogerPosicion.mensaje.error.valorNoValido");}
			else if(pos != 0 && !miJuego.getMovimientoValido(pos)) {	//Si la casilla ya tiene una ficha mostramos su propio mensaje de error:
				mostrarErrorPosicion("UsoTresEnRaya.consola.recogerPosicion.mensaje.error.casillaOcupada");
				pos = -1;
			}
		}while(pos == -1);
		System.out.println(NEGRO_BRILLANTE+MARCO_INFERIOR);
		return pos;
	}
	//Metodo estatico que mostrara el error de la clave recibida al recoger la posicion, y dejara la consola lista para volver a introducirla:
	private static void mostrarErrorPosicion(String clave) {
		System.out.println(NEGRO_BRILLANTE+MARCO_MEDIO);
		System.out.println(calcularLinea(ROJO_BRILLANTE+getTexto(clave)));
		System.out.print(MARCO_MEDIO+"\n│ "+BLANCO);
	}
	//Metodo estatico que lee un numero entre el 0 y el maximo recibido. Si lo que escribe el usuario no vale devuelve -1:
	private static int leerNumero(Scanner in, int maximo) {
		try {	//Intentamos castear el dato a entero, y si no lo conseguimos controlamos la excepcion:
			int numero = Integer.parseInt(leerDato(in));
			return numero >= 0 && numero <= maximo ? numero : -1;
		}catch(NumberFormatException n) {
			return -1;
		}
	}
	//Metodo estatico que lee lo que escriba el usuario. Los enter de mas no cuentan como dato, simplemente se vuelve a esperar:
	static String leerDato(Scanner in) {
		String dato = in.nextLine().trim();
		while(dato.isEmpty()) {
			System.out.print(NEGRO_BRILLANTE+"\r│ "+BLANCO);
			dato = in.nextLine().trim();
		}
		return dato;
	}
	//Metodo estatico que devuelve el texto de la clave recibida, en el idioma elegido:
	private static String getTexto(String clave) {
		return Messages.getString(idioma+clave);
	}
	//Metodo estatico que devuelve una linea de la interfaz con el texto recibido alineado a la izquierda:
	private static String calcularLinea(String texto) {
		return LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, texto, 0);
	}
	//Metodo estatico encargado de imprimir una portada al iniciar el programa con una animacion:
	static void imprimirPortada() {
		//Calculamos todos los estados antes de empezar, para que la consola no se quede en blanco entre uno y otro.
		//Las X van apareciendo una a una en diagonal, y al final se muestran como la jugada ganadora:
		String[] estados = {calcularPortada(0, CYAN_BRILLANTE), calcularPortada(1, CYAN_BRILLANTE), calcularPortada(2, CYAN_BRILLANTE),
							calcularPortada(3, CYAN_BRILLANTE), calcularPortada(3, VERDE_BRILLANTE)};
		int tiempoAnimacion=225;
		//Imprimimos la animacion, y controlamos con 'try/catch' la excepcion 'InterruptedException':
		try {
			for(int i = 0 ; i < 4 ; i++) {
				System.out.print(estados[i]);
				Thread.sleep(tiempoAnimacion);borrarConsola();
			}
			System.out.print(estados[4]);
			Thread.sleep(tiempoAnimacion*2);
		}catch (Exception e) {
			System.out.println(calcularLinea(ROJO_SUBRAYADO_BRILLANTE+getTexto("UsoTresEnRaya.consola.portada.error")));
		}
	}
	//Metodo estatico que calcula y devuelve la portada entera, para imprimirla del tiron y asi que no se vea el cursor moverse como locooo:
	//Recibe cuantas X hay que dibujar en la diagonal del tablero, y el color de las X.
	static String calcularPortada(int fichas, String color) {
		String portada = NEGRO_BRILLANTE+MARCO_SUPERIOR+"\r\n";
		portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+getTexto("UsoTresEnRaya.consola.portada.version")+AMARILLO_BRILLANTE+VERSION, 1)+"\r\n";
		portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+Dibujos.BORDE_SUPERIOR, 1)+"\r\n";
		for(int fila = 0 ; fila < 3 ; fila++) {
			portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+Dibujos.LINEA_VACIA, 1)+"\r\n";
			for(int linea = 0 ; linea < 3 ; linea++) {
				String casillas = BLANCO+Dibujos.SEPARADOR_IZQUIERDO;
				for(int columna = 0 ; columna < 3 ; columna++) {
					if(columna == fila && fila < fichas) {casillas+=color+Dibujos.FICHA_X[linea]+BLANCO;}
					else {casillas+=Dibujos.SIN_FICHA;}
					if(columna < 2) {casillas+=Dibujos.SEPARADOR_CENTRAL;}
					else {casillas+=Dibujos.SEPARADOR_DERECHO;}
				}
				portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, casillas, 1)+"\r\n";
			}
			portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+Dibujos.LINEA_VACIA, 1)+"\r\n";
			if(fila < 2) {portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+Dibujos.BORDE_MEDIO, 1)+"\r\n";}
		}
		portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+Dibujos.BORDE_INFERIOR, 1)+"\r\n";
		portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, "", 1)+"\r\n";
		portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+getTexto("UsoTresEnRaya.consola.portada.autor.1")+AMARILLO_BRILLANTE+getTexto("UsoTresEnRaya.consola.portada.autor.2")+BLANCO+"   │   "+AMARILLO_BRILLANTE+getTexto("UsoTresEnRaya.consola.portada.autor.3"), 1)+"\r\n";
		return portada+MARCO_INFERIOR+"\r\n";
	}
	//Metodo estatico encargado de borrar la consola con codigos ANSI, igual en todos los sistemas operativos:
	static void borrarConsola() {
		System.out.print("\u001B[H\u001B[2J\u001B[3J");	//Cursor al inicio, borrado de la pantalla y borrado del historial.
		System.out.flush();
	}
}
