package cl.duoc.estim.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionDB {

    private static String obtenerUrlBD() {
        try {
            Path carpetaDatos = Paths.get(System.getProperty("user.home"), ".estim_data");
            Files.createDirectories(carpetaDatos);
            return "jdbc:sqlite:" + carpetaDatos.resolve("estim.db").toAbsolutePath();
        } catch (Exception e) {
            return "jdbc:sqlite:estim.db";
        }
    }

    public static Connection conectar() throws SQLException {
        Connection conn = DriverManager.getConnection(obtenerUrlBD());
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void inicializarTabla() {
        String sqlPerfil = """
            CREATE TABLE IF NOT EXISTS perfil (
                id INTEGER PRIMARY KEY CHECK (id = 1),
                nombre TEXT NOT NULL,
                ruta_foto TEXT
            );
            """;

        String sqlBiblioteca = """
            CREATE TABLE IF NOT EXISTS biblioteca (
                codigo TEXT PRIMARY KEY,
                titulo TEXT NOT NULL UNIQUE,
                genero TEXT NOT NULL,
                tipo_edicion TEXT NOT NULL,
                precio INTEGER NOT NULL,
                descripcion TEXT,
                archivo_imagen TEXT,
                archivo_video TEXT,
                jugable INTEGER NOT NULL,
                fecha_compra TEXT NOT NULL,
                estado TEXT NOT NULL DEFAULT 'COMPRADO',
                dato_extra_1 TEXT,
                dato_extra_2 TEXT,
                perfil_id INTEGER NOT NULL DEFAULT 1,
                FOREIGN KEY (perfil_id) REFERENCES perfil(id)
            );
            """;

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlPerfil);
            stmt.execute("INSERT OR IGNORE INTO perfil (id, nombre, ruta_foto) VALUES (1, 'Jugador Estim', NULL);");
            stmt.execute(sqlBiblioteca);
        } catch (SQLException e) {
            System.err.println("Error al inicializar SQLite: " + e.getMessage());
        }
    }

    public static void guardarPerfil(String nombre, String rutaFoto) {
        String sql = """
            INSERT INTO perfil (id, nombre, ruta_foto)
            VALUES (1, ?, ?)
            ON CONFLICT(id) DO UPDATE SET
                nombre = excluded.nombre,
                ruta_foto = COALESCE(excluded.ruta_foto, perfil.ruta_foto);
            """;
        try (Connection conn = conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, rutaFoto);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar perfil: " + e.getMessage());
        }
    }

    public static String[] cargarPerfil() {
        String sql = "SELECT nombre, ruta_foto FROM perfil WHERE id = 1";
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return new String[]{rs.getString("nombre"), rs.getString("ruta_foto")};
            }
        } catch (SQLException e) {
            System.err.println("Error al cargar perfil: " + e.getMessage());
        }
        return null;
    }
}