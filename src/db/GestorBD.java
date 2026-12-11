package db;

import java.beans.Statement;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;

public class GestorBD {
	protected static final String DATABASE_FOLDER = "resources/db";
	protected static final String DATABASE_FILE = DATABASE_FOLDER + "/cine.db";
	protected static final String CONNECTION_STRING = "jdbc:sqlite:" + DATABASE_FILE;
	
	public void crearBBDD() {
		//Se abre la conexión y se obtiene el Statement
		//Al abrir la conexión, si no existía el fichero, se crea la base de datos
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
		     Statement stmt = con.createStatement()) {

			String sqlUsuario = "CREATE TABLE IF NOT EXISTS CLIENTE (\n"
	                   + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
	                   + " NAME TEXT NOT NULL,\n"
	                   + " EMAIL TEXT NOT NULL,\n"
	                   + " PASSWORD TEXT NOT NULL\n"
	                   + ");";

			String sqlEntrada = "CREATE TABLE IF NOT EXISTS CLIENTE (\n"
	                   + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
	                   + " NAME TEXT NOT NULL,\n"
	                   + " EMAIL TEXT NOT NULL,\n"
	                   + " PASSWORD TEXT NOT NULL\n"
	                   + ");";

			String sqlResena = "CREATE TABLE IF NOT EXISTS CLIENTE (\n"
	                   + " ID INTEGER PRIMARY KEY AUTOINCREMENT,\n"
	                   + " NAME TEXT NOT NULL,\n"
	                   + " EMAIL TEXT NOT NULL,\n"
	                   + " PASSWORD TEXT NOT NULL\n"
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
}
