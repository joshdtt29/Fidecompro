import javax.swing.*;
import java.awt.*;

public class VentanaLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;

    public VentanaLogin() {
        setTitle("Fidecompro - Inicio de Sesion");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(44, 62, 80));

        JLabel lblTitulo = new JLabel("FIDECOMPRO");
        lblTitulo.setBounds(100, 20, 250, 35);
        lblTitulo.setForeground(new Color(46, 204, 113));
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 28));
        panel.add(lblTitulo);

        JLabel lblSub = new JLabel("Sistema de Facturacion");
        lblSub.setBounds(115, 55, 200, 20);
        lblSub.setForeground(Color.WHITE);
        lblSub.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(lblSub);

        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setBounds(50, 100, 100, 25);
        lblUsuario.setForeground(Color.WHITE);
        panel.add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setBounds(50, 125, 290, 30);
        panel.add(txtUsuario);

        JLabel lblContrasena = new JLabel("Contrasena:");
        lblContrasena.setBounds(50, 165, 100, 25);
        lblContrasena.setForeground(Color.WHITE);
        panel.add(lblContrasena);

        txtContrasena = new JPasswordField();
        txtContrasena.setBounds(50, 190, 290, 30);
        panel.add(txtContrasena);

        JButton btnLogin = new JButton("Iniciar Sesion");
        btnLogin.setBounds(50, 240, 290, 35);
        btnLogin.setBackground(new Color(46, 204, 113));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setFocusPainted(false);
        panel.add(btnLogin);

        add(panel);

        btnLogin.addActionListener(e -> intentarLogin());
        txtContrasena.addActionListener(e -> btnLogin.doClick());
    }

    private void intentarLogin() {
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword()).trim();

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese usuario y contrasena.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Enviar peticion de login al servidor
        Peticion p = new Peticion("LOGIN", new String[]{usuario, contrasena});
        Peticion resp = ClienteRed.enviar(p);

        if (resp.esExitoso()) {
            Usuario u = (Usuario) resp.getResultado();
            new VentanaMenuPrincipal(u).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, resp.getMensaje(), "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
        }
    }
}
