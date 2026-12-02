package modelo;

import java.io.Serializable;

public class Jugador implements Serializable {

	private static final long serialVersionUID = 1L;
	private String nombre;
	private int movimientos;
	private int banderasColocadas;

	public Jugador(String nombre) {
		setNombre(nombre);
		this.movimientos = 0;
		this.banderasColocadas = 0;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			this.nombre = "Jugador";
		} else {
			this.nombre = nombre.trim();
		}
	}

	public int getMovimientos() {
		return movimientos;
	}

	public void incrementarMovimientos() {
		this.movimientos++;
	}

	public int getBanderasColocadas() {
		return banderasColocadas;
	}

	public void setBanderasColocadas(int banderasColocadas) {
		if (banderasColocadas < 0) {
			throw new IllegalArgumentException("Las banderas no pueden ser negativas.");
		}
		this.banderasColocadas = banderasColocadas;
	}
}
