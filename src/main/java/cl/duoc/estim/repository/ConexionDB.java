package cl.duoc.estim.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

 // Clase encargada de establecer y administrar la conexion con la base de datos SQLite local
public class ConexionDB {
    private static final String URL = "jdbc:sqlite:estim.db";
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void inicializarTabla() {
        String sql = """
            CREATE TABLE IF NOT EXISTS biblioteca (
                titulo TEXT PRIMARY KEY,
                genero TEXT NOT NULL,
                precio INTEGER NOT NULL,
                descripcion TEXT,
                archivo_imagen TEXT,
                archivo_video TEXT,
                jugable INTEGER NOT NULL,
                fecha_compra TEXT NOT NULL
            );
            """;
        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al inicializar SQLite: " + e.getMessage());
        }
    }

}
