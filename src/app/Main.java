package app;

import controlador.ControladorBuscaminas;
import persistencia.GestorPersistenciaBinaria;
import persistencia.IGestorPartida;
import vista.VistaConsola;

public class Main {

	public static void main(String[] args) {
		VistaConsola vista = new VistaConsola();
		IGestorPartida gestor = new GestorPersistenciaBinaria();
		ControladorBuscaminas controlador = new ControladorBuscaminas(vista, gestor);
		controlador.iniciar();
	}
}
