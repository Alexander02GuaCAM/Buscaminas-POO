package vista;

import java.util.InputMismatchException;
import java.util.Scanner;

import modelo.Casilla;
import modelo.EstadoJuego;
import modelo.Jugador;
import modelo.Tablero;

public class VistaConsola {

	private final Scanner scanner;

	public VistaConsola() {
		this.scanner = new Scanner(System.in);
	}

	public void mostrarBienvenida() {
		System.out.println("============================================");
		System.out.println("         BUSCAMINAS EN CONSOLA - POO        ");
		System.out.println("============================================");
		System.out.println("Leyenda: [#] Cubierta  [M] Marcada  [V] Vacia");
		System.out.println("         [1-8] Minas cercanas  [X] Mina");
	}

	public void mostrarMenuPrincipal() {
		System.out.println();
		System.out.println("--- MENU PRINCIPAL ---");
		System.out.println("1. Nueva partida");
		System.out.println("2. Cargar partida guardada");
		System.out.println("3. Salir");
	}

	public void mostrarMenuAcciones() {
		System.out.println();
		System.out.println("Acciones:");
		System.out.println("1. Descubrir casilla");
		System.out.println("2. Marcar / Desmarcar mina");
		System.out.println("3. Guardar partida");
		System.out.println("4. Volver al menu principal");
	}

	public void mostrarTablero(Tablero tablero, Jugador jugador, boolean revelarTodo) {
		System.out.println();
		System.out.println("Jugador: " + jugador.getNombre()
				+ " | Movimientos: " + jugador.getMovimientos()
				+ " | Banderas: " + tablero.contarBanderasColocadas() + "/" + tablero.getTotalMinas());
		System.out.print("    ");
		for (int c = 1; c <= Tablero.COLUMNAS; c++) {
			System.out.printf(" %-3d", c);
		}
		System.out.println();
		imprimirSeparador();
		for (int f = 0; f < Tablero.FILAS; f++) {
			char letraFila = (char) ('A' + f);
			System.out.print(" " + letraFila + " |");
			for (int c = 0; c < Tablero.COLUMNAS; c++) {
				Casilla casilla = tablero.obtenerCasilla(f, c);
				System.out.print(" " + casilla.obtenerSimbolo(revelarTodo) + " |");
			}
			System.out.println();
			imprimirSeparador();
		}
	}

	private void imprimirSeparador() {
		System.out.print("   +");
		for (int c = 0; c < Tablero.COLUMNAS; c++) {
			System.out.print("---+");
		}
		System.out.println();
	}

	public int leerOpcion(String etiqueta) throws InputMismatchException {
		System.out.print(etiqueta);
		int opcion = scanner.nextInt();
		scanner.nextLine();
		return opcion;
	}

	public void limpiarEntrada() {
		if (scanner.hasNextLine()) {
			scanner.nextLine();
		}
	}

	public String leerTexto(String etiqueta) {
		System.out.print(etiqueta);
		return scanner.nextLine();
	}

	public void mostrarMensaje(String mensaje) {
		System.out.println(mensaje);
	}

	public void mostrarError(String mensaje) {
		System.out.println("[ERROR] " + mensaje);
	}

	public void mostrarResultadoFinal(Tablero tablero, Jugador jugador) {
		System.out.println();
		if (tablero.getEstado() == EstadoJuego.GANADO) {
			System.out.println("FELICIDADES " + jugador.getNombre().toUpperCase() + "! Descubriste todas las casillas seguras.");
		} else if (tablero.getEstado() == EstadoJuego.PERDIDO) {
			System.out.println("BOOM! Pisaste una mina, " + jugador.getNombre() + ". Fin de la partida.");
		}
		System.out.println("Total de movimientos realizados: " + jugador.getMovimientos());
	}

	public void cerrar() {
		scanner.close();
	}
}
