package modelo;

import java.io.Serializable;

public class Partida implements Serializable {

	private static final long serialVersionUID = 1L;
	private final Tablero tablero;
	private final Jugador jugador;

	public Partida(Tablero tablero, Jugador jugador) {
		if (tablero == null || jugador == null) {
			throw new IllegalArgumentException("El tablero y el jugador son obligatorios.");
		}
		this.tablero = tablero;
		this.jugador = jugador;
	}

	public Tablero getTablero() {
		return tablero;
	}

	public Jugador getJugador() {
		return jugador;
	}
}
