package persistencia;

import java.io.IOException;

import modelo.Partida;

public interface IGestorPartida {

	void guardarPartida(Partida partida, String rutaArchivo) throws IOException;

	Partida cargarPartida(String rutaArchivo) throws IOException, ClassNotFoundException;

	boolean existePartida(String rutaArchivo);
}
