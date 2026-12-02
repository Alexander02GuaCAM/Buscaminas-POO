package modelo;

public class CasillaSegura extends Casilla {

	private static final long serialVersionUID = 1L;
	private int minasAdyacentes;

	public CasillaSegura(int fila, int columna) {
		super(fila, columna);
		this.minasAdyacentes = 0;
	}

	public int getMinasAdyacentes() {
		return minasAdyacentes;
	}

	public void setMinasAdyacentes(int minasAdyacentes) {
		if (minasAdyacentes < 0 || minasAdyacentes > 8) {
			throw new IllegalArgumentException("El número de minas adyacentes debe estar entre 0 y 8.");
		}
		this.minasAdyacentes = minasAdyacentes;
	}

	@Override
	public boolean esMina() {
		return false;
	}

	@Override
	public char obtenerSimbolo(boolean revelarTodo) {
		if (!isDescubierta()) {
			return obtenerSimboloOculto();
		}
		if (minasAdyacentes == 0) {
			return 'V';
		}
		return (char) ('0' + minasAdyacentes);
	}
}
