package cl.duoc.estim.dao;

import cl.duoc.estim.model.Juego;
import java.util.List;

public interface JuegoDAO {
    boolean guardar(Juego juego);
    List<Juego> listarTodos();
    boolean actualizar(Juego juego);
    boolean actualizarEstado(String codigo, String nuevoEstado);
    boolean eliminar(String codigo);
}