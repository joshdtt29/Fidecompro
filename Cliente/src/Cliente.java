import java.io.Serializable;

public class Cliente extends Persona implements Comparable<Cliente>, Serializable {

    private static final long serialVersionUID = 1L;

    private int idCliente;
    private String apellidos;
    private String cedula;
    private String telefono;
    private String direccion;

    public Cliente() { super(); }

    public Cliente(int idCliente, String nombre, String apellidos, String cedula,
                   String telefono, String correo, String direccion) {
        super(nombre, correo);
        this.idCliente = idCliente;
        this.apellidos = apellidos;
        this.cedula = cedula;
        this.telefono = telefono;
        this.direccion = direccion;
    }

    public int getIdCliente() { return idCliente; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCedula() { return cedula; }
    public void setCedula(String cedula) { this.cedula = cedula; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getNombreCompleto() {
        return nombre + " " + apellidos;
    }

    @Override
    public String obtenerDetalle() {
        return "Cliente: " + getNombreCompleto() + " | Cedula: " + cedula;
    }

    @Override
    public int compareTo(Cliente otro) {
        return this.nombre.compareToIgnoreCase(otro.nombre);
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " - " + cedula;
    }
}
