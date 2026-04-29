import java.io.Serializable;

public class Usuario extends Persona implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idUsuario;
    private String nombreUsuario;
    private String contrasena;
    private String rol;

    public Usuario() { super(); }

    public Usuario(int idUsuario, String nombreCompleto, String correo,
                   String nombreUsuario, String contrasena, String rol) {
        super(nombreCompleto, correo);
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    @Override
    public String obtenerDetalle() {
        return "Usuario: " + nombreUsuario + " | Nombre: " + nombre + " | Rol: " + rol;
    }

    @Override
    public String toString() { return nombre + " (" + rol + ")"; }
}
