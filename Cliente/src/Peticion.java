import java.io.Serializable;

// Objeto que viaja del cliente al servidor (y respuesta)
public class Peticion implements Serializable {

    private static final long serialVersionUID = 1L;

    private String tipo;      // LOGIN, CREAR_CLIENTE, LISTAR_CLIENTES, etc.
    private Object datos;     // datos que se envian (puede ser cualquier objeto)
    private String respuesta; // "OK" o "ERROR"
    private String mensaje;   // mensaje descriptivo
    private Object resultado; // resultado de la operacion (para listados, etc.)

    public Peticion() {}

    public Peticion(String tipo) {
        this.tipo = tipo;
    }

    public Peticion(String tipo, Object datos) {
        this.tipo = tipo;
        this.datos = datos;
    }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Object getDatos() { return datos; }
    public void setDatos(Object datos) { this.datos = datos; }
    public String getRespuesta() { return respuesta; }
    public void setRespuesta(String respuesta) { this.respuesta = respuesta; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public Object getResultado() { return resultado; }
    public void setResultado(Object resultado) { this.resultado = resultado; }

    public boolean esExitoso() {
        return "OK".equals(respuesta);
    }
}
