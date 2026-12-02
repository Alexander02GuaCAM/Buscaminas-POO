package persistencia;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import modelo.Partida;

public class GestorPersistenciaBinaria implements IGestorPartida {

	@Override
	public void guardarPartida(Partida partida, String rutaArchivo) throws IOException {
		if (partida == null) {
			throw new IllegalArgumentException("La partida no puede ser nula.");
		}
		validarRuta(rutaArchivo);
		Path ruta = Path.of(rutaArchivo);
		Path carpetaPadre = ruta.getParent();
		if (carpetaPadre != null) {
			Files.createDirectories(carpetaPadre);
		}
		try (OutputStream archivo = Files.newOutputStream(ruta);
				ObjectOutputStream salida = new ObjectOutputStream(archivo)) {
			salida.writeObject(partida);
		}
	}

	@Override
	public Partida cargarPartida(String rutaArchivo) throws IOException, ClassNotFoundException {
		validarRuta(rutaArchivo);
		Path ruta = Path.of(rutaArchivo);
		if (!Files.isRegularFile(ruta)) {
			throw new FileNotFoundException("No se encontró una partida guardada en: " + rutaArchivo);
		}
		try (InputStream archivo = Files.newInputStream(ruta);
				ObjectInputStream entrada = new ObjectInputStream(archivo)) {
			Object objeto = entrada.readObject();
			if (!(objeto instanceof Partida partida)) {
				throw new IOException("El archivo no contiene una partida válida.");
			}
			return partida;
		}
	}

	@Override
	public boolean existePartida(String rutaArchivo) {
		if (rutaArchivo == null || rutaArchivo.isBlank()) {
			return false;
		}
		return Files.isRegularFile(Path.of(rutaArchivo));
	}

	private void validarRuta(String rutaArchivo) {
		if (rutaArchivo == null || rutaArchivo.isBlank()) {
			throw new IllegalArgumentException("La ruta del archivo no puede estar vacía.");
		}
	}
}
