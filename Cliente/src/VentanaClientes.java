import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class VentanaClientes extends JFrame {

    private JTextField txtNombre, txtApellidos, txtCedula, txtTelefono, txtCorreo, txtDireccion;
    private JTable tabla;
    private DefaultTableModel modelo;
    private ArrayList<Cliente> clientesActuales;

    public VentanaClientes() {
        setTitle("Fidecompro - Gestion de Clientes");
        setSize(750, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(236, 240, 241));

        JLabel lblTitulo = new JLabel("Gestion de Clientes");
        lblTitulo.setBounds(20, 10, 300, 30);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(lblTitulo);

        int x = 20, y = 50;
        panel.add(lbl("Nombre:", x, y)); txtNombre = txt(x + 80, y); panel.add(txtNombre); y += 35;
        panel.add(lbl("Apellidos:", x, y)); txtApellidos = txt(x + 80, y); panel.add(txtApellidos); y += 35;
        panel.add(lbl("Cedula:", x, y)); txtCedula = txt(x + 80, y); panel.add(txtCedula); y += 35;
        panel.add(lbl("Telefono:", x, y)); txtTelefono = txt(x + 80, y); panel.add(txtTelefono); y += 35;
        panel.add(lbl("Correo:", x, y)); txtCorreo = txt(x + 80, y); panel.add(txtCorreo); y += 35;
        panel.add(lbl("Direccion:", x, y)); txtDireccion = txt(x + 80, y); panel.add(txtDireccion);

        y += 40;
        JButton btnGuardar = btn("Guardar", 20, y, new Color(46, 204, 113)); panel.add(btnGuardar);
        JButton btnModificar = btn("Modificar", 130, y, new Color(52, 152, 219)); panel.add(btnModificar);
        JButton btnEliminar = btn("Eliminar", 240, y, new Color(231, 76, 60)); panel.add(btnEliminar);
        JButton btnLimpiar = btn("Limpiar", 350, y, new Color(149, 165, 166)); panel.add(btnLimpiar);

        String[] cols = {"Nombre", "Apellidos", "Cedula", "Telefono", "Correo"};
        modelo = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(480, 50, 245, 445);
        panel.add(scroll);

        add(panel);
        cargarClientes();

        btnGuardar.addActionListener(e -> guardar());
        btnModificar.addActionListener(e -> modificar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int fila = tabla.getSelectedRow();
                if (fila >= 0 && fila < clientesActuales.size()) {
                    Cliente c = clientesActuales.get(fila);
                    txtNombre.setText(c.getNombre()); txtApellidos.setText(c.getApellidos());
                    txtCedula.setText(c.getCedula()); txtTelefono.setText(c.getTelefono());
                    txtCorreo.setText(c.getCorreo()); txtDireccion.setText(c.getDireccion());
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void cargarClientes() {
        Peticion resp = ClienteRed.enviar(new Peticion("LISTAR_CLIENTES"));
        if (resp.esExitoso()) {
            clientesActuales = (ArrayList<Cliente>) resp.getResultado();
            modelo.setRowCount(0);
            for (Cliente c : clientesActuales) {
                modelo.addRow(new Object[]{c.getNombre(), c.getApellidos(), c.getCedula(), c.getTelefono(), c.getCorreo()});
            }
        }
    }

    private void guardar() {
        if (txtNombre.getText().trim().isEmpty() || txtCedula.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y cedula son obligatorios."); return;
        }
        Cliente c = new Cliente(0, txtNombre.getText().trim(), txtApellidos.getText().trim(),
            txtCedula.getText().trim(), txtTelefono.getText().trim(),
            txtCorreo.getText().trim(), txtDireccion.getText().trim());
        Peticion resp = ClienteRed.enviar(new Peticion("REGISTRAR_CLIENTE", c));
        if (resp.esExitoso()) {
            JOptionPane.showMessageDialog(this, resp.getMensaje());
            limpiar(); cargarClientes();
        } else {
            JOptionPane.showMessageDialog(this, resp.getMensaje(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un cliente."); return; }
        Cliente c = clientesActuales.get(fila);
        c.setNombre(txtNombre.getText().trim()); c.setApellidos(txtApellidos.getText().trim());
        c.setTelefono(txtTelefono.getText().trim()); c.setCorreo(txtCorreo.getText().trim());
        c.setDireccion(txtDireccion.getText().trim());
        Peticion resp = ClienteRed.enviar(new Peticion("MODIFICAR_CLIENTE", c));
        if (resp.esExitoso()) {
            JOptionPane.showMessageDialog(this, resp.getMensaje()); cargarClientes();
        } else { JOptionPane.showMessageDialog(this, resp.getMensaje(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un cliente."); return; }
        int conf = JOptionPane.showConfirmDialog(this, "Eliminar este cliente?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;
        Cliente c = clientesActuales.get(fila);
        Peticion resp = ClienteRed.enviar(new Peticion("ELIMINAR_CLIENTE", c.getIdCliente()));
        if (resp.esExitoso()) {
            JOptionPane.showMessageDialog(this, resp.getMensaje());
            limpiar(); cargarClientes();
        }
    }

    private void limpiar() {
        txtNombre.setText(""); txtApellidos.setText(""); txtCedula.setText("");
        txtTelefono.setText(""); txtCorreo.setText(""); txtDireccion.setText("");
        tabla.clearSelection();
    }

    private JLabel lbl(String t, int x, int y) { JLabel l = new JLabel(t); l.setBounds(x, y, 80, 25); return l; }
    private JTextField txt(int x, int y) { JTextField t = new JTextField(); t.setBounds(x, y, 200, 25); return t; }
    private JButton btn(String t, int x, int y, Color c) {
        JButton b = new JButton(t); b.setBounds(x, y, 100, 30); b.setBackground(c); b.setForeground(Color.WHITE); b.setFocusPainted(false); return b;
    }
}
