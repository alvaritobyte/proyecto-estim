package cl.duoc.estim.model;

import java.util.ArrayList;
import java.util.List;

public class Usuario {
    private String nombreUsuario;
    private int nivel;
    private List<Juego> biblioteca;

    public Usuario(String nombreUsuario, int nivel) {
        this.nombreUsuario = nombreUsuario;
        this.nivel = nivel;
        this.biblioteca = new ArrayList<>();
    }

    public void agregarJuego(Juego juego) {
        if (juego != null) {
            juego.setEstado("COMPRADO");
            biblioteca.add(juego);
        }
    }

    public int calcularTotalInvertido() {
        return biblioteca.stream().mapToInt(Juego::calcularPrecioFinal).sum();
    }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public int getNivel() { return nivel; }
    public List<Juego> getBiblioteca() { return biblioteca; }
}