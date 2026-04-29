import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class VentanaProductos extends JFrame {

    private JTextField txtNombre, txtDescripcion, txtPrecio, txtTipo, txtStock, txtCodigo;
    private JTable tabla;
    private DefaultTableModel modelo;
    private ArrayList<Producto> productosActuales;

    public VentanaProductos() {
        setTitle("Fidecompro - Gestion de Productos");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(236, 240, 241));

        JLabel lblTitulo = new JLabel("Gestion de Productos e Inventario");
        lblTitulo.setBounds(20, 10, 400, 30);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(lblTitulo);

        int x = 20, y = 50;
        panel.add(lbl("Nombre:", x, y)); txtNombre = txt(x + 90, y); panel.add(txtNombre); y += 35;
        panel.add(lbl("Descripcion:", x, y)); txtDescripcion = txt(x + 90, y); panel.add(txtDescripcion); y += 35;
        panel.add(lbl("Precio:", x, y)); txtPrecio = txt(x + 90, y); panel.add(txtPrecio); y += 35;
        panel.add(lbl("Tipo:", x, y)); txtTipo = txt(x + 90, y); panel.add(txtTipo); y += 35;
        panel.add(lbl("Stock:", x, y)); txtStock = txt(x + 90, y); panel.add(txtStock); y += 35;
        panel.add(lbl("Cod. Barras:", x, y)); txtCodigo = txt(x + 90, y); panel.add(txtCodigo);

        y += 40;
        JButton btnGuardar = btn("Guardar", 20, y, new Color(46, 204, 113)); panel.add(btnGuardar);
        JButton btnModificar = btn("Modificar", 130, y, new Color(52, 152, 219)); panel.add(btnModificar);
        JButton btnLimpiar = btn("Limpiar", 240, y, new Color(149, 165, 166)); panel.add(btnLimpiar);

        String[] cols = {"Nombre", "Precio", "Tipo", "Stock", "Codigo"};
        modelo = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(400, 50, 375, 400);
        panel.add(scroll);

        add(panel);
        cargarProductos();

        btnGuardar.addActionListener(e -> guardar());
        btnModificar.addActionListener(e -> modificar());
        btnLimpiar.addActionListener(e -> limpiar());

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int fila = tabla.getSelectedRow();
                if (fila >= 0 && fila < productosActuales.size()) {
                    Producto p = productosActuales.get(fila);
                    txtNombre.setText(p.getNombre()); txtDescripcion.setText(p.getDescripcion());
                    txtPrecio.setText(String.valueOf(p.getPrecio())); txtTipo.setText(p.getTipoProducto());
                    txtStock.setText(String.valueOf(p.getCantidadStock())); txtCodigo.setText(p.getCodigoBarras());
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    private void cargarProductos() {
        Peticion resp = ClienteRed.enviar(new Peticion("LISTAR_PRODUCTOS"));
        if (resp.esExitoso()) {
            productosActuales = (ArrayList<Producto>) resp.getResultado();
            modelo.setRowCount(0);
            for (Producto p : productosActuales) {
                String stock = p.getCantidadStock() < 10 ? p.getCantidadStock() + " (BAJO)" : String.valueOf(p.getCantidadStock());
                modelo.addRow(new Object[]{p.getNombre(), String.format("%.2f", p.getPrecio()), p.getTipoProducto(), stock, p.getCodigoBarras()});
            }
        }
    }

    private void guardar() {
        if (txtNombre.getText().trim().isEmpty() || txtCodigo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y codigo son obligatorios."); return;
        }
        try {
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            if (precio <= 0) {
                JOptionPane.showMessageDialog(this, "El precio debe ser mayor a cero."); return;
            }
            Producto p = new Producto(0, txtNombre.getText().trim(), txtDescripcion.getText().trim(),
                precio, txtTipo.getText().trim(), stock, txtCodigo.getText().trim());
            Peticion resp = ClienteRed.enviar(new Peticion("REGISTRAR_PRODUCTO", p));
            if (resp.esExitoso()) {
                JOptionPane.showMessageDialog(this, resp.getMensaje());
                limpiar(); cargarProductos();
            } else { JOptionPane.showMessageDialog(this, resp.getMensaje(), "Error", JOptionPane.ERROR_MESSAGE); }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio y stock deben ser numericos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modificar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto."); return; }
        try {
            Producto p = productosActuales.get(fila);
            p.setNombre(txtNombre.getText().trim()); p.setDescripcion(txtDescripcion.getText().trim());
            p.setPrecio(Double.parseDouble(txtPrecio.getText().trim())); p.setTipoProducto(txtTipo.getText().trim());
            p.setCantidadStock(Integer.parseInt(txtStock.getText().trim()));
            Peticion resp = ClienteRed.enviar(new Peticion("MODIFICAR_PRODUCTO", p));
            if (resp.esExitoso()) {
                JOptionPane.showMessageDialog(this, resp.getMensaje()); cargarProductos();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Precio y stock deben ser numericos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        txtNombre.setText(""); txtDescripcion.setText(""); txtPrecio.setText("");
        txtTipo.setText(""); txtStock.setText(""); txtCodigo.setText("");
        tabla.clearSelection();
    }

    private JLabel lbl(String t, int x, int y) { JLabel l = new JLabel(t); l.setBounds(x, y, 90, 25); return l; }
    private JTextField txt(int x, int y) { JTextField t = new JTextField(); t.setBounds(x, y, 200, 25); return t; }
    private JButton btn(String t, int x, int y, Color c) {
        JButton b = new JButton(t); b.setBounds(x, y, 100, 30); b.setBackground(c); b.setForeground(Color.WHITE); b.setFocusPainted(false); return b;
    }
}
