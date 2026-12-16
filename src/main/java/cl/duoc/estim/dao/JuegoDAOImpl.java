package cl.duoc.estim.dao;

import cl.duoc.estim.model.Juego;
import cl.duoc.estim.model.JuegoEdicionEspecial;
import cl.duoc.estim.model.JuegoEstandar;
import cl.duoc.estim.repository.ConexionDB;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class JuegoDAOImpl implements JuegoDAO {

    @Override
    public boolean guardar(Juego juego) {
        String sql = """
            INSERT INTO biblioteca (
                codigo, titulo, genero, tipo_edicion, precio, descripcion,
                archivo_imagen, archivo_video, jugable, fecha_compra,
                estado, dato_extra_1, dato_extra_2, perfil_id
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
            """;
        String fechaActual = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

        String tipo;
        String extra1;
        String extra2;

        if (juego instanceof JuegoEdicionEspecial esp) {
            tipo = "ESPECIAL";
            extra1 = esp.getContenidoExtra();
            extra2 = String.valueOf(esp.getBonoPuntos());
        } else if (juego instanceof JuegoEstandar est) {
            tipo = "ESTANDAR";
            extra1 = est.getPlataforma();
            extra2 = String.valueOf(est.isSoporteMando());
        } else {
            tipo = "ESTANDAR";
            extra1 = "PC Windows";
            extra2 = "true";
        }

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, juego.getCodigo());
            pstmt.setString(2, juego.getTitulo());
            pstmt.setString(3, juego.getGenero());
            pstmt.setString(4, tipo);
            pstmt.setInt(5, juego.getPrecio());
            pstmt.setString(6, juego.getDescripcion());
            pstmt.setString(7, juego.getArchivoImagen());
            pstmt.setString(8, juego.getArchivoVideo());
            pstmt.setInt(9, juego.isJugable() ? 1 : 0);
            pstmt.setString(10, fechaActual);
            pstmt.setString(11, juego.getEstado());
            pstmt.setString(12, extra1);
            pstmt.setString(13, extra2);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al guardar juego: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Juego> listarTodos() {
        List<Juego> lista = new ArrayList<>();
        String sql = "SELECT * FROM biblioteca";

        try (Connection conn = ConexionDB.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String titulo = rs.getString("titulo");
                String genero = rs.getString("genero");
                String tipo = rs.getString("tipo_edicion");
                int precio = rs.getInt("precio");
                String desc = rs.getString("descripcion");
                String img = rs.getString("archivo_imagen");
                String vid = rs.getString("archivo_video");
                boolean jugable = rs.getInt("jugable") == 1;
                String extra1 = rs.getString("dato_extra_1");
                String extra2 = rs.getString("dato_extra_2");

                Juego j;
                if ("ESPECIAL".equalsIgnoreCase(tipo)) {
                    int puntos = extra2 != null ? Integer.parseInt(extra2) : 500;
                    j = new JuegoEdicionEspecial(codigo, titulo, genero, precio, desc, img, vid, jugable, extra1, puntos);
                } else {
                    boolean mando = extra2 == null || Boolean.parseBoolean(extra2);
                    j = new JuegoEstandar(codigo, titulo, genero, precio, desc, img, vid, jugable,
                            extra1 != null ? extra1 : "PC Windows", mando);
                }

                j.setFechaCompra(rs.getString("fecha_compra"));
                j.setEstado(rs.getString("estado"));
                lista.add(j);
            }
        } catch (SQLException e) {
            System.err.println("Error al leer biblioteca: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(Juego juego) {
        String sql = "UPDATE biblioteca SET titulo = ?, genero = ?, precio = ?, descripcion = ? WHERE codigo = ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, juego.getTitulo());
            pstmt.setString(2, juego.getGenero());
            pstmt.setInt(3, juego.getPrecio());
            pstmt.setString(4, juego.getDescripcion());
            pstmt.setString(5, juego.getCodigo());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar juego: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizarEstado(String codigo, String nuevoEstado) {
        String sql = "UPDATE biblioteca SET estado = ? WHERE codigo = ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado);
            pstmt.setString(2, codigo);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar estado: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM biblioteca WHERE codigo = ?";
        try (Connection conn = ConexionDB.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, codigo);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar juego: " + e.getMessage());
            return false;
        }
    }
}