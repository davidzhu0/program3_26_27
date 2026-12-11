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
import java.util.List;


import domain.Socio;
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

			if (!stmt.execute(sqlUsuario)) {
				System.out.println("- Se ha creado la tabla Usuario");
			}
			if (!stmt.execute(sqlEntrada)) {
				System.out.println("- Se ha creado la tabla Entrada");
			}
			if (!stmt.execute(sqlResena)) {
				System.out.println("- Se ha creado la tabla Resena");
			}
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
}
