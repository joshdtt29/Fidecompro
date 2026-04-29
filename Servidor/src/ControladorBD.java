import java.sql.*;
import java.util.ArrayList;

// Controlador de BD usando Java Derby Embedded
// Derby crea automaticamente la BD en la carpeta del proyecto
public class ControladorBD {

    private static final String URL = "jdbc:derby:FidecomproDB;create=true";
    private static final String USUARIO = "app";
    private static final String CONTRASENA = "app";

    public ControladorBD() {
        crearTablas();
        cargarDatosIniciales();
    }

    // Conexion
    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }

    // Crear las tablas si no existen
    private void crearTablas() {
        try {
            Connection con = conectar();
            DatabaseMetaData meta = con.getMetaData();

            // Tabla usuarios
            ResultSet rs = meta.getTables(null, null, "USUARIOS", null);
            if (!rs.next()) {
                Statement st = con.createStatement();
                st.executeUpdate(
                    "CREATE TABLE usuarios (" +
                    "id_usuario INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "nombre VARCHAR(100), " +
                    "correo VARCHAR(100), " +
                    "nombre_usuario VARCHAR(50) UNIQUE, " +
                    "contrasena VARCHAR(50), " +
                    "rol VARCHAR(30))");
                st.close();
            }
            rs.close();

            // Tabla clientes
            rs = meta.getTables(null, null, "CLIENTES", null);
            if (!rs.next()) {
                Statement st = con.createStatement();
                st.executeUpdate(
                    "CREATE TABLE clientes (" +
                    "id_cliente INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "nombre VARCHAR(100), " +
                    "apellidos VARCHAR(100), " +
                    "cedula VARCHAR(20) UNIQUE, " +
                    "telefono VARCHAR(20), " +
                    "correo VARCHAR(100), " +
                    "direccion VARCHAR(200))");
                st.close();
            }
            rs.close();

            // Tabla productos
            rs = meta.getTables(null, null, "PRODUCTOS", null);
            if (!rs.next()) {
                Statement st = con.createStatement();
                st.executeUpdate(
                    "CREATE TABLE productos (" +
                    "id_producto INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "nombre VARCHAR(100), " +
                    "descripcion VARCHAR(200), " +
                    "precio DOUBLE, " +
                    "tipo_producto VARCHAR(50), " +
                    "cantidad_stock INT, " +
                    "codigo_barras VARCHAR(50) UNIQUE)");
                st.close();
            }
            rs.close();

            // Tabla facturas
            rs = meta.getTables(null, null, "FACTURAS", null);
            if (!rs.next()) {
                Statement st = con.createStatement();
                st.executeUpdate(
                    "CREATE TABLE facturas (" +
                    "id_factura INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "fecha_emision TIMESTAMP, " +
                    "id_cliente INT, " +
                    "subtotal DOUBLE, " +
                    "impuesto DOUBLE, " +
                    "total DOUBLE, " +
                    "usuario_creador VARCHAR(100))");
                st.close();
            }
            rs.close();

            // Tabla detalles_factura
            rs = meta.getTables(null, null, "DETALLES_FACTURA", null);
            if (!rs.next()) {
                Statement st = con.createStatement();
                st.executeUpdate(
                    "CREATE TABLE detalles_factura (" +
                    "id_detalle INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY, " +
                    "id_factura INT, " +
                    "id_producto INT, " +
                    "nombre_producto VARCHAR(100), " +
                    "cantidad INT, " +
                    "precio_unitario DOUBLE, " +
                    "subtotal_linea DOUBLE)");
                st.close();
            }
            rs.close();

            con.close();
            System.out.println("Tablas creadas/verificadas correctamente.");

        } catch (SQLException e) {
            System.out.println("Error al crear tablas: " + e.getMessage());
        }
    }

    private void cargarDatosIniciales() {
        try {
            Connection con = conectar();

            // Verificar si hay usuarios
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM usuarios");
            rs.next();
            if (rs.getInt(1) == 0) {
                // Insertar usuarios por defecto
                st.executeUpdate("INSERT INTO usuarios (nombre, correo, nombre_usuario, contrasena, rol) VALUES " +
                    "('Administrador', 'admin@fidecompro.com', 'admin', '1234', 'Administrador')");
                st.executeUpdate("INSERT INTO usuarios (nombre, correo, nombre_usuario, contrasena, rol) VALUES " +
                    "('Cajero General', 'cajero@fidecompro.com', 'cajero', '1234', 'Cajero')");
            }
            rs.close();

            // Verificar productos
            rs = st.executeQuery("SELECT COUNT(*) FROM productos");
            rs.next();
            if (rs.getInt(1) == 0) {
                st.executeUpdate("INSERT INTO productos (nombre, descripcion, precio, tipo_producto, cantidad_stock, codigo_barras) VALUES " +
                    "('Arroz 1kg', 'Arroz blanco grano largo', 1200, 'Granos', 100, '7001001')");
                st.executeUpdate("INSERT INTO productos (nombre, descripcion, precio, tipo_producto, cantidad_stock, codigo_barras) VALUES " +
                    "('Aceite 750ml', 'Aceite vegetal', 2500, 'Aceites', 80, '7001002')");
                st.executeUpdate("INSERT INTO productos (nombre, descripcion, precio, tipo_producto, cantidad_stock, codigo_barras) VALUES " +
                    "('Azucar 1kg', 'Azucar blanca refinada', 950, 'Granos', 120, '7001003')");
                st.executeUpdate("INSERT INTO productos (nombre, descripcion, precio, tipo_producto, cantidad_stock, codigo_barras) VALUES " +
                    "('Leche 1L', 'Leche entera pasteurizada', 1100, 'Lacteos', 60, '7001004')");
                st.executeUpdate("INSERT INTO productos (nombre, descripcion, precio, tipo_producto, cantidad_stock, codigo_barras) VALUES " +
                    "('Frijoles 1kg', 'Frijoles negros', 1400, 'Granos', 90, '7001005')");
                st.executeUpdate("INSERT INTO productos (nombre, descripcion, precio, tipo_producto, cantidad_stock, codigo_barras) VALUES " +
                    "('Cafe 500g', 'Cafe molido puro', 3200, 'Bebidas', 50, '7001006')");
            }
            rs.close();
            st.close();
            con.close();

        } catch (SQLException e) {
            System.out.println("Error al cargar datos iniciales: " + e.getMessage());
        }
    }

    // ===== USUARIOS =====
    public Usuario validarLogin(String usuario, String contrasena) {
        try {
            Connection con = conectar();
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM usuarios WHERE nombre_usuario=? AND contrasena=?");
            ps.setString(1, usuario);
            ps.setString(2, contrasena);
            ResultSet rs = ps.executeQuery();
            Usuario u = null;
            if (rs.next()) {
                u = new Usuario(rs.getInt("id_usuario"), rs.getString("nombre"),
                    rs.getString("correo"), rs.getString("nombre_usuario"),
                    rs.getString("contrasena"), rs.getString("rol"));
            }
            rs.close(); ps.close(); con.close();
            return u;
        } catch (SQLException e) {
            return null;
        }
    }

    // ===== CLIENTES =====
    public void registrarCliente(Cliente c) throws DatosDuplicadosException {
        try {
            Connection con = conectar();
            // Verificar cedula duplicada
            PreparedStatement check = con.prepareStatement("SELECT id_cliente FROM clientes WHERE cedula=?");
            check.setString(1, c.getCedula());
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                rs.close(); check.close(); con.close();
                throw new DatosDuplicadosException("Ya existe un cliente con la cedula: " + c.getCedula());
            }
            rs.close(); check.close();

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO clientes (nombre, apellidos, cedula, telefono, correo, direccion) VALUES (?,?,?,?,?,?)");
            ps.setString(1, c.getNombre()); ps.setString(2, c.getApellidos()); ps.setString(3, c.getCedula());
            ps.setString(4, c.getTelefono()); ps.setString(5, c.getCorreo()); ps.setString(6, c.getDireccion());
            ps.executeUpdate();
            ps.close(); con.close();
        } catch (SQLException e) {
            throw new DatosDuplicadosException("Error: " + e.getMessage());
        }
    }

    public ArrayList<Cliente> listarClientes() {
        ArrayList<Cliente> lista = new ArrayList<>();
        try {
            Connection con = conectar();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM clientes ORDER BY nombre");
            while (rs.next()) {
                lista.add(new Cliente(rs.getInt("id_cliente"), rs.getString("nombre"),
                    rs.getString("apellidos"), rs.getString("cedula"), rs.getString("telefono"),
                    rs.getString("correo"), rs.getString("direccion")));
            }
            rs.close(); st.close(); con.close();
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
        return lista;
    }

    public void modificarCliente(Cliente c) {
        try {
            Connection con = conectar();
            PreparedStatement ps = con.prepareStatement(
                "UPDATE clientes SET nombre=?, apellidos=?, telefono=?, correo=?, direccion=? WHERE id_cliente=?");
            ps.setString(1, c.getNombre()); ps.setString(2, c.getApellidos()); ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo()); ps.setString(5, c.getDireccion()); ps.setInt(6, c.getIdCliente());
            ps.executeUpdate();
            ps.close(); con.close();
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    public void eliminarCliente(int id) {
        try {
            Connection con = conectar();
            PreparedStatement ps = con.prepareStatement("DELETE FROM clientes WHERE id_cliente=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            ps.close(); con.close();
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    // ===== PRODUCTOS =====
    public void registrarProducto(Producto p) throws DatosDuplicadosException {
        try {
            Connection con = conectar();
            PreparedStatement check = con.prepareStatement("SELECT id_producto FROM productos WHERE codigo_barras=?");
            check.setString(1, p.getCodigoBarras());
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                rs.close(); check.close(); con.close();
                throw new DatosDuplicadosException("Ya existe un producto con el codigo: " + p.getCodigoBarras());
            }
            rs.close(); check.close();

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO productos (nombre, descripcion, precio, tipo_producto, cantidad_stock, codigo_barras) VALUES (?,?,?,?,?,?)");
            ps.setString(1, p.getNombre()); ps.setString(2, p.getDescripcion()); ps.setDouble(3, p.getPrecio());
            ps.setString(4, p.getTipoProducto()); ps.setInt(5, p.getCantidadStock()); ps.setString(6, p.getCodigoBarras());
            ps.executeUpdate();
            ps.close(); con.close();
        } catch (SQLException e) {
            throw new DatosDuplicadosException("Error: " + e.getMessage());
        }
    }

    public ArrayList<Producto> listarProductos() {
        ArrayList<Producto> lista = new ArrayList<>();
        try {
            Connection con = conectar();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM productos ORDER BY nombre");
            while (rs.next()) {
                lista.add(new Producto(rs.getInt("id_producto"), rs.getString("nombre"),
                    rs.getString("descripcion"), rs.getDouble("precio"), rs.getString("tipo_producto"),
                    rs.getInt("cantidad_stock"), rs.getString("codigo_barras")));
            }
            rs.close(); st.close(); con.close();
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
        return lista;
    }

    public void modificarProducto(Producto p) {
        try {
            Connection con = conectar();
            PreparedStatement ps = con.prepareStatement(
                "UPDATE productos SET nombre=?, descripcion=?, precio=?, tipo_producto=?, cantidad_stock=? WHERE id_producto=?");
            ps.setString(1, p.getNombre()); ps.setString(2, p.getDescripcion()); ps.setDouble(3, p.getPrecio());
            ps.setString(4, p.getTipoProducto()); ps.setInt(5, p.getCantidadStock()); ps.setInt(6, p.getIdProducto());
            ps.executeUpdate();
            ps.close(); con.close();
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    public void actualizarStock(int idProducto, int nuevaCantidad) {
        try {
            Connection con = conectar();
            PreparedStatement ps = con.prepareStatement("UPDATE productos SET cantidad_stock=? WHERE id_producto=?");
            ps.setInt(1, nuevaCantidad); ps.setInt(2, idProducto);
            ps.executeUpdate();
            ps.close(); con.close();
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    // ===== FACTURAS =====
    public Factura crearFactura(Factura factura) throws StockInsuficienteException {
        // Validar stock
        ArrayList<Producto> productos = listarProductos();
        for (DetalleFactura d : factura.getListaDetalles()) {
            for (Producto p : productos) {
                if (p.getIdProducto() == d.getProducto().getIdProducto()) {
                    if (d.getCantidad() > p.getCantidadStock()) {
                        throw new StockInsuficienteException(
                            "Stock insuficiente para " + p.getNombre() +
                            ". Disponible: " + p.getCantidadStock());
                    }
                }
            }
        }

        try {
            Connection con = conectar();
            con.setAutoCommit(false);

            // Insertar factura
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO facturas (fecha_emision, id_cliente, subtotal, impuesto, total, usuario_creador) VALUES (?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ps.setTimestamp(1, new Timestamp(factura.getFechaEmision().getTime()));
            ps.setInt(2, factura.getCliente().getIdCliente());
            ps.setDouble(3, factura.calcularSubtotal());
            ps.setDouble(4, factura.calcularImpuesto());
            ps.setDouble(5, factura.calcularTotal());
            ps.setString(6, factura.getUsuarioCreador());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            int idFactura = 0;
            if (keys.next()) idFactura = keys.getInt(1);
            factura.setIdFactura(idFactura);
            keys.close(); ps.close();

            // Insertar detalles y descontar stock
            for (DetalleFactura d : factura.getListaDetalles()) {
                PreparedStatement psd = con.prepareStatement(
                    "INSERT INTO detalles_factura (id_factura, id_producto, nombre_producto, cantidad, precio_unitario, subtotal_linea) VALUES (?,?,?,?,?,?)");
                psd.setInt(1, idFactura);
                psd.setInt(2, d.getProducto().getIdProducto());
                psd.setString(3, d.getProducto().getNombre());
                psd.setInt(4, d.getCantidad());
                psd.setDouble(5, d.getPrecioUnitario());
                psd.setDouble(6, d.calcularSubtotalLinea());
                psd.executeUpdate();
                psd.close();

                // Descontar stock
                PreparedStatement psStock = con.prepareStatement(
                    "UPDATE productos SET cantidad_stock = cantidad_stock - ? WHERE id_producto = ?");
                psStock.setInt(1, d.getCantidad());
                psStock.setInt(2, d.getProducto().getIdProducto());
                psStock.executeUpdate();
                psStock.close();
            }

            con.commit();
            con.close();
            return factura;

        } catch (SQLException e) {
            throw new StockInsuficienteException("Error al guardar factura: " + e.getMessage());
        }
    }

    public ArrayList<Factura> listarFacturas() {
        ArrayList<Factura> lista = new ArrayList<>();
        try {
            Connection con = conectar();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT f.*, c.nombre AS cliente_nombre, c.apellidos, c.cedula " +
                "FROM facturas f LEFT JOIN clientes c ON f.id_cliente = c.id_cliente ORDER BY f.id_factura DESC");
            while (rs.next()) {
                Cliente c = new Cliente();
                c.setIdCliente(rs.getInt("id_cliente"));
                c.setNombre(rs.getString("cliente_nombre") != null ? rs.getString("cliente_nombre") : "");
                c.setApellidos(rs.getString("apellidos") != null ? rs.getString("apellidos") : "");
                c.setCedula(rs.getString("cedula") != null ? rs.getString("cedula") : "");

                Factura f = new Factura(rs.getInt("id_factura"), c, rs.getString("usuario_creador"));
                f.setFechaEmision(new java.util.Date(rs.getTimestamp("fecha_emision").getTime()));

                // Cargar detalles
                PreparedStatement psd = con.prepareStatement("SELECT * FROM detalles_factura WHERE id_factura=?");
                psd.setInt(1, f.getIdFactura());
                ResultSet rsd = psd.executeQuery();
                while (rsd.next()) {
                    Producto p = new Producto();
                    p.setIdProducto(rsd.getInt("id_producto"));
                    p.setNombre(rsd.getString("nombre_producto"));
                    p.setPrecio(rsd.getDouble("precio_unitario"));
                    DetalleFactura d = new DetalleFactura(rsd.getInt("id_detalle"), p, rsd.getInt("cantidad"));
                    f.agregarDetalle(d);
                }
                rsd.close(); psd.close();

                lista.add(f);
            }
            rs.close(); st.close(); con.close();
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
        return lista;
    }
}
