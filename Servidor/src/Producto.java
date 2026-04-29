import java.io.Serializable;

public class Producto implements Comparable<Producto>, Serializable {

    private static final long serialVersionUID = 1L;

    private int idProducto;
    private String nombre;
    private String descripcion;
    private double precio;
    private String tipoProducto;
    private int cantidadStock;
    private String codigoBarras;

    public Producto() {}

    public Producto(int idProducto, String nombre, String descripcion, double precio,
                    String tipoProducto, int cantidadStock, String codigoBarras) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.tipoProducto = tipoProducto;
        this.cantidadStock = cantidadStock;
        this.codigoBarras = codigoBarras;
    }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }
    public String getTipoProducto() { return tipoProducto; }
    public void setTipoProducto(String tipoProducto) { this.tipoProducto = tipoProducto; }
    public int getCantidadStock() { return cantidadStock; }
    public void setCantidadStock(int cantidadStock) { this.cantidadStock = cantidadStock; }
    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public void actualizarStock(int cantidad) {
        this.cantidadStock += cantidad;
    }

    @Override
    public int compareTo(Producto otro) {
        return this.nombre.compareToIgnoreCase(otro.nombre);
    }

    @Override
    public String toString() {
        return nombre + " ($" + String.format("%.2f", precio) + ")";
    }
}
