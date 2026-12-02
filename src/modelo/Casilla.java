package modelo;

import java.io.Serializable;

import excepciones.CasillaMarcadaException;
import excepciones.CasillaYaDescubiertaException;

public abstract class Casilla implements Serializable, IRepresentable {

	private static final long serialVersionUID = 1L;
	private final int fila;
	private final int columna;
	private boolean descubierta;
	private boolean marcada;

	protected Casilla(int fila, int columna) {
		this.fila = fila;
		this.columna = columna;
		this.descubierta = false;
		this.marcada = false;
	}

	public int getFila() {
		return fila;
	}

	public int getColumna() {
		return columna;
	}

	public boolean isDescubierta() {
		return descubierta;
	}

	public boolean isMarcada() {
		return marcada;
	}

	public void alternarMarca() throws CasillaYaDescubiertaException {
		if (descubierta) {
			throw new CasillaYaDescubiertaException("La casilla ya está descubierta y no se puede marcar.");
		}
		marcada = !marcada;
	}

	public void descubrir() throws CasillaYaDescubiertaException, CasillaMarcadaException {
		if (descubierta) {
			throw new CasillaYaDescubiertaException("La casilla ya ha sido descubierta.");
		}
		if (marcada) {
			throw new CasillaMarcadaException("La casilla está marcada. Desmárcala antes de descubrirla.");
		}
		descubierta = true;
	}

	protected char obtenerSimboloOculto() {
		return marcada ? 'M' : '#';
	}

	public abstract boolean esMina();

	@Override
	public abstract char obtenerSimbolo(boolean revelarTodo);
}
