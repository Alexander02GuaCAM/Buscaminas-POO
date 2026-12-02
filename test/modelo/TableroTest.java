package modelo;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import excepciones.CasillaMarcadaException;
import excepciones.CasillaYaDescubiertaException;
import excepciones.CoordenadaInvalidaException;

class TableroTest {

	@Test
	void tableroAleatorioTieneDimension10x10Y10Minas() {
		Tablero tablero = new Tablero();

		assertEquals(10, Tablero.FILAS);
		assertEquals(10, Tablero.COLUMNAS);
		assertEquals(10, Tablero.TOTAL_MINAS);
		assertEquals(10, tablero.contarMinasEnTablero());
		assertEquals(90, tablero.contarCasillasSegurasTotales());
		assertEquals(EstadoJuego.EN_CURSO, tablero.getEstado());
	}

	@Test
	void parseoDeCoordenadasValidaA1HastaJ10() throws CoordenadaInvalidaException {
		assertArrayEquals(new int[] { 0, 0 }, Tablero.parsearCoordenada("A1"));
		assertArrayEquals(new int[] { 0, 4 }, Tablero.parsearCoordenada("a5"));
		assertArrayEquals(new int[] { 9, 9 }, Tablero.parsearCoordenada(" J10 "));

		assertThrows(CoordenadaInvalidaException.class, () -> Tablero.parsearCoordenada(""));
		assertThrows(CoordenadaInvalidaException.class, () -> Tablero.parsearCoordenada("K1"));
		assertThrows(CoordenadaInvalidaException.class, () -> Tablero.parsearCoordenada("A0"));
		assertThrows(CoordenadaInvalidaException.class, () -> Tablero.parsearCoordenada("A11"));
		assertThrows(CoordenadaInvalidaException.class, () -> Tablero.parsearCoordenada("5A"));
	}

	@Test
	void accesoFueraDeLimitesLanzaArrayIndexOutOfBoundsException() {
		Tablero tablero = new Tablero();

		assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.obtenerCasilla(-1, 0));
		assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.obtenerCasilla(10, 0));
		assertThrows(ArrayIndexOutOfBoundsException.class, () -> tablero.obtenerCasilla(0, 10));
	}

	@Test
	void calculaCorrectamenteMinasAdyacentesIncluyendoDiagonales() {
		int[][] minas = { { 0, 0 }, { 0, 1 }, { 1, 0 } };
		Tablero tablero = new Tablero(minas);

		CasillaSegura esquina = (CasillaSegura) tablero.obtenerCasilla(1, 1);
		CasillaSegura borde = (CasillaSegura) tablero.obtenerCasilla(0, 2);
		CasillaSegura lejana = (CasillaSegura) tablero.obtenerCasilla(5, 5);

		assertEquals(3, esquina.getMinasAdyacentes());
		assertEquals(1, borde.getMinasAdyacentes());
		assertEquals(0, lejana.getMinasAdyacentes());
	}

	@Test
	void descubrirCasillaVaciaExpandeAutomaticamenteHastaLosNumeros()
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		int[][] minas = { { 8, 8 }, { 8, 9 }, { 9, 8 } };
		Tablero tablero = new Tablero(minas);

		EstadoJuego estado = tablero.descubrirCasilla(0, 0);

		assertEquals(EstadoJuego.EN_CURSO, estado);
		assertTrue(tablero.obtenerCasilla(0, 0).isDescubierta());
		assertEquals('V', tablero.obtenerCasilla(0, 0).obtenerSimbolo(false));
		assertTrue(tablero.obtenerCasilla(7, 7).isDescubierta());
		assertEquals('1', tablero.obtenerCasilla(7, 7).obtenerSimbolo(false));
		assertFalse(tablero.obtenerCasilla(9, 9).isDescubierta());
		assertEquals(96, tablero.contarCasillasSegurasDescubiertas());
	}

	@Test
	void descubrirMinaTerminaElJuegoEnDerrota()
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		int[][] minas = { { 2, 3 } };
		Tablero tablero = new Tablero(minas);

		EstadoJuego estado = tablero.descubrirCasilla(2, 3);

		assertEquals(EstadoJuego.PERDIDO, estado);
		assertEquals('X', tablero.obtenerCasilla(2, 3).obtenerSimbolo(false));
	}

	@Test
	void descubrirTodasLasCasillasSegurasTerminaElJuegoEnVictoria()
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		int[][] minas = { { 0, 0 } };
		Tablero tablero = new Tablero(minas);

		EstadoJuego estado = tablero.descubrirCasilla(9, 9);

		assertEquals(EstadoJuego.GANADO, estado);
		assertEquals(EstadoJuego.GANADO, tablero.getEstado());
	}

	@Test
	void marcarYDesmarcarCasillaProtegeContraDescubrimientoAccidental()
			throws CasillaYaDescubiertaException {
		int[][] minas = { { 0, 0 } };
		Tablero tablero = new Tablero(minas);

		tablero.alternarMarca(0, 0);
		assertEquals(1, tablero.contarBanderasColocadas());
		assertThrows(CasillaMarcadaException.class, () -> tablero.descubrirCasilla(0, 0));

		tablero.alternarMarca(0, 0);
		assertEquals(0, tablero.contarBanderasColocadas());
	}

	@Test
	void descubrirCasillaYaDescubiertaLanzaCasillaYaDescubiertaException()
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		int[][] minas = { { 0, 0 } };
		Tablero tablero = new Tablero(minas);

		tablero.descubrirCasilla(0, 1);

		assertThrows(CasillaYaDescubiertaException.class, () -> tablero.descubrirCasilla(0, 1));
	}
}
