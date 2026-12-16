package cl.duoc.estim.model;
//Modelo (Juego): Es la plantilla o molde de datos que viaja entre todas las capas anteriores.
public class Juego {
    private String titulo;
    private String genero;
    private int precio;
    private String descripcion;
    private String archivoImagen;
    private String archivoVideo;
    private boolean jugable;
    private String fechaCompra;

    public Juego(String titulo, String genero, int precio, String descripcion,
                 String archivoImagen, String archivoVideo, boolean jugable) {
        this.titulo = titulo;
        this.genero = genero;
        this.precio = precio;
        this.descripcion = descripcion;
        this.archivoImagen = archivoImagen;
        this.archivoVideo = archivoVideo;
        this.jugable = jugable;
    }

    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public int getPrecio() { return precio; }
    public String getDescripcion() { return descripcion; }
    public String getArchivoImagen() { return archivoImagen; }
    public String getArchivoVideo() { return archivoVideo; }
    public boolean isJugable() { return jugable; }

    public String getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(String fechaCompra) { this.fechaCompra = fechaCompra; }

    public String getPrecioFormateado() {
        return precio == 0 ? "Gratis" : String.format("$%,d CLP", precio).replace(',', '.');
    }

    @Override
    public String toString() {
        return titulo;
    }
}