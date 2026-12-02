package persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import excepciones.CasillaMarcadaException;
import excepciones.CasillaYaDescubiertaException;
import modelo.EstadoJuego;
import modelo.Jugador;
import modelo.Partida;
import modelo.Tablero;

class GestorPersistenciaBinariaTest {

	@TempDir
	Path carpetaTemporal;

	@Test
	void guardarYCargarPartidaConservaEstadoDelTableroYJugador()
			throws IOException, ClassNotFoundException, CasillaYaDescubiertaException, CasillaMarcadaException {
		int[][] minas = { { 0, 0 }, { 9, 9 } };
		Tablero tablero = new Tablero(minas);
		tablero.descubrirCasilla(0, 1);
		tablero.alternarMarca(0, 0);

		Jugador jugador = new Jugador("Alexander");
		jugador.incrementarMovimientos();
		jugador.setBanderasColocadas(1);

		Partida partidaOriginal = new Partida(tablero, jugador);
		Path archivo = carpetaTemporal.resolve("guardado").resolve("partida.dat");
		GestorPersistenciaBinaria gestor = new GestorPersistenciaBinaria();

		assertFalse(gestor.existePartida(archivo.toString()));
		gestor.guardarPartida(partidaOriginal, archivo.toString());
		assertTrue(gestor.existePartida(archivo.toString()));

		Partida partidaCargada = gestor.cargarPartida(archivo.toString());

		assertEquals("Alexander", partidaCargada.getJugador().getNombre());
		assertEquals(1, partidaCargada.getJugador().getMovimientos());
		assertEquals(1, partidaCargada.getJugador().getBanderasColocadas());
		assertEquals(EstadoJuego.EN_CURSO, partidaCargada.getTablero().getEstado());
		assertTrue(partidaCargada.getTablero().obtenerCasilla(0, 1).isDescubierta());
		assertEquals('1', partidaCargada.getTablero().obtenerCasilla(0, 1).obtenerSimbolo(false));
		assertTrue(partidaCargada.getTablero().obtenerCasilla(0, 0).isMarcada());
	}

	@Test
	void cargarArchivoInexistenteLanzaFileNotFoundException() {
		GestorPersistenciaBinaria gestor = new GestorPersistenciaBinaria();
		Path inexistente = carpetaTemporal.resolve("no_existe.dat");

		assertThrows(FileNotFoundException.class, () -> gestor.cargarPartida(inexistente.toString()));
	}

	@Test
	void cargarArchivoCorruptoLanzaIOException() throws IOException {
		GestorPersistenciaBinaria gestor = new GestorPersistenciaBinaria();
		Path corrupto = carpetaTemporal.resolve("corrupto.dat");
		Files.writeString(corrupto, "contenido invalido");

		assertThrows(IOException.class, () -> gestor.cargarPartida(corrupto.toString()));
	}

	@Test
	void parametrosInvalidosLanzanIllegalArgumentException() {
		GestorPersistenciaBinaria gestor = new GestorPersistenciaBinaria();
		Partida partida = new Partida(new Tablero(), new Jugador("Alexander"));

		assertThrows(IllegalArgumentException.class, () -> gestor.guardarPartida(null, "a.dat"));
		assertThrows(IllegalArgumentException.class, () -> gestor.guardarPartida(partida, "  "));
		assertThrows(IllegalArgumentException.class, () -> gestor.cargarPartida(""));
	}
}
