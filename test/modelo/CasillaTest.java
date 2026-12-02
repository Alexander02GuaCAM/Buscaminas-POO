package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import excepciones.CasillaMarcadaException;
import excepciones.CasillaYaDescubiertaException;

class CasillaTest {

	@Test
	void casillaSeguraInicialEstaCubiertaYNoMarcada() {
		CasillaSegura casilla = new CasillaSegura(0, 0);

		assertEquals(0, casilla.getFila());
		assertEquals(0, casilla.getColumna());
		assertFalse(casilla.isDescubierta());
		assertFalse(casilla.isMarcada());
		assertFalse(casilla.esMina());
		assertEquals('#', casilla.obtenerSimbolo(false));
	}

	@Test
	void casillaSeguraVaciaMuestraVAlDescubrirse() throws CasillaYaDescubiertaException, CasillaMarcadaException {
		CasillaSegura casilla = new CasillaSegura(2, 3);
		casilla.setMinasAdyacentes(0);

		casilla.descubrir();

		assertTrue(casilla.isDescubierta());
		assertEquals('V', casilla.obtenerSimbolo(false));
	}

	@Test
	void casillaSeguraConMinasAdyacentesMuestraNumeroAlDescubrirse()
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		CasillaSegura casilla = new CasillaSegura(4, 5);
		casilla.setMinasAdyacentes(3);

		casilla.descubrir();

		assertEquals('3', casilla.obtenerSimbolo(false));
	}

	@Test
	void casillaMinaMuestraXAlDescubrirseORevelarse()
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		CasillaMina mina = new CasillaMina(1, 1);

		assertTrue(mina.esMina());
		assertEquals('#', mina.obtenerSimbolo(false));
		assertEquals('X', mina.obtenerSimbolo(true));

		mina.descubrir();

		assertTrue(mina.isDescubierta());
		assertEquals('X', mina.obtenerSimbolo(false));
	}

	@Test
	void alternarMarcaCambiaSimboloYEvitaDescubrimientoAccidental()
			throws CasillaYaDescubiertaException {
		CasillaMina mina = new CasillaMina(0, 1);

		mina.alternarMarca();
		assertTrue(mina.isMarcada());
		assertEquals('M', mina.obtenerSimbolo(false));

		assertThrows(CasillaMarcadaException.class, mina::descubrir);

		mina.alternarMarca();
		assertFalse(mina.isMarcada());
		assertEquals('#', mina.obtenerSimbolo(false));
	}

	@Test
	void descubrirCasillaYaDescubiertaLanzaExcepcion()
			throws CasillaYaDescubiertaException, CasillaMarcadaException {
		CasillaSegura casilla = new CasillaSegura(0, 0);
		casilla.descubrir();

		assertThrows(CasillaYaDescubiertaException.class, casilla::descubrir);
		assertThrows(CasillaYaDescubiertaException.class, casilla::alternarMarca);
	}
}
