package cl.duoc.estim.repository;

import cl.duoc.estim.model.Juego;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

 // Repositorio que gestiona el acceso a datos y consultas SQL de los videojuegos en la base de datos
public class JuegoRepository {
    //guardarEnBiblioteca(Juego juego) — Registrar una compra
    //Qué hace: Inserta un juego nuevo en la tabla biblioteca junto con la fecha y hora exacta en que se adquirió (dd/MM/yyyy HH:mm).
    public boolean guardarEnBiblioteca(Juego juego) {
        String sql = """
            INSERT INTO biblioteca (titulo, genero, precio, descripcion, archivo_imagen, archivo_video, jugable, fecha_compra)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        String fechaActual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        try (Connection conn = ConexionDB.conectar();
             //Usa un PreparedStatement con signos de interrogación (?) para insertar cada atributo de forma segura (evitando errores de comillas o inyección SQL).
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, juego.getTitulo());
            pstmt.setString(2, juego.getGenero());
            pstmt.setInt(3, juego.getPrecio());
            pstmt.setString(4, juego.getDescripcion());
            pstmt.setString(5, juego.getArchivoImagen());
            pstmt.setString(6, juego.getArchivoVideo());
            pstmt.setInt(7, juego.isJugable() ? 1 : 0);
            pstmt.setString(8, fechaActual);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false; // Retorna false si el juego ya estaba comprado (PRIMARY KEY duplicada)
        }
    }
//Qué hace: Consulta todos los registros guardados en biblioteca (SELECT * FROM biblioteca) y devuelve una List<Juego> lista para mostrarse en la tabla de la pestaña Mi Biblioteca.
    public List<Juego> listarBiblioteca() {
        List<Juego> lista = new ArrayList<>();
        String sql = "SELECT * FROM biblioteca";
//Gracias al try-with-resources (try (Connection conn = ...)), cierra automáticamente la conexión y el ResultSet al terminar para no bloquear el archivo estim.db
        try (Connection conn = ConexionDB.conectar();
             Statement stmt = conn.createStatement();
             //Recorre fila por fila el ResultSet que devuelve SQLite.
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                //Por cada fila, reconstruye un objeto Juego leyendo sus columnas (titulo, genero, precio, etc.), vuelve a transformar jugable == 1 en booleano y le asigna su fechaCompra original.
                Juego j = new Juego(
                        rs.getString("titulo"),
                        rs.getString("genero"),
                        rs.getInt("precio"),
                        rs.getString("descripcion"),
                        rs.getString("archivo_imagen"),
                        rs.getString("archivo_video"),
                        rs.getInt("jugable") == 1
                );
                j.setFechaCompra(rs.getString("fecha_compra"));
                lista.add(j);
            }
        } catch (SQLException e) {
            System.err.println("Error al leer biblioteca: " + e.getMessage());
        }
        return lista;
    }
//Qué hace: Borra de SQLite el juego cuyo título coincida con el seleccionado por el usuario en la tabla (DELETE FROM biblioteca WHERE titulo = ?).
    public void eliminarDeBiblioteca(String titulo) {
        String sql = "DELETE FROM biblioteca WHERE titulo = ?";
        try (Connection conn = ConexionDB.conectar();
             //Recibe el nombre del título, lo vincula al PreparedStatement y ejecuta executeUpdate(), dejando el juego disponible nuevamente para volver a comprarse en la tienda.
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, titulo);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al eliminar de biblioteca: " + e.getMessage());
        }
    }
}