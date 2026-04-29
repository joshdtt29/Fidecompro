import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class VentanaFacturacion extends JFrame {

    private Usuario usuarioActual;
    private JComboBox<Cliente> comboClientes;
    private JComboBox<Producto> comboProductos;
    private JTextField txtCantidad;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lblSubtotal, lblImpuesto, lblTotal;
    private ArrayList<DetalleFactura> detallesTemp;
    private int contador = 1;

    public VentanaFacturacion(Usuario usuario) {
        this.usuarioActual = usuario;
        this.detallesTemp = new ArrayList<>();

        setTitle("Fidecompro - Crear Factura");
        setSize(700, 550);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(236, 240, 241));

        JLabel lblTitulo = new JLabel("Nueva Factura");
        lblTitulo.setBounds(20, 10, 300, 30);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(lblTitulo);

        JLabel lblCliente = new JLabel("Cliente:");
        lblCliente.setBounds(20, 50, 60, 25);
        panel.add(lblCliente);

        comboClientes = new JComboBox<>();
        comboClientes.setBounds(80, 50, 300, 25);
        panel.add(comboClientes);
        cargarClientes();

        JLabel lblProducto = new JLabel("Producto:");
        lblProducto.setBounds(20, 90, 70, 25);
        panel.add(lblProducto);

        comboProductos = new JComboBox<>();
        comboProductos.setBounds(90, 90, 250, 25);
        panel.add(comboProductos);
        cargarProductos();

        JLabel lblCantidad = new JLabel("Cant:");
        lblCantidad.setBounds(350, 90, 40, 25);
        panel.add(lblCantidad);

        txtCantidad = new JTextField("1");
        txtCantidad.setBounds(390, 90, 50, 25);
        panel.add(txtCantidad);

        JButton btnAgregar = new JButton("Agregar");
        btnAgregar.setBounds(450, 90, 90, 25);
        btnAgregar.setBackground(new Color(46, 204, 113));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.setFocusPainted(false);
        panel.add(btnAgregar);

        JButton btnQuitar = new JButton("Quitar");
        btnQuitar.setBounds(550, 90, 90, 25);
        btnQuitar.setBackground(new Color(231, 76, 60));
        btnQuitar.setForeground(Color.WHITE);
        btnQuitar.setFocusPainted(false);
        panel.add(btnQuitar);

        String[] cols = {"Producto", "Cantidad", "P. Unitario", "Subtotal"};
        modelo = new DefaultTableModel(cols, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(20, 130, 650, 250);
        panel.add(scroll);

        lblSubtotal = new JLabel("Subtotal: $0.00"); lblSubtotal.setBounds(450, 390, 200, 25);
        lblSubtotal.setFont(new Font("Arial", Font.PLAIN, 14)); panel.add(lblSubtotal);

        lblImpuesto = new JLabel("IVA (13%): $0.00"); lblImpuesto.setBounds(450, 415, 200, 25);
        lblImpuesto.setFont(new Font("Arial", Font.PLAIN, 14)); panel.add(lblImpuesto);

        lblTotal = new JLabel("TOTAL: $0.00"); lblTotal.setBounds(450, 440, 200, 25);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16)); panel.add(lblTotal);

        JButton btnConfirmar = new JButton("Confirmar Factura");
        btnConfirmar.setBounds(20, 470, 160, 35);
        btnConfirmar.setBackground(new Color(46, 204, 113));
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setFont(new Font("Arial", Font.BOLD, 13));
        btnConfirmar.setFocusPainted(false);
        panel.add(btnConfirmar);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(190, 470, 120, 35);
        btnCancelar.setBackground(new Color(149, 165, 166));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        panel.add(btnCancelar);

        add(panel);

        btnAgregar.addActionListener(e -> agregarProducto());
        btnQuitar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0) { detallesTemp.remove(fila); actualizarTabla(); }
        });
        btnConfirmar.addActionListener(e -> confirmar());
        btnCancelar.addActionListener(e -> dispose());
    }

    @SuppressWarnings("unchecked")
    private void cargarClientes() {
        Peticion resp = ClienteRed.enviar(new Peticion("LISTAR_CLIENTES"));
        if (resp.esExitoso()) {
            for (Cliente c : (ArrayList<Cliente>) resp.getResultado()) {
                comboClientes.addItem(c);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void cargarProductos() {
        Peticion resp = ClienteRed.enviar(new Peticion("LISTAR_PRODUCTOS"));
        if (resp.esExitoso()) {
            for (Producto p : (ArrayList<Producto>) resp.getResultado()) {
                comboProductos.addItem(p);
            }
        }
    }

    private void agregarProducto() {
        if (comboProductos.getSelectedItem() == null) { JOptionPane.showMessageDialog(this, "Seleccione un producto."); return; }
        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) { JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a cero."); return; }
            Producto producto = (Producto) comboProductos.getSelectedItem();
            if (cantidad > producto.getCantidadStock()) {
                JOptionPane.showMessageDialog(this, "Stock insuficiente. Disponible: " + producto.getCantidadStock(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            detallesTemp.add(new DetalleFactura(contador++, producto, cantidad));
            actualizarTabla();
            txtCantidad.setText("1");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad valida.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void confirmar() {
        if (comboClientes.getSelectedItem() == null) { JOptionPane.showMessageDialog(this, "Seleccione un cliente."); return; }
        if (detallesTemp.isEmpty()) { JOptionPane.showMessageDialog(this, "Agregue al menos un producto."); return; }

        Cliente c = (Cliente) comboClientes.getSelectedItem();
        Factura f = new Factura(0, c, usuarioActual.getNombre());
        for (DetalleFactura d : detallesTemp) f.agregarDetalle(d);

        Peticion resp = ClienteRed.enviar(new Peticion("CREAR_FACTURA", f));

        if (resp.esExitoso()) {
            Factura facturaCreada = (Factura) resp.getResultado();
            String texto = facturaCreada.generarFacturaFisica();

            // Guardar TXT
            try {
                String nombre = facturaCreada.getNumeroFactura() + ".txt";
                FileWriter fw = new FileWriter(nombre);
                fw.write(texto); fw.close();

                // Mostrar
                JTextArea area = new JTextArea(texto);
                area.setEditable(false);
                area.setFont(new Font("Monospaced", Font.PLAIN, 12));
                JScrollPane sc = new JScrollPane(area);
                sc.setPreferredSize(new Dimension(450, 400));

                JOptionPane.showMessageDialog(this, sc, "Factura: " + facturaCreada.getNumeroFactura(), JOptionPane.PLAIN_MESSAGE);
                JOptionPane.showMessageDialog(this, "Factura guardada como: " + nombre);
                dispose();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al guardar archivo: " + ex.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, resp.getMensaje(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTabla() {
        modelo.setRowCount(0);
        double subtotal = 0;
        for (DetalleFactura d : detallesTemp) {
            modelo.addRow(new Object[]{
                d.obtenerDescripcion(), d.getCantidad(),
                String.format("%.2f", d.getPrecioUnitario()), String.format("%.2f", d.calcularSubtotalLinea())
            });
            subtotal += d.calcularSubtotalLinea();
        }
        double impuesto = subtotal * 0.13;
        lblSubtotal.setText("Subtotal: $" + String.format("%.2f", subtotal));
        lblImpuesto.setText("IVA (13%): $" + String.format("%.2f", impuesto));
        lblTotal.setText("TOTAL: $" + String.format("%.2f", subtotal + impuesto));
    }
}
