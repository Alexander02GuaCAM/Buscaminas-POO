package controlador;

import java.io.IOException;
import java.util.InputMismatchException;

import excepciones.CasillaMarcadaException;
import excepciones.CasillaYaDescubiertaException;
import excepciones.CoordenadaInvalidaException;
import modelo.EstadoJuego;
import modelo.Jugador;
import modelo.Partida;
import modelo.Tablero;
import persistencia.IGestorPartida;
import vista.VistaConsola;

public class ControladorBuscaminas {

	private static final String RUTA_PARTIDA_DEFAULT = "partidas/buscaminas.dat";

	private final VistaConsola vista;
	private final IGestorPartida gestorPartida;
	private Tablero tablero;
	private Jugador jugador;

	public ControladorBuscaminas(VistaConsola vista, IGestorPartida gestorPartida) {
		if (vista == null || gestorPartida == null) {
			throw new IllegalArgumentException("La vista y el gestor de partida son obligatorios.");
		}
		this.vista = vista;
		this.gestorPartida = gestorPartida;
	}

	public void iniciar() {
		vista.mostrarBienvenida();
		boolean ejecutando = true;
		while (ejecutando) {
			vista.mostrarMenuPrincipal();
			int opcion = leerOpcionSegura("Elige una opcion: ");
			if (opcion == -1) {
				continue;
			}
			switch (opcion) {
			case 1 -> iniciarNuevaPartida();
			case 2 -> cargarPartidaGuardada();
			case 3 -> {
				vista.mostrarMensaje("Gracias por jugar Buscaminas. Hasta pronto!");
				ejecutando = false;
			}
			default -> vista.mostrarError("Opcion invalida. Ingresa un numero entre 1 y 3.");
			}
		}
		vista.cerrar();
	}

	private void iniciarNuevaPartida() {
		String nombre = vista.leerTexto("Ingresa tu nombre: ");
		this.jugador = new Jugador(nombre);
		this.tablero = new Tablero();
		jugarPartida();
	}

	private void cargarPartidaGuardada() {
		try {
			Partida partida = gestorPartida.cargarPartida(RUTA_PARTIDA_DEFAULT);
			this.tablero = partida.getTablero();
			this.jugador = partida.getJugador();
			if (tablero.getEstado() != EstadoJuego.EN_CURSO) {
				vista.mostrarTablero(tablero, jugador, true);
				vista.mostrarMensaje("La partida guardada ya habia finalizado.");
				return;
			}
			vista.mostrarMensaje("Partida cargada correctamente. Bienvenida/o de nuevo, " + jugador.getNombre() + "!");
			jugarPartida();
		} catch (IOException | ClassNotFoundException e) {
			vista.mostrarError("No se pudo cargar la partida: " + e.getMessage());
		}
	}

	private void jugarPartida() {
		boolean enPartida = true;
		while (enPartida && tablero.getEstado() == EstadoJuego.EN_CURSO) {
			vista.mostrarTablero(tablero, jugador, false);
			vista.mostrarMenuAcciones();
			int opcion = leerOpcionSegura("Elige una accion: ");
			if (opcion == -1) {
				continue;
			}
			switch (opcion) {
			case 1 -> procesarDescubrir();
			case 2 -> procesarMarcar();
			case 3 -> guardarPartidaActual();
			case 4 -> enPartida = false;
			default -> vista.mostrarError("Accion invalida. Ingresa un numero entre 1 y 4.");
			}
		}
		if (tablero.getEstado() != EstadoJuego.EN_CURSO) {
			vista.mostrarTablero(tablero, jugador, true);
			vista.mostrarResultadoFinal(tablero, jugador);
		}
	}

	private int leerOpcionSegura(String etiqueta) {
		try {
			return vista.leerOpcion(etiqueta);
		} catch (InputMismatchException e) {
			vista.limpiarEntrada();
			vista.mostrarError("Entrada invalida. Debes ingresar un numero entero.");
			return -1;
		}
	}

	private void procesarDescubrir() {
		int[] coord = solicitarCoordenada();
		if (coord == null) {
			return;
		}
		try {
			tablero.descubrirCasilla(coord[0], coord[1]);
			jugador.incrementarMovimientos();
		} catch (CasillaYaDescubiertaException | CasillaMarcadaException | ArrayIndexOutOfBoundsException e) {
			vista.mostrarError(e.getMessage());
		}
	}

	private void procesarMarcar() {
		int[] coord = solicitarCoordenada();
		if (coord == null) {
			return;
		}
		try {
			tablero.alternarMarca(coord[0], coord[1]);
			jugador.setBanderasColocadas(tablero.contarBanderasColocadas());
		} catch (CasillaYaDescubiertaException | ArrayIndexOutOfBoundsException e) {
			vista.mostrarError(e.getMessage());
		}
	}

	private int[] solicitarCoordenada() {
		String entrada = vista.leerTexto("Ingresa coordenada (ej. A5): ");
		try {
			return Tablero.parsearCoordenada(entrada);
		} catch (CoordenadaInvalidaException e) {
			vista.mostrarError(e.getMessage());
			return null;
		}
	}

	private void guardarPartidaActual() {
		try {
			gestorPartida.guardarPartida(new Partida(tablero, jugador), RUTA_PARTIDA_DEFAULT);
			vista.mostrarMensaje("Partida guardada correctamente en " + RUTA_PARTIDA_DEFAULT);
		} catch (IOException e) {
			vista.mostrarError("No se pudo guardar la partida: " + e.getMessage());
		}
	}
}
