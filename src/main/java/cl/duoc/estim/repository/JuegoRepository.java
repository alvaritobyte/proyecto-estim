package cl.duoc.estim.repository;

import cl.duoc.estim.dao.JuegoDAO;
import cl.duoc.estim.dao.JuegoDAOImpl;
import cl.duoc.estim.model.Juego;
import java.util.List;

public class JuegoRepository {

    private final JuegoDAO juegoDAO;

    public JuegoRepository() {
        this.juegoDAO = new JuegoDAOImpl();
    }

    public boolean guardarEnBiblioteca(Juego juego) {
        if (juego == null) return false;
        juego.setEstado("COMPRADO");
        return juegoDAO.guardar(juego);
    }

    public List<Juego> listarBiblioteca() {
        return juegoDAO.listarTodos();
    }

    public boolean editarJuego(Juego juego) {
        if (juego == null || !juego.esEditableOEliminable()) return false;
        return juegoDAO.actualizar(juego);
    }

    public boolean avanzarEstadoJuego(Juego juego) {
        if (juego == null || !juego.avanzarEstado()) return false;
        return juegoDAO.actualizarEstado(juego.getCodigo(), juego.getEstado());
    }

    public boolean eliminarDeBiblioteca(Juego juego) {
        if (juego == null || !juego.esEditableOEliminable()) return false;
        return juegoDAO.eliminar(juego.getCodigo());
    }
}