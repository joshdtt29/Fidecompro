import java.io.Serializable;

// Clase abstracta base - HERENCIA
public abstract class Persona implements Serializable {

    private static final long serialVersionUID = 1L;

    protected String nombre;
    protected String correo;

    public Persona() {
        this.nombre = "";
        this.correo = "";
    }

    public Persona(String nombre, String correo) {
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    // POLIMORFISMO - cada hija implementa este metodo distinto
    public abstract String obtenerDetalle();

    @Override
    public String toString() {
        return nombre;
    }
}
