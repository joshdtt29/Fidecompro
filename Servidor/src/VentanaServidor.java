import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.net.*;

public class VentanaServidor extends JFrame {

    private JTextArea areaLog;
    private JButton btnIniciar, btnDetener;
    private ServerSocket serverSocket;
    private boolean activo;
    private ControladorBD bd;

    private final int PUERTO = 5050;

    public VentanaServidor() {
        setTitle("Fidecompro - Servidor");
        setSize(550, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(44, 62, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitulo = new JLabel("FIDECOMPRO - SERVIDOR", SwingConstants.CENTER);
        lblTitulo.setForeground(new Color(46, 204, 113));
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        panel.add(lblTitulo, BorderLayout.NORTH);

        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setBackground(new Color(20, 20, 20));
        areaLog.setForeground(new Color(0, 255, 0));
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        panel.add(new JScrollPane(areaLog), BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        panelBotones.setBackground(new Color(44, 62, 80));

        btnIniciar = new JButton("Iniciar Servidor");
        btnIniciar.setBackground(new Color(46, 204, 113));
        btnIniciar.setForeground(Color.WHITE);
        btnIniciar.setFocusPainted(false);
        panelBotones.add(btnIniciar);

        btnDetener = new JButton("Detener Servidor");
        btnDetener.setBackground(new Color(231, 76, 60));
        btnDetener.setForeground(Color.WHITE);
        btnDetener.setFocusPainted(false);
        btnDetener.setEnabled(false);
        panelBotones.add(btnDetener);

        panel.add(panelBotones, BorderLayout.SOUTH);
        add(panel);

        btnIniciar.addActionListener(e -> iniciar());
        btnDetener.addActionListener(e -> detener());
    }

    private void iniciar() {
        agregarLog("Inicializando base de datos Derby...");
        bd = new ControladorBD();
        agregarLog("Base de datos lista.");

        activo = true;
        btnIniciar.setEnabled(false);
        btnDetener.setEnabled(true);

        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PUERTO);
                agregarLog("Servidor escuchando en puerto " + PUERTO);

                while (activo) {
                    try {
                        Socket cliente = serverSocket.accept();
                        agregarLog("Cliente conectado: " + cliente.getInetAddress());
                        new HiloCliente(cliente, this, bd).start();
                    } catch (SocketException e) {
                        if (activo) agregarLog("Error: " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                agregarLog("Error: " + e.getMessage());
            }
        }).start();
    }

    private void detener() {
        activo = false;
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException e) {}
        btnIniciar.setEnabled(true);
        btnDetener.setEnabled(false);
        agregarLog("Servidor detenido.");
    }

    public void agregarLog(String mensaje) {
        SwingUtilities.invokeLater(() -> {
            areaLog.append("[LOG] " + mensaje + "\n");
            areaLog.setCaretPosition(areaLog.getDocument().getLength());
        });
    }
}
