package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class JugadorTest {

	@Test
	void jugadorSeInicializaConNombreYCeroMovimientos() {
		Jugador jugador = new Jugador("Alexander");

		assertEquals("Alexander", jugador.getNombre());
		assertEquals(0, jugador.getMovimientos());
		assertEquals(0, jugador.getBanderasColocadas());
	}

	@Test
	void incrementarMovimientosYActualizarBanderasFuncionaCorrectamente() {
		Jugador jugador = new Jugador("Alexander");

		jugador.incrementarMovimientos();
		jugador.incrementarMovimientos();
		jugador.setBanderasColocadas(3);

		assertEquals(2, jugador.getMovimientos());
		assertEquals(3, jugador.getBanderasColocadas());
	}
}
