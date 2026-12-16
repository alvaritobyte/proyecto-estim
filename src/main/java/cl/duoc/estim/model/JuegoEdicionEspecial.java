package cl.duoc.estim.model;

public class JuegoEdicionEspecial extends Juego {
    private String contenidoExtra;
    private int bonoPuntos;

    public JuegoEdicionEspecial(String codigo, String titulo, String genero, int precio, String descripcion,
                                String archivoImagen, String archivoVideo, boolean jugable,
                                String contenidoExtra, int bonoPuntos) {
        super(codigo, titulo, genero, precio, descripcion, archivoImagen, archivoVideo, jugable);
        this.contenidoExtra = contenidoExtra;
        this.bonoPuntos = bonoPuntos;
    }

    public JuegoEdicionEspecial(String codigo, String titulo, String genero, int precio, String descripcion,
                                String archivoImagen, String archivoVideo, boolean jugable,
                                String contenidoExtra) {
        this(codigo, titulo, genero, precio, descripcion, archivoImagen, archivoVideo, jugable, contenidoExtra, 500);
    }

    public String getContenidoExtra() { return contenidoExtra; }
    public void setContenidoExtra(String contenidoExtra) { this.contenidoExtra = contenidoExtra; }

    public int getBonoPuntos() { return bonoPuntos; }
    public void setBonoPuntos(int bonoPuntos) { this.bonoPuntos = bonoPuntos; }

    @Override
    public int calcularPrecioFinal() {
        if (getPrecio() == 0) return 0;
        return (int) Math.round(getPrecio() * 1.20);
    }

    @Override
    public String getTipoEdicion() {
        return "Edición Especial (" + contenidoExtra + " | +" + bonoPuntos + " pts)";
    }
}