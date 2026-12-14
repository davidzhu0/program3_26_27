package main;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Data.GenerarDatos;
import Data.LeerCSV;
import db.GestorBD;
import domain.Actor;
import domain.Pelicula;
import domain.Sala;
import domain.Sesion;
import gui.VentanaCartelera;

public class main {

	public static void main(String[] args) {
		
		GestorBD gestorBD = new GestorBD();   // crea la BD y las tablas si no existe
		
		List<Pelicula> peliculas = crearPeliculas();
		LeerCSV.cargarResenas("resources/data/resenas.csv", peliculas);
		gestorBD.cargarResenas(peliculas);
		List<Sala> salas = GenerarDatos.crearSalas();
		List<Sesion> sesiones = GenerarDatos.generarSesiones(peliculas, salas, LocalDate.now(), 2);
		gestorBD.cargarButacasOcupadas(sesiones);
		gestorBD.cargarButacasDeshabilitadas(salas);
		List<Pelicula> cartelera = GenerarDatos.peliculasEnCartelera(sesiones, LocalDate.now());

		VentanaCartelera v = new VentanaCartelera(cartelera, sesiones);
		v.setVisible(true);

	}
	
	public static List<Pelicula> crearPeliculas() {
		List<Pelicula> peliculas = new ArrayList<>();
		peliculas.add(crearPelicula("256", "Titanic", "Un joven artista y una joven de clase alta se enamoran a bordo del Titanic.",
				"James Cameron", 1997, 195, 12, "Drama", 4.5, "Leonardo DiCaprio", "Kate Winslet"));
		peliculas.add(crearPelicula("506", "El Señor de los Anillos: El retorno del Rey", "Frodo y Sam llegan al Monte del Destino mientras se libra la batalla final.",
				"Peter Jackson", 2003, 200, 12, "Aventura", 4.7, "Elijah Wood", "Ian McKellen"));
		peliculas.add(crearPelicula("327", "Spider-Man", "Peter Parker obtiene poderes de araña y se enfrenta al Duende Verde.",
				"Sam Raimi", 2002, 116, 12, "Acción", 4.5, "Tobey Maguire", "Kirsten Dunst"));
		peliculas.add(crearPelicula("458", "Shrek 2", "Shrek y Fiona visitan a los padres de ella en el reino de Muy Muy Lejano.",
				"Andrew Adamson", 2004, 92, 0, "Animación", 4.5, "Mike Myers", "Eddie Murphy"));
		peliculas.add(crearPelicula("236", "Harry Potter y el cáliz de fuego", "Harry es elegido para participar en el Torneo de los Tres Magos.",
				"Mike Newell", 2005, 157, 12, "Fantasía", 4.4, "Daniel Radcliffe", "Emma Watson"));
		peliculas.add(crearPelicula("121", "Gladiator", "Un general romano traicionado busca venganza como gladiador.",
				"Ridley Scott", 2000, 154, 16, "Acción", 3.9, "Russell Crowe", "Joaquin Phoenix"));
		peliculas.add(crearPelicula("52", "Buscando a Nemo", "Un pez payaso cruza el océano para encontrar a su hijo.",
				"Andrew Stanton", 2003, 100, 0, "Animación", 5.0, "Albert Brooks", "Ellen DeGeneres"));
		peliculas.add(crearPelicula("585", "Matrix", "Un hacker descubre que el mundo en el que vive es una simulación.",
				"Lana Wachowski", 1999, 136, 16, "Ciencia ficción", 4.4, "Keanu Reeves", "Laurence Fishburne"));
		peliculas.add(crearPelicula("380", "Piratas del Caribe: La maldición de la Perla Negra", "El capitán Jack Sparrow intenta recuperar su barco.",
				"Gore Verbinski", 2003, 143, 12, "Aventura", 4.0, "Johnny Depp", "Orlando Bloom"));
		peliculas.add(crearPelicula("419", "Los Increíbles", "Una familia de superhéroes retirados vuelve a la acción.",
				"Brad Bird", 2004, 115, 7, "Animación", 4.9, "Craig T. Nelson", "Holly Hunter"));
		peliculas.add(crearPelicula("194", "Escuela de Rock", "Un músico se hace pasar por profesor y forma una banda con sus alumnos.",
				"Richard Linklater", 2003, 108, 7, "Comedia", 4.6, "Jack Black", "Joan Cusack"));
		peliculas.add(crearPelicula("226", "Saw II", "Jigsaw atrapa a un grupo de personas en una casa llena de trampas.",
				"Darren Lynn Bousman", 2005, 93, 18, "Terror", 1.9, "Tobin Bell", "Donnie Wahlberg"));
		return peliculas;
	}

	private static Pelicula crearPelicula(String id, String nombre, String descripcion, String director, int año,
			int duracion, int edadMinima, String genero, double puntuacion, String... actores) {
		Pelicula p = new Pelicula(id, nombre, descripcion, director, new ArrayList<>(), año, duracion, edadMinima,
				genero, puntuacion, 0);
		for (String nombreActor : actores) {
			Actor a = new Actor(nombreActor);
			a.getPeliculas().add(p);
			p.getActores().add(a);
		}
		return p;
	}
}