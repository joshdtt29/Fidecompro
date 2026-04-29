import java.io.Serializable;

public class DetalleFactura implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idDetalle;
    private Producto producto;
    private int cantidad;
    private double precioUnitario;

    public DetalleFactura() {}

    public DetalleFactura(int idDetalle, Producto producto, int cantidad) {
        this.idDetalle = idDetalle;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio();
    }

    public int getIdDetalle() { return idDetalle; }
    public void setIdDetalle(int idDetalle) { this.idDetalle = idDetalle; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double calcularSubtotalLinea() {
        return cantidad * precioUnitario;
    }

    public String obtenerDescripcion() {
        return producto.getNombre();
    }
}
