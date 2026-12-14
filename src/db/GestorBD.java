package db;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import domain.Butaca;
import domain.Entrada;
import domain.Pelicula;
import domain.Resena;
import domain.Sesion;
import domain.Socio;
import domain.Sala;
import domain.Usuario;
public class GestorBD {
	protected static final String DATABASE_FOLDER = "resources/db";
	protected static final String DATABASE_FILE = DATABASE_FOLDER + "/cine.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	
	public GestorBD() {
		crearBBDD();
	}
	
	public void crearBBDD() {
		new File(DATABASE_FOLDER).mkdirs();
		//Se abre la conexión y se obtiene el Statement
		//Al abrir la conexión, si no existía el fichero, se crea la base de datos
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
		     Statement stmt = con.createStatement()) {

			String sqlUsuario = "CREATE TABLE IF NOT EXISTS USUARIO (\n"
	                  + " ID TEXT PRIMARY KEY,\n"
	                  + " NOMBRE TEXT NOT NULL UNIQUE,\n"
	                  + " CORREO TEXT NOT NULL,\n"
	                  + " CONTRASENA TEXT NOT NULL,\n"
	                  + " SOCIO TEXT NOT NULL,\n"
	                  + " ENTRADAS_GRATIS INTEGER DEFAULT 0\n"
	                  + ");";

			String sqlEntrada = "CREATE TABLE IF NOT EXISTS ENTRADA (\n"
	                  + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
	                  + " ID_USUARIO TEXT NOT NULL,\n"
	                  + " ID_SESION TEXT NOT NULL,\n"
	                  + " FILA INTEGER NOT NULL,\n"
	                  + " NUMERO INTEGER NOT NULL,\n"
	                  + " PRECIO REAL NOT NULL,\n"
	                  + " FOREIGN KEY (ID_USUARIO) REFERENCES USUARIO(ID)\n"
	                  + ");";

			String sqlResena = "CREATE TABLE IF NOT EXISTS RESENA (\n"
	                 + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
	                 + " ID_PELICULA TEXT NOT NULL,\n"
	                 + " USUARIO TEXT NOT NULL,\n"
	                 + " TEXTO TEXT NOT NULL,\n"
	                 + " NOTA_GENERAL INTEGER,\n"
	                 + " NOTA_DIRECCION INTEGER,\n"
	                 + " NOTA_REPARTO INTEGER\n"
	                 + ");";
			
			String sqlButacaDeshabilitada = "CREATE TABLE IF NOT EXISTS BUTACA_DESHABILITADA (\n"
	                 + " NUMERO_SALA INTEGER NOT NULL,\n"
	                 + " FILA INTEGER NOT NULL,\n"
	                 + " NUMERO INTEGER NOT NULL,\n"
	                 + " PRIMARY KEY (NUMERO_SALA, FILA, NUMERO)\n"
	                 + ");";

			//EL ADMIN ES(usuario: admin, contraseña: admin)
			String sqlAdmin = "INSERT OR IGNORE INTO USUARIO (ID, NOMBRE, CORREO, CONTRASENA, SOCIO, ENTRADAS_GRATIS) " 
					+ "VALUES ('ADMIN', 'admin', 'admin@cine.com', 'admin', 'BASE', 0);";

			if (!stmt.execute(sqlUsuario)) {
				System.out.println("- Se ha creado la tabla Usuario");
			}
			if (!stmt.execute(sqlEntrada)) {
				System.out.println("- Se ha creado la tabla Entrada");
			}
			if (!stmt.execute(sqlResena)) {
				System.out.println("- Se ha creado la tabla Resena");
			}
			if (!stmt.execute(sqlButacaDeshabilitada)) {
				System.out.println("- Se ha creado la tabla Butaca_Deshabilitada");
			}
			stmt.executeUpdate(sqlAdmin);
		} catch (Exception ex) {
			System.err.format("* Error al crear la BBDD: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}
	
	public void borrarBBDD() {
		//Se abre la conexión y se obtiene el Statement
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
		     Statement stmt = con.createStatement()) {

			//Se ejecutan las sentencias de borrado de las tablas
			stmt.execute("DROP TABLE IF EXISTS ENTRADA");
			stmt.execute("DROP TABLE IF EXISTS RESENA");
			stmt.execute("DROP TABLE IF EXISTS USUARIO");
			System.out.println("\n\n- Se han borrado las tablas");
		} catch (Exception ex) {
			System.err.format("\n* Error al borrar la BBDD: %s", ex.getMessage());
			ex.printStackTrace();
		}

		try {
			//Se borra el fichero de la BBDD
			Files.delete(Paths.get(DATABASE_FILE));
			System.out.println("\n- Se ha borrado el fichero de la BBDD");
		} catch (Exception ex) {
			System.err.format("\n* Error al borrar el archivo de la BBDD: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}
	
	public void insertarUsuarios(Usuario... usuarios) {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "INSERT INTO USUARIO (ID, NOMBRE, CORREO, CONTRASENA, SOCIO, ENTRADAS_GRATIS) VALUES (?,?,?,?,?,?)";
			PreparedStatement pstmt = con.prepareStatement(sql);
			for (Usuario usuario : usuarios) {
				pstmt.setString(1, usuario.getIdUsuario());
				pstmt.setString(2, usuario.getNombre());
				pstmt.setString(3, usuario.getCorreo());
				pstmt.setString(4, usuario.getContrasena());
				pstmt.setString(5, usuario.getSocio().name());
				pstmt.setInt(6, usuario.getEntradasGratis());
				if (pstmt.executeUpdate() == 1) {
					System.out.println("Usuario insertado: " + usuario);
				}
			}
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al insertar usuarios: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}
	public List<Usuario> obtenerUsuarios() {
		List<Usuario> usuarios = new ArrayList<>();

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT * FROM USUARIO";
			PreparedStatement pstmt = con.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			Usuario usuario;
			while (rs.next()) {
				usuario = new Usuario(rs.getString("ID"), rs.getString("NOMBRE"), rs.getString("CORREO"),
						rs.getString("CONTRASENA"), Socio.valueOf(rs.getString("SOCIO")));
				usuario.setEntradasGratis(rs.getInt("ENTRADAS_GRATIS"));
				usuarios.add(usuario);
			}
			System.out.println("\n Se han obtenido " + usuarios.size() + " usuarios");

			rs.close();
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al obtener usuarios: %s", ex.getMessage());
			ex.printStackTrace();
		}
		return usuarios;
	}

	public Usuario obtenerUsuarioNombre(String nombre) {
		Usuario usuario = null;

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT * FROM USUARIO WHERE NOMBRE = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, nombre);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				usuario = new Usuario(rs.getString("ID"), rs.getString("NOMBRE"), rs.getString("CORREO"),
						rs.getString("CONTRASENA"), Socio.valueOf(rs.getString("SOCIO")));
				usuario.setEntradasGratis(rs.getInt("ENTRADAS_GRATIS"));
				System.out.println("El usuario con el nombre " + nombre + " es " + usuario);
			} else {
				System.out.println("No existe ningún usuario con el nombre " + nombre);
			}

			rs.close();
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al obtener el usuario: %s", ex.getMessage());
			ex.printStackTrace();
		}
		return usuario;
	}
	
	public void actualizarUsuario(Usuario usuario) {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "UPDATE USUARIO SET SOCIO = ?, ENTRADAS_GRATIS = ? WHERE ID = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setString(1, usuario.getSocio().name());
			pstmt.setInt(2, usuario.getEntradasGratis());
			pstmt.setString(3, usuario.getIdUsuario());
			int resultado = pstmt.executeUpdate();
			System.out.println("El resultado de actualizar el usuario " + usuario.getIdUsuario() + " fue: " + resultado);
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al actualizar el usuario: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}
	public void insertarEntradas(Entrada... entradas) {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "INSERT INTO ENTRADA (ID_USUARIO, ID_SESION, FILA, NUMERO, PRECIO) VALUES (?,?,?,?,?)";
			PreparedStatement pstmt = con.prepareStatement(sql);
			for (Entrada entrada : entradas) {
				pstmt.setString(1, entrada.getUsuario().getIdUsuario());
				pstmt.setString(2, entrada.getSesion().getId());
				pstmt.setInt(3, entrada.getButaca().getFila());
				pstmt.setInt(4, entrada.getButaca().getNumero());
				pstmt.setDouble(5, entrada.getPrecio());
				if (pstmt.executeUpdate() == 1) {
					System.out.println("Entrada insertada: " + entrada);
				}
			}
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al insertar entradas: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}

	//Marca como ocupadas las butacas ya vendidas de cada sesión 
	public void cargarButacasOcupadas(List<Sesion> sesiones) {
		Map<String, Sesion> mapaSesiones = new HashMap<>();
		for (Sesion s : sesiones) {
			mapaSesiones.put(s.getId(), s);
		}

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT * FROM ENTRADA";
			PreparedStatement pstmt = con.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Sesion sesion = mapaSesiones.get(rs.getString("ID_SESION"));
				if (sesion != null) {
					Butaca butaca = buscarButaca(sesion, rs.getInt("FILA"), rs.getInt("NUMERO"));
					if (butaca != null) {
						sesion.getButacasOcupadas().add(butaca);
					}
				}
			}
			rs.close();
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al cargar las butacas ocupadas: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}

	private Butaca buscarButaca(Sesion sesion, int fila, int numero) {
		for (Butaca b : sesion.getSala().getButacas()) {
			if (b.getFila() == fila && b.getNumero() == numero) {
				return b;
			}
		}
		return null;
	}
	
	public void insertarResenas(Resena... resenas) {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "INSERT INTO RESENA (ID_PELICULA, USUARIO, TEXTO, NOTA_GENERAL, NOTA_DIRECCION, NOTA_REPARTO) VALUES (?,?,?,?,?,?)";
			PreparedStatement pstmt = con.prepareStatement(sql);
			for (Resena resena : resenas) {
				pstmt.setString(1, resena.getPelicula().getId());
				pstmt.setString(2, resena.getUsuario());
				pstmt.setString(3, resena.getTexto());
				pstmt.setInt(4, resena.getNotaGeneral());
				pstmt.setInt(5, resena.getNotaDireccion());
				pstmt.setInt(6, resena.getNotaReparto());
				if (pstmt.executeUpdate() == 1) {
					System.out.println("Reseña insertada: " + resena);
				}
			}
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al insertar reseñas: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}

	//Añade a cada película las reseñas guardadas en la BD
	public void cargarResenas(List<Pelicula> peliculas) {
		Map<String, Pelicula> mapaPeliculas = new HashMap<>();
		for (Pelicula p : peliculas) {
			mapaPeliculas.put(p.getId(), p);
		}

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT * FROM RESENA";
			PreparedStatement pstmt = con.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Pelicula pelicula = mapaPeliculas.get(rs.getString("ID_PELICULA"));
				if (pelicula != null) {
					pelicula.getResenas().add(new Resena(pelicula, rs.getString("USUARIO"), rs.getString("TEXTO"),
							rs.getInt("NOTA_GENERAL"), rs.getInt("NOTA_DIRECCION"), rs.getInt("NOTA_REPARTO")));
				}
			}
			rs.close();
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al cargar las reseñas: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}
	public void insertarButacaDeshabilitada(Butaca butaca) {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "INSERT INTO BUTACA_DESHABILITADA (NUMERO_SALA, FILA, NUMERO) VALUES (?,?,?)";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, butaca.getSala().getNumero());
			pstmt.setInt(2, butaca.getFila());
			pstmt.setInt(3, butaca.getNumero());
			if (pstmt.executeUpdate() == 1) {
				System.out.println("Butaca deshabilitada: sala " + butaca.getSala().getNumero()
						+ ", fila " + butaca.getFila() + ", butaca " + butaca.getNumero());
			}
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al deshabilitar la butaca: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}

	public void borrarButacaDeshabilitada(Butaca butaca) {
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "DELETE FROM BUTACA_DESHABILITADA WHERE NUMERO_SALA = ? AND FILA = ? AND NUMERO = ?";
			PreparedStatement pstmt = con.prepareStatement(sql);
			pstmt.setInt(1, butaca.getSala().getNumero());
			pstmt.setInt(2, butaca.getFila());
			pstmt.setInt(3, butaca.getNumero());
			if (pstmt.executeUpdate() == 1) {
				System.out.println("Butaca habilitada de nuevo: sala " + butaca.getSala().getNumero()
						+ ", fila " + butaca.getFila() + ", butaca " + butaca.getNumero());
			}
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al habilitar la butaca: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}

	public void cargarButacasDeshabilitadas(List<Sala> salas) {
		Map<Integer, Sala> mapaSalas = new HashMap<>();
		for (Sala s : salas) {
			mapaSalas.put(s.getNumero(), s);
		}

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING)) {
			String sql = "SELECT * FROM BUTACA_DESHABILITADA";
			PreparedStatement pstmt = con.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Sala sala = mapaSalas.get(rs.getInt("NUMERO_SALA"));
				if (sala != null) {
					for (Butaca b : sala.getButacas()) {
						if (b.getFila() == rs.getInt("FILA") && b.getNumero() == rs.getInt("NUMERO")) {
							sala.getButacasDeshabilitadas().add(b);
						}
					}
				}
			}
			rs.close();
			pstmt.close();
		} catch (Exception ex) {
			System.err.format("\n* Error al cargar las butacas deshabilitadas: %s", ex.getMessage());
			ex.printStackTrace();
		}
	}
}
