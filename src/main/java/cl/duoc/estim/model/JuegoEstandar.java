package cl.duoc.estim.model;

public class JuegoEstandar extends Juego {
    private String plataforma;
    private boolean soporteMando;

    public JuegoEstandar(String codigo, String titulo, String genero, int precio, String descripcion,
                         String archivoImagen, String archivoVideo, boolean jugable,
                         String plataforma, boolean soporteMando) {
        super(codigo, titulo, genero, precio, descripcion, archivoImagen, archivoVideo, jugable);
        this.plataforma = plataforma;
        this.soporteMando = soporteMando;
    }

    public JuegoEstandar(String codigo, String titulo, String genero, int precio, String descripcion,
                         String archivoImagen, String archivoVideo, boolean jugable) {
        this(codigo, titulo, genero, precio, descripcion, archivoImagen, archivoVideo, jugable, "PC Windows", true);
    }

    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }

    public boolean isSoporteMando() { return soporteMando; }
    public void setSoporteMando(boolean soporteMando) { this.soporteMando = soporteMando; }

    @Override
    public int calcularPrecioFinal() {
        return getPrecio();
    }

    @Override
    public String getTipoEdicion() {
        return "Estándar (" + plataforma + ")";
    }
}