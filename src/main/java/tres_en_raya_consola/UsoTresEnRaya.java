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
	//Tablero del juego:
	private static LogicaTresEnRaya miJuego = new LogicaTresEnRaya();		//Creamos un objeto de la clase LogicaTresEnRaya.
	//Separador de interfaz que se va a usar:
	private static final String separadorInterfaz ="──────────────────────────────────────────────────────────";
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
		int opc;		//Variable que contendra la opcion elegida por el usuario referente al menu.
		boolean abandonada;		//Variable que indicara si el usuario ha abandonado la partida.
		//Bucle 'do While' que se mantendra iterando hasta que el usuario elija la opcion '0'.
		do {
			abandonada=false;
			opc=menu(in);	//Llamamos al menu para recoger la opcion elegida por el usuario.
			borrarConsola();
			//La opcion 1 del menu es para que jueguen JugadorX vs JugadorO:	(Empiezan las X)
			if(opc == 1) {
				abandonada=opcP1vsP2(in);
			}
			//La opcion 2 del menu es para que jueguen JugadorX vs IAO:		(Empiezan las X)
			else if(opc == 2) {
				abandonada=opcP1vsIA2(in);
			}
			//La opcion 3 del menu es para que jueguen IAX vs JugadorO:		(Empiezan las X)
			else if(opc == 3) {
				abandonada=opcIA1vsP2(in);
			}
			//La opcion 4 del menu es para que jueguen IAX vs IAO:		(Empiezan las X)
			else if(opc == 4) {
				abandonada=opcIA1vsIA2(in);
			}
			//La opcion 5 del menu es para cambiar de idioma:
			else if(opc==5) {	//Pasamos a llevar al submenu de idiomas para realizar un cambio de idioma.
				int opc2;	//Variable que contendra la opcion elegida por el usuario referente al menu.
				System.out.println(NEGRO_BRILLANTE+"┌"+separadorInterfaz+"┐");
				opc2=menuIdiomas(in);	//Obtenemos la opcion elegida por el usuario.
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				//Cambiamos el idioma antes de mostrar el mensaje, para que salga ya en el idioma elegido:
				if(opc2==1) {idioma="ES.";}
				else if(opc2==2) {idioma="EN.";}
				if(opc2!=0) {
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.main.opc11.idiomaElegido"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.main.mensajeContinuar"), 0));
					System.out.println("└"+separadorInterfaz+"┘");in.nextLine();
				}
				borrarConsola();
			}
			//Siempre que se haya jugado una partida, se reiniciara el tablero y se borrara la consola. Si no se ha abandonado, antes se mostrara el siguiente mensaje:
			if(opc!=0&&opc!=5) {
				miJuego.setIniciar();
				if(!abandonada) {
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.main.mensajeContinuar"), 0));
					System.out.println("└"+separadorInterfaz+"┘");
					in.nextLine();
				}
				borrarConsola();
			}
		}while(opc!=0);
	}
	//Metodo estatico que mostrara un menu para recoger y devolver la opcion elegida por el usuario:
	//Recibe como parametros un escaner, un booleano indicando si se debe dibujar union o no, y el separador de interfaz que se utilizara.
	static int menuIdiomas(Scanner in) {
		//Strings para guardar el texto procesado a mostrar e imprimirlo del tiron y asi que no se vea el cursor moverse como locooo:
		String cuerpo = "", cabeceraError = "";
		int opc = -1;		//Variable opcion que guardara el valor de la opcion elegida.
		String aux="";		//String auxiliar para leer los datos con el y luego castear a entero.
		//Procesamos el texto a mostrar:
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc1.0")+CYAN_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc1.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc1.2"), 0)+"\r\n";
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc2.0")+CYAN_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc2.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc2.2"), 0)+"\r\n";
		cuerpo+="├"+separadorInterfaz+"┤\r\n";
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc0.0")+ROJO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc0.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeOpc0.2"), 0)+"\r\n";
		cuerpo+= ("├"+separadorInterfaz+"┤\r\n│ "+BLANCO);
		cabeceraError+=(NEGRO_BRILLANTE+"┌"+separadorInterfaz+"┐\r\n");
		cabeceraError+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, ROJO_SUBRAYADO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.error.opcionNoValida"), 0)+"\r\n";
		cabeceraError+=("├"+separadorInterfaz+"┤\r\n");
		System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menuIdiomas.mensajeIntroducirDatos"), 0));
		System.out.println("├"+separadorInterfaz+"┤");
		//Controlamos la opcion elegida por el usuario:
		do {
			System.out.print(cuerpo);
			aux=leerDato(in);	//La primera vez leemos en 'aux'.
			try {	//Intentamos castear a 'aux' a entero, y si no lo conseguimos controlamos la excepcion:
				opc=Integer.parseInt(aux);
				if(opc<0||opc>2) {	//Si 'opc' no esta en el valor indicado mostramos mensaje de error:
					borrarConsola();
					System.out.print(cabeceraError);
				}
			}catch(NumberFormatException n) {	//Mostramos mensaje de error cuando se captura la excepcion:
				borrarConsola();
				System.out.print(cabeceraError);
			}
		}while(opc<0||opc>2);
		return opc;	//Devolvemos el valor de 'opc'.
	}
	//Metodo estatico que ejecutara la opcion numero 4 del menu, es decir IA X vs IA O. Devuelve true si se abandona la partida:
	public static boolean opcIA1vsIA2(Scanner in) {
		borrarConsola();
		miJuego.getDibujaTablero(separadorInterfaz, idioma);
		//Mostramos un mensaje para que la IA 1 introduzca la posicion en la que desea colocar su ficha:
		do {
			System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
			System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsIA2.mensaje.mueve.IAX"), 0));
			System.out.println("└"+separadorInterfaz+"┘");
			if(in.nextLine().trim().equals("0")) {return true;}
			miJuego.setMueveOrdenador(1, 2);
			borrarConsola();
			miJuego.getDibujaTablero(separadorInterfaz, idioma);
			//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria de la IA X y si es asi mostramos un mensaje:
			if(miJuego.getGanaJugador(1)) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsIA2.mensaje.gana.IAX"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
			else if(!miJuego.getQuedanMovimientos()) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsIA2.mensaje.empate"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Sino, pasara a jugar la IA de las O:
			else {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsIA2.mensaje.mueve.IAO"), 0));
				System.out.println("└"+separadorInterfaz+"┘");
				if(in.nextLine().trim().equals("0")) {return true;}
				miJuego.setMueveOrdenador(2, 1);
				borrarConsola();
				miJuego.getDibujaTablero(separadorInterfaz, idioma);
				//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria de la IA O y si es asi mostramos un mensaje:
				if(miJuego.getGanaJugador(2)) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsIA2.mensaje.gana.IAO"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
				//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
				else if(!miJuego.getQuedanMovimientos()) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsIA2.mensaje.empate"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
			}
		}while(!(miJuego.getGanaJugador(1)) && !(miJuego.getGanaJugador(2)) && miJuego.getQuedanMovimientos());
		return false;
	}
	//Metodo estatico que ejecutara la opcion numero 3 del menu, es decir IA X vs Jugador O. Devuelve true si se abandona la partida:
	public static boolean opcIA1vsP2(Scanner in) {
		int pos = -1;			//Variable que contendra la posicion elegida por el jugador.
		borrarConsola();
		miJuego.getDibujaTablero(separadorInterfaz, idioma);
		//Mostramos un mensaje para que la IA 1 introduzca la posicion en la que desea colocar su ficha:
		do {
			System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
			System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsP2.mensaje.mueve.IAX"), 0));
			System.out.println("└"+separadorInterfaz+"┘");
			if(in.nextLine().trim().equals("0")) {return true;}
			miJuego.setMueveOrdenador(1, 2);
			borrarConsola();
			miJuego.getDibujaTablero(separadorInterfaz, idioma);
			//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria de la IA X y si es asi mostramos un mensaje:
			if(miJuego.getGanaJugador(1)) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsP2.mensaje.gana.IAX"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
			else if(!miJuego.getQuedanMovimientos()) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsP2.mensaje.empate"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Sino, pasara a jugar el jugador las O:
			else {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsP2.mensaje.mueve.JO"), 0));
				pos = recogerPosicion(in);
				if(pos == 0) {return true;}
				miJuego.setMueveJugador(pos, 2);
				borrarConsola();
				miJuego.getDibujaTablero(separadorInterfaz, idioma);
				//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria del jugador O y si es asi mostramos un mensaje:
				if(miJuego.getGanaJugador(2)) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsP2.mensaje.gana.JO"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
				//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
				else if(!miJuego.getQuedanMovimientos()) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcIA1vsP2.mensaje.empate"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
			}
		}while(!(miJuego.getGanaJugador(1)) && !(miJuego.getGanaJugador(2)) && miJuego.getQuedanMovimientos());
		return false;
	}
	//Metodo estatico que ejecutara la opcion numero 2 del menu, es decir Jugador X vs IA O. Devuelve true si se abandona la partida:
	public static boolean opcP1vsIA2(Scanner in) {
		int pos = -1;			//Variable que contendra la posicion elegida por el jugador.
		borrarConsola();
		miJuego.getDibujaTablero(separadorInterfaz, idioma);
		//Mostramos un mensaje para que el jugador 1 introduzca la posicion en la que desea colocar su ficha:
		do {
			System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
			System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsIA2.mensaje.mueve.JX"), 0));
			pos = recogerPosicion(in);
			if(pos == 0) {return true;}
			miJuego.setMueveJugador(pos, 1);
			borrarConsola();
			miJuego.getDibujaTablero(separadorInterfaz, idioma);
			//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria del jugador X y si es asi mostramos un mensaje:
			if(miJuego.getGanaJugador(1)) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsIA2.mensaje.gana.JX"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
			else if(!miJuego.getQuedanMovimientos()) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsIA2.mensaje.empate"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Sino, pasara a jugar la IA de las O:
			else {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsIA2.mensaje.mueve.IAO"), 0));
				System.out.println("└"+separadorInterfaz+"┘");
				if(in.nextLine().trim().equals("0")) {return true;}
				miJuego.setMueveOrdenador(2, 1);
				borrarConsola();
				miJuego.getDibujaTablero(separadorInterfaz, idioma);
				//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria de la IA O y si es asi mostramos un mensaje:
				if(miJuego.getGanaJugador(2)) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsIA2.mensaje.gana.IAO"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
				//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
				else if(!miJuego.getQuedanMovimientos()) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsIA2.mensaje.empate"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
			}
		}while(!(miJuego.getGanaJugador(1)) && !(miJuego.getGanaJugador(2)) && miJuego.getQuedanMovimientos());
		return false;
	}
	//Metodo estatico que ejecutara la opcion numero 1 del menu, es decir Jugador X vs Jugador O. Devuelve true si se abandona la partida:
	public static boolean opcP1vsP2(Scanner in) {
		int pos = -1;			//Variable que contendra la posicion elegida por el jugador.
		borrarConsola();
		miJuego.getDibujaTablero(separadorInterfaz, idioma);
		//Mostramos un mensaje para que el jugador 1 introduzca la posicion en la que desea colocar su ficha:
		do {
			System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
			System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsP2.mensaje.mueve.JX"), 0));
			pos = recogerPosicion(in);
			if(pos == 0) {return true;}
			miJuego.setMueveJugador(pos, 1);
			borrarConsola();
			miJuego.getDibujaTablero(separadorInterfaz, idioma);
			//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria del jugador X y si es asi mostramos un mensaje:
			if(miJuego.getGanaJugador(1)) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsP2.mensaje.gana.JX"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
			else if(!miJuego.getQuedanMovimientos()) {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsP2.mensaje.empate"), 0));
				System.out.println("├"+separadorInterfaz+"┤");
			}
			//Sino, pasara a jugar el jugador de las O:
			else {
				System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
				System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsP2.mensaje.mueve.JO"), 0));
				pos = recogerPosicion(in);
				if(pos == 0) {return true;}
				miJuego.setMueveJugador(pos, 2);
				borrarConsola();
				miJuego.getDibujaTablero(separadorInterfaz, idioma);
				//Utilizamos el metodo "getGanaJugador" para comprobar si hay victoria del jugador O y si es asi mostramos un mensaje:
				if(miJuego.getGanaJugador(2)) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsP2.mensaje.gana.JO"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
				//Comprobamos con el metodo "getQuedanMovimientos" del objeto "mijuego" si quedan movimientos y si no quedan mostramos mensaje de empate:
				else if(!miJuego.getQuedanMovimientos()) {
					System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
					System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.opcP1vsP2.mensaje.empate"), 0));
					System.out.println("├"+separadorInterfaz+"┤");
				}
			}
		}while(!(miJuego.getGanaJugador(1)) && !(miJuego.getGanaJugador(2)) && miJuego.getQuedanMovimientos());
		return false;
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
	//Metodo estatico que mostrara un mensaje para recoger la posicion elegida por el usuario, o un 0 si quiere abandonar la partida:
	public static int recogerPosicion(Scanner in) {
		//Variables necesarias para la obtencion de la posicion:
		String aux = "";
		int pos = -1;
		//Pedimos la posicion y controlamos la entrada de datos:
		System.out.print  ("├"+separadorInterfaz+"┤\n│ "+BLANCO);
		do {
			aux = leerDato(in);
			try {	//Intentamos castear a 'aux' a entero, y si no lo conseguimos controlamos la excepcion:
				pos = Integer.parseInt(aux);
				if(pos < 0 || pos > 9) {	//Si 'pos' no esta en el valor indicado mostramos mensaje de error:
					mostrarErrorPosicion("UsoTresEnRaya.consola.recogerPosicion.mensaje.error.valorNoValido");
				}
				else if(pos != 0 && !(miJuego.getMovimientoValido(pos))) {	//Si la casilla ya tiene una ficha mostramos su propio mensaje de error:
					mostrarErrorPosicion("UsoTresEnRaya.consola.recogerPosicion.mensaje.error.casillaOcupada");
				}
			}catch(NumberFormatException n) {	//Mostramos mensaje de error cuando se captura la excepcion:
				mostrarErrorPosicion("UsoTresEnRaya.consola.recogerPosicion.mensaje.error.valorNoValido");
			}
		}while(pos < 0 || pos > 9 || (pos != 0 && !(miJuego.getMovimientoValido(pos))));
		System.out.println(NEGRO_BRILLANTE+"└"+separadorInterfaz+"┘");
		//Retornamos la posicion:
		return pos;
	}
	//Metodo estatico que mostrara el error de la clave recibida al recoger la posicion, y dejara la consola lista para volver a introducirla:
	private static void mostrarErrorPosicion(String clave) {
		System.out.println(NEGRO_BRILLANTE+"├"+separadorInterfaz+"┤");
		System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, ROJO_BRILLANTE+Messages.getString(idioma+clave), 0));
		System.out.print  ("├"+separadorInterfaz+"┤\n│ "+BLANCO);
	}
	//Metodo estatico que mostrara un menu para recoger y devolver la opcion elegida por el usuario:
	public static int menu(Scanner in) {
		//Strings para guardar el texto procesado a mostrar e imprimirlo del tiron y asi que no se vea el cursor moverse como locooo:
		String cuerpo = "", cabeceraError = "";
		int opc = -1;		//Variable opcion que guardara el valor de la opcion elegida.
		String aux="";		//String auxiliar para leer los datos con el y luego castear a entero.
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc1.0")+CYAN_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc1.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc1.2"), 0)+"\r\n";
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc2.0")+CYAN_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc2.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc2.2"), 0)+"\r\n";
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc3.0")+CYAN_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc3.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc3.2"), 0)+"\r\n";
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc4.0")+CYAN_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc4.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc4.2"), 0)+"\r\n";
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc5.0")+CYAN_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc5.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc5.2"), 0)+"\r\n";
		cuerpo+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc0.0")+ROJO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc0.1")+BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeOpc0.2"), 0)+"\r\n";
		cuerpo+=  ("├"+separadorInterfaz+"┤\r\n│ "+BLANCO);
		cabeceraError+=(NEGRO_BRILLANTE+"┌"+separadorInterfaz+"┐\r\n");
		cabeceraError+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, ROJO_SUBRAYADO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.error.opcionNoValida"), 0)+"\r\n";
		cabeceraError+=("├"+separadorInterfaz+"┤\r\n");
		//Procesamos el texto a mostrar:
		System.out.println(NEGRO_BRILLANTE+"┌"+separadorInterfaz+"┐");
		System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.menu.mensajeIntroducirDatos"), 0));
		System.out.println("├"+separadorInterfaz+"┤");
		//Con un bucle 'do While' controlamos la opcion elegida por el usuario:
		do {
			System.out.print(cuerpo);
			aux=leerDato(in);	//La primera vez leemos en 'aux'.
			try {	//Intentamos castear a 'aux' a entero, y si no lo conseguimos controlamos la excepcion:
				opc=Integer.parseInt(aux);
				if(opc<0||opc>5) {	//Si 'opc' no esta en el valor indicado mostramos mensaje de error:
					borrarConsola();
					System.out.print(cabeceraError);
				}
			}catch(NumberFormatException n) {	//Mostramos mensaje de error cuando se captura la excepcion:
				borrarConsola();
				System.out.print(cabeceraError);
			}
		}while(opc<0||opc>5);
		return opc;	//Devolvemos el valor de 'opc'.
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
			System.out.println(LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, ROJO_SUBRAYADO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.portada.error"), 0));
		}
	}
	//Metodo estatico que calcula y devuelve la portada entera, para imprimirla del tiron y asi que no se vea el cursor moverse como locooo:
	//Recibe cuantas X hay que dibujar en la diagonal del tablero, y el color de las X.
	static String calcularPortada(int fichas, String color) {
		String portada = NEGRO_BRILLANTE+"┌"+separadorInterfaz+"┐\r\n";
		portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+Messages.getString(idioma+"UsoTresEnRaya.consola.portada.version")+AMARILLO_BRILLANTE+VERSION, 1)+"\r\n";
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
		portada+=LogicaTresEnRaya.calcularMensajesInterfaz(separadorInterfaz, BLANCO+Messages.getString(idioma+"UsoTresEnRaya.consola.portada.autor.1")+AMARILLO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.portada.autor.2")+BLANCO+"   │   "+AMARILLO_BRILLANTE+Messages.getString(idioma+"UsoTresEnRaya.consola.portada.autor.3"), 1)+"\r\n";
		return portada+"└"+separadorInterfaz+"┘\r\n";
	}
	//Metodo estatico encargado de borrar la consola con codigos ANSI, igual en todos los sistemas operativos:
	static void borrarConsola() {
		System.out.print("\u001B[H\u001B[2J\u001B[3J");	//Cursor al inicio, borrado de la pantalla y borrado del historial.
		System.out.flush();
	}
}
