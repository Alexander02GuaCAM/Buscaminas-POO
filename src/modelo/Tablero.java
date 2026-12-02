package modelo;

import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Random;
import java.util.function.Predicate;

import excepciones.CasillaMarcadaException;
import excepciones.CasillaYaDescubiertaException;
import excepciones.CoordenadaInvalidaException;

public class Tablero implements Serializable {

	private static final long serialVersionUID = 1L;
	public static final int FILAS = 10;
	public static final int COLUMNAS = 10;
	public static final int TOTAL_MINAS = 10;
	private static final int[] DESPLAZAMIENTOS = { -1, 0, 1 };

	private final Casilla[][] casillas;
	private final int totalMinas;
	private EstadoJuego estado;

	public Tablero() {
		this.casillas = new Casilla[FILAS][COLUMNAS];
		this.totalMinas = TOTAL_MINAS;
		this.estado = EstadoJuego.EN_CURSO;
		inicializarCasillasSeguras();
		colocarMinasAleatorias(TOTAL_MINAS);
		calcularMinasAdyacentes();
	}

	public Tablero(int[][] coordenadasMinas) {
		if (coordenadasMinas == null) {
			throw new IllegalArgumentException("Las coordenadas de minas no pueden ser nulas.");
		}
		this.casillas = new Casilla[FILAS][COLUMNAS];
		this.estado = EstadoJuego.EN_CURSO;
		inicializarCasillasSeguras();
		int minasColocadas = 0;
		for (int[] coordenada : coordenadasMinas) {
			if (coordenada == null || coordenada.length != 2) {
				throw new IllegalArgumentException("Cada coordenada debe tener fila y columna.");
			}
			int fila = coordenada[0];
			int columna = coordenada[1];
			validarLimites(fila, columna);
			if (!casillas[fila][columna].esMina()) {
				casillas[fila][columna] = new CasillaMina(fila, columna);
				minasColocadas++;
			}
		}
		this.totalMinas = minasColocadas;
		calcularMinasAdyacentes();
	}

	public static int[] parsearCoordenada(String entrada) throws CoordenadaInvalidaException {
		if (entrada == null) {
			throw new CoordenadaInvalidaException("La coordenada no puede estar vacía.");
		}
		String limpia = entrada.trim().toUpperCase();
		if (limpia.length() < 2 || limpia.length() > 3) {
			throw new CoordenadaInvalidaException("Formato inválido. Usa una letra (A-J) y un número (1-10), por ejemplo A5.");
		}
		char letraFila = limpia.charAt(0);
		if (letraFila < 'A' || letraFila >= 'A' + FILAS) {
			throw new CoordenadaInvalidaException("La fila debe estar entre A y J.");
		}
		int columna;
		try {
			columna = Integer.parseInt(limpia.substring(1));
		} catch (NumberFormatException e) {
			throw new CoordenadaInvalidaException("La columna debe ser un número entre 1 y 10.");
		}
		if (columna < 1 || columna > COLUMNAS) {
			throw new CoordenadaInvalidaException("La columna debe estar entre 1 y 10.");
		}
		return new int[] { letraFila - 'A', columna - 1 };
	}

	private void inicializarCasillasSeguras() {
		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLUMNAS; c++) {
				casillas[f][c] = new CasillaSegura(f, c);
			}
		}
	}

	private void colocarMinasAleatorias(int cantidad) {
		Random random = new Random();
		int colocadas = 0;
		while (colocadas < cantidad) {
			int fila = random.nextInt(FILAS);
			int columna = random.nextInt(COLUMNAS);
			if (!casillas[fila][columna].esMina()) {
				casillas[fila][columna] = new CasillaMina(fila, columna);
				colocadas++;
			}
		}
	}

	private void calcularMinasAdyacentes() {
		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLUMNAS; c++) {
				if (casillas[f][c] instanceof CasillaSegura segura) {
					segura.setMinasAdyacentes(contarMinasVecinas(f, c));
				}
			}
		}
	}

	private int contarMinasVecinas(int fila, int columna) {
		int minas = 0;
		for (int df : DESPLAZAMIENTOS) {
			for (int dc : DESPLAZAMIENTOS) {
				if (df == 0 && dc == 0) {
					continue;
				}
				int nf = fila + df;
				int nc = columna + dc;
				if (estaDentroDeLimites(nf, nc) && casillas[nf][nc].esMina()) {
					minas++;
				}
			}
		}
		return minas;
	}

	private boolean estaDentroDeLimites(int fila, int columna) {
		return fila >= 0 && fila < FILAS && columna >= 0 && columna < COLUMNAS;
	}

	private void validarLimites(int fila, int columna) {
		if (!estaDentroDeLimites(fila, columna)) {
			throw new ArrayIndexOutOfBoundsException("Coordenada fuera de los límites del tablero 10x10.");
		}
	}

	public Casilla obtenerCasilla(int fila, int columna) {
		validarLimites(fila, columna);
		return casillas[fila][columna];
	}

	public EstadoJuego descubrirCasilla(int fila, int columna)
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		validarLimites(fila, columna);
		if (estado != EstadoJuego.EN_CURSO) {
			throw new IllegalStateException("La partida ya ha finalizado.");
		}
		Casilla casilla = casillas[fila][columna];
		casilla.descubrir();
		if (casilla.esMina()) {
			estado = EstadoJuego.PERDIDO;
			return estado;
		}
		if (casilla instanceof CasillaSegura segura && segura.getMinasAdyacentes() == 0) {
			expandirVacias(fila, columna);
		}
		if (contarCasillasSegurasDescubiertas() == contarCasillasSegurasTotales()) {
			estado = EstadoJuego.GANADO;
		}
		return estado;
	}

	private void expandirVacias(int filaInicial, int columnaInicial) {
		Queue<int[]> cola = new ArrayDeque<>();
		cola.add(new int[] { filaInicial, columnaInicial });
		while (!cola.isEmpty()) {
			int[] actual = cola.poll();
			for (int df : DESPLAZAMIENTOS) {
				for (int dc : DESPLAZAMIENTOS) {
					if (df == 0 && dc == 0) {
						continue;
					}
					int nf = actual[0] + df;
					int nc = actual[1] + dc;
					if (!estaDentroDeLimites(nf, nc)) {
						continue;
					}
					Casilla vecina = casillas[nf][nc];
					if (vecina.esMina() || vecina.isDescubierta() || vecina.isMarcada()) {
						continue;
					}
					try {
						vecina.descubrir();
					} catch (CasillaYaDescubiertaException | CasillaMarcadaException ignored) {
						continue;
					}
					if (vecina instanceof CasillaSegura seguraVecina && seguraVecina.getMinasAdyacentes() == 0) {
						cola.add(new int[] { nf, nc });
					}
				}
			}
		}
	}

	public void alternarMarca(int fila, int columna) throws CasillaYaDescubiertaException {
		validarLimites(fila, columna);
		if (estado != EstadoJuego.EN_CURSO) {
			throw new IllegalStateException("La partida ya ha finalizado.");
		}
		casillas[fila][columna].alternarMarca();
	}

	private int contarCasillas(Predicate<Casilla> criterio) {
		int total = 0;
		for (int f = 0; f < FILAS; f++) {
			for (int c = 0; c < COLUMNAS; c++) {
				if (criterio.test(casillas[f][c])) {
					total++;
				}
			}
		}
		return total;
	}

	public int contarMinasEnTablero() {
		return contarCasillas(Casilla::esMina);
	}

	public int contarBanderasColocadas() {
		return contarCasillas(Casilla::isMarcada);
	}

	public int contarCasillasSegurasDescubiertas() {
		return contarCasillas(c -> !c.esMina() && c.isDescubierta());
	}

	public int contarCasillasSegurasTotales() {
		return (FILAS * COLUMNAS) - totalMinas;
	}

	public EstadoJuego getEstado() {
		return estado;
	}

	public int getTotalMinas() {
		return totalMinas;
	}
}
