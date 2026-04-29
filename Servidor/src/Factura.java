import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class Factura implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final double PORCENTAJE_IVA = 0.13;

    private int idFactura;
    private Date fechaEmision;
    private Cliente cliente;
    private ArrayList<DetalleFactura> listaDetalles;
    private String usuarioCreador;

    public Factura() {
        this.listaDetalles = new ArrayList<>();
        this.fechaEmision = new Date();
    }

    public Factura(int idFactura, Cliente cliente, String usuarioCreador) {
        this.idFactura = idFactura;
        this.cliente = cliente;
        this.usuarioCreador = usuarioCreador;
        this.listaDetalles = new ArrayList<>();
        this.fechaEmision = new Date();
    }

    public int getIdFactura() { return idFactura; }
    public void setIdFactura(int idFactura) { this.idFactura = idFactura; }
    public Date getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(Date fechaEmision) { this.fechaEmision = fechaEmision; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public ArrayList<DetalleFactura> getListaDetalles() { return listaDetalles; }
    public void setListaDetalles(ArrayList<DetalleFactura> listaDetalles) { this.listaDetalles = listaDetalles; }
    public String getUsuarioCreador() { return usuarioCreador; }
    public void setUsuarioCreador(String usuarioCreador) { this.usuarioCreador = usuarioCreador; }

    public void agregarDetalle(DetalleFactura detalle) {
        listaDetalles.add(detalle);
    }

    public double calcularSubtotal() {
        double subtotal = 0;
        for (DetalleFactura d : listaDetalles) subtotal += d.calcularSubtotalLinea();
        return subtotal;
    }

    public double calcularImpuesto() {
        return calcularSubtotal() * PORCENTAJE_IVA;
    }

    public double calcularTotal() {
        return calcularSubtotal() + calcularImpuesto();
    }

    public String getNumeroFactura() {
        return String.format("FAC-2026-%04d", idFactura);
    }

    public String getFechaFormateada() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        return sdf.format(fechaEmision);
    }

    public String generarFacturaFisica() {
        StringBuilder sb = new StringBuilder();
        sb.append("==============================================\n");
        sb.append("              FIDECOMPRO\n");
        sb.append("         Cadena de Venta al por Mayor\n");
        sb.append("==============================================\n");
        sb.append("Factura No: ").append(getNumeroFactura()).append("\n");
        sb.append("Fecha: ").append(getFechaFormateada()).append("\n");
        sb.append("----------------------------------------------\n");
        sb.append("Cliente: ").append(cliente.getNombreCompleto()).append("\n");
        sb.append("Cedula: ").append(cliente.getCedula()).append("\n");
        sb.append("----------------------------------------------\n");
        sb.append(String.format("%-20s %5s %10s %10s\n", "Descripcion", "Cant.", "P.Unit.", "Total"));
        sb.append("----------------------------------------------\n");
        for (DetalleFactura d : listaDetalles) {
            sb.append(String.format("%-20s %5d %10.2f %10.2f\n",
                d.obtenerDescripcion(), d.getCantidad(), d.getPrecioUnitario(), d.calcularSubtotalLinea()));
        }
        sb.append("----------------------------------------------\n");
        sb.append(String.format("%37s %10.2f\n", "Subtotal:", calcularSubtotal()));
        sb.append(String.format("%37s %10.2f\n", "IVA (13%):", calcularImpuesto()));
        sb.append(String.format("%37s %10.2f\n", "TOTAL:", calcularTotal()));
        sb.append("==============================================\n");
        sb.append("         Gracias por su compra!\n");
        sb.append("==============================================\n");
        return sb.toString();
    }
}
