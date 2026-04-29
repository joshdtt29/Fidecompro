import java.io.*;
import java.net.*;
import java.util.ArrayList;

// Hilo del servidor que atiende a cada cliente conectado - MULTIHILOS
public class HiloCliente extends Thread {

    private Socket socketCliente;
    private VentanaServidor ventanaServidor;
    private ControladorBD bd;

    public HiloCliente(Socket socket, VentanaServidor ventana, ControladorBD bd) {
        this.socketCliente = socket;
        this.ventanaServidor = ventana;
        this.bd = bd;
    }

    @Override
    public void run() {
        try {
            ObjectInputStream entrada = new ObjectInputStream(socketCliente.getInputStream());
            ObjectOutputStream salida = new ObjectOutputStream(socketCliente.getOutputStream());

            // Leer la peticion del cliente
            Peticion peticion = (Peticion) entrada.readObject();
            ventanaServidor.agregarLog("Peticion recibida: " + peticion.getTipo());

            // Procesar segun el tipo
            Peticion respuesta = procesarPeticion(peticion);

            // Enviar respuesta
            salida.writeObject(respuesta);
            salida.flush();

            entrada.close();
            salida.close();
            socketCliente.close();

        } catch (IOException | ClassNotFoundException e) {
            ventanaServidor.agregarLog("Error con cliente: " + e.getMessage());
        }
    }

    private Peticion procesarPeticion(Peticion p) {
        Peticion resp = new Peticion(p.getTipo());

        try {
            switch (p.getTipo()) {
                case "LOGIN": {
                    String[] datos = (String[]) p.getDatos();
                    Usuario u = bd.validarLogin(datos[0], datos[1]);
                    if (u != null) {
                        resp.setRespuesta("OK"); resp.setResultado(u);
                        ventanaServidor.agregarLog("Login exitoso: " + u.getNombre());
                    } else {
                        resp.setRespuesta("ERROR"); resp.setMensaje("Usuario o contrasena incorrectos");
                    }
                    break;
                }
                case "REGISTRAR_CLIENTE": {
                    bd.registrarCliente((Cliente) p.getDatos());
                    resp.setRespuesta("OK"); resp.setMensaje("Cliente registrado correctamente");
                    ventanaServidor.agregarLog("Cliente registrado");
                    break;
                }
                case "LISTAR_CLIENTES": {
                    resp.setRespuesta("OK"); resp.setResultado(bd.listarClientes());
                    break;
                }
                case "MODIFICAR_CLIENTE": {
                    bd.modificarCliente((Cliente) p.getDatos());
                    resp.setRespuesta("OK"); resp.setMensaje("Cliente modificado correctamente");
                    break;
                }
                case "ELIMINAR_CLIENTE": {
                    bd.eliminarCliente((Integer) p.getDatos());
                    resp.setRespuesta("OK"); resp.setMensaje("Cliente eliminado");
                    break;
                }
                case "REGISTRAR_PRODUCTO": {
                    bd.registrarProducto((Producto) p.getDatos());
                    resp.setRespuesta("OK"); resp.setMensaje("Producto registrado correctamente");
                    ventanaServidor.agregarLog("Producto registrado");
                    break;
                }
                case "LISTAR_PRODUCTOS": {
                    resp.setRespuesta("OK"); resp.setResultado(bd.listarProductos());
                    break;
                }
                case "MODIFICAR_PRODUCTO": {
                    bd.modificarProducto((Producto) p.getDatos());
                    resp.setRespuesta("OK"); resp.setMensaje("Producto modificado correctamente");
                    break;
                }
                case "CREAR_FACTURA": {
                    Factura f = bd.crearFactura((Factura) p.getDatos());
                    resp.setRespuesta("OK"); resp.setResultado(f);
                    resp.setMensaje("Factura creada exitosamente");
                    ventanaServidor.agregarLog("Factura creada: " + f.getNumeroFactura());
                    break;
                }
                case "LISTAR_FACTURAS": {
                    resp.setRespuesta("OK"); resp.setResultado(bd.listarFacturas());
                    break;
                }
                default:
                    resp.setRespuesta("ERROR"); resp.setMensaje("Tipo de peticion no reconocido");
            }
        } catch (DatosDuplicadosException e) {
            resp.setRespuesta("ERROR"); resp.setMensaje(e.getMessage());
        } catch (StockInsuficienteException e) {
            resp.setRespuesta("ERROR"); resp.setMensaje(e.getMessage());
        } catch (Exception e) {
            resp.setRespuesta("ERROR"); resp.setMensaje("Error: " + e.getMessage());
        }

        return resp;
    }
}
