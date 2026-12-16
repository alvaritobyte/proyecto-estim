package cl.duoc.estim.model;

public abstract class Juego implements Vendible {
    private String codigo;
    private String titulo;
    private String genero;
    private int precio;
    private String descripcion;
    private String archivoImagen;
    private String archivoVideo;
    private boolean jugable;
    private String fechaCompra;
    private String estado;

    public Juego(String codigo, String titulo, String genero, int precio, String descripcion,
                 String archivoImagen, String archivoVideo, boolean jugable) {
        if (codigo == null || !codigo.matches("^EST-\\d{3}$")) {
            throw new IllegalArgumentException("El código debe tener el formato EST-000 (ej: EST-001)");
        }
        this.codigo = codigo;
        this.titulo = titulo;
        this.genero = genero;
        this.precio = precio;
        this.descripcion = descripcion;
        this.archivoImagen = archivoImagen;
        this.archivoVideo = archivoVideo;
        this.jugable = jugable;
        this.estado = "COMPRADO";
    }

    public Juego(String titulo, String genero, int precio, String descripcion,
                 String archivoImagen, String archivoVideo, boolean jugable) {
        this("EST-000", titulo, genero, precio, descripcion, archivoImagen, archivoVideo, jugable);
    }

    @Override
    public abstract int calcularPrecioFinal();

    @Override
    public abstract String getTipoEdicion();

    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public int getPrecio() { return precio; }
    public String getDescripcion() { return descripcion; }
    public String getArchivoImagen() { return archivoImagen; }
    public String getArchivoVideo() { return archivoVideo; }
    public boolean isJugable() { return jugable; }

    public String getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(String fechaCompra) { this.fechaCompra = fechaCompra; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean avanzarEstado() {
        switch (this.estado) {
            case "COMPRADO" -> {
                this.estado = "INSTALADO";
                return true;
            }
            case "INSTALADO" -> {
                this.estado = "COMPLETADO";
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public boolean esEditableOEliminable() {
        return !"COMPLETADO".equals(this.estado);
    }

    public String getPrecioFormateado() {
        int precioFinal = calcularPrecioFinal();
        return precioFinal == 0 ? "Gratis" : String.format("$%,d CLP", precioFinal).replace(',', '.');
    }

    @Override
    public String toString() {
        return titulo;
    }
}