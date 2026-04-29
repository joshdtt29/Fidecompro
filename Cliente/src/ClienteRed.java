import java.io.*;
import java.net.*;

public class ClienteRed {

    private static final String HOST = "localhost";
    private static final int PUERTO = 5050;

    // Envia un objeto Peticion al servidor y devuelve la respuesta
    public static Peticion enviar(Peticion peticion) {
        try {
            Socket socket = new Socket(HOST, PUERTO);
            ObjectOutputStream salida = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());

            salida.writeObject(peticion);
            salida.flush();

            Peticion respuesta = (Peticion) entrada.readObject();

            entrada.close();
            salida.close();
            socket.close();

            return respuesta;

        } catch (ConnectException e) {
            Peticion error = new Peticion(peticion.getTipo());
            error.setRespuesta("ERROR");
            error.setMensaje("No se pudo conectar al servidor.\nAsegurese de que este iniciado.");
            return error;
        } catch (IOException | ClassNotFoundException e) {
            Peticion error = new Peticion(peticion.getTipo());
            error.setRespuesta("ERROR");
            error.setMensaje("Error de comunicacion: " + e.getMessage());
            return error;
        }
    }
}
