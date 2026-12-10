package Data;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import domain.Pelicula;
import domain.Resena;

public class LeerCSV {

	//idPelicula;usuario;texto
	public static void cargarResenas(String ruta, List<Pelicula> peliculas) {
		Map<String, Pelicula> mapa = new HashMap<>();
		for (Pelicula p : peliculas) {
			mapa.put(p.getId(), p);
		}

		File file = new File(ruta);
		try {
			Scanner sc = new Scanner(file, "UTF-8");
			sc.nextLine();
			while (sc.hasNextLine()) {
				String linea = sc.nextLine();
				String[] datos = linea.split(";");
				if (datos.length < 3) continue;

				Pelicula p = mapa.get(datos[0]);
				if (p != null) {
					p.getResenas().add(new Resena(p, datos[1], datos[2]));
				}
			}
			sc.close();
		} catch (FileNotFoundException e) {
			System.err.println("No se encuentra el fichero: " + ruta);
		}
	}
}