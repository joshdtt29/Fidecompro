import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class VentanaMenuPrincipal extends JFrame {

    private Usuario usuarioActual;

    public VentanaMenuPrincipal(Usuario usuario) {
        this.usuarioActual = usuario;

        setTitle("Fidecompro - Menu Principal");
        setSize(550, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(44, 62, 80));

        JLabel lblBienvenido = new JLabel("Bienvenido, " + usuario.getNombre());
        lblBienvenido.setBounds(20, 15, 350, 25);
        lblBienvenido.setForeground(Color.WHITE);
        lblBienvenido.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(lblBienvenido);

        JButton btnCerrar = new JButton("Cerrar Sesion");
        btnCerrar.setBounds(390, 12, 130, 30);
        btnCerrar.setBackground(new Color(231, 76, 60));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        panel.add(btnCerrar);

        JLabel lblMenu = new JLabel("Seleccione una opcion:");
        lblMenu.setBounds(20, 55, 300, 25);
        lblMenu.setForeground(new Color(189, 195, 199));
        panel.add(lblMenu);

        JButton btnClientes = boton("Gestion de Clientes", "Registrar, buscar, editar", 90);
        panel.add(btnClientes);
        JButton btnProductos = boton("Gestion de Productos", "Registrar, inventario", 165);
        panel.add(btnProductos);
        JButton btnFacturacion = boton("Facturacion", "Crear y generar facturas", 240);
        panel.add(btnFacturacion);
        JButton btnReportes = boton("Reportes", "Consultar facturas generadas", 315);
        panel.add(btnReportes);

        add(panel);

        btnClientes.addActionListener(e -> new VentanaClientes().setVisible(true));
        btnProductos.addActionListener(e -> new VentanaProductos().setVisible(true));
        btnFacturacion.addActionListener(e -> new VentanaFacturacion(usuarioActual).setVisible(true));
        btnReportes.addActionListener(e -> mostrarReportes());
        btnCerrar.addActionListener(e -> {
            new VentanaLogin().setVisible(true);
            dispose();
        });
    }

    private JButton boton(String titulo, String sub, int y) {
        JButton btn = new JButton("<html><b>" + titulo + "</b><br><small>" + sub + "</small></html>");
        btn.setBounds(30, y, 490, 60);
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        return btn;
    }

    @SuppressWarnings("unchecked")
    private void mostrarReportes() {
        Peticion resp = ClienteRed.enviar(new Peticion("LISTAR_FACTURAS"));
        if (!resp.esExitoso()) {
            JOptionPane.showMessageDialog(this, resp.getMensaje(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        ArrayList<Factura> facturas = (ArrayList<Factura>) resp.getResultado();
        if (facturas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay facturas registradas.", "Reportes", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("=== FACTURAS GENERADAS ===\n\n");
        for (Factura f : facturas) {
            sb.append(f.getNumeroFactura()).append(" | ");
            sb.append(f.getFechaFormateada()).append(" | ");
            sb.append(f.getCliente().getNombreCompleto()).append(" | ");
            sb.append("Total: $").append(String.format("%.2f", f.calcularTotal())).append("\n");
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(500, 300));
        JOptionPane.showMessageDialog(this, scroll, "Reportes de Facturas", JOptionPane.PLAIN_MESSAGE);
    }
}
