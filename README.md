# Fidecompro - Sistema de Facturación Cliente-Servidor

Sistema integral de facturación para una cadena de venta al por mayor, desarrollado como proyecto final del curso **Programación Cliente Servidor Concurrente** de la Universidad Fidélitas.

---

## Descripción

Fidecompro es una aplicación cliente-servidor que permite gestionar clientes, productos, inventario y generar facturas con desglose de pago. El sistema utiliza:

- **Arquitectura cliente-servidor** con sockets TCP/IP
- **Java Derby** como base de datos embebida
- **Multihilos** para atender múltiples clientes simultáneamente
- **Serialización** de objetos para la comunicación entre cliente y servidor
- **Java Swing** para la interfaz gráfica de usuario

---

## Características

- Inicio de sesión con autenticación contra base de datos
- Gestión completa de clientes (CRUD) con validación de cédula única
- Gestión de productos e inventario con alerta de stock bajo
- Creación de facturas con cálculo automático de IVA y total
- Validación de stock antes de confirmar la factura
- Generación de factura física en formato TXT
- Reportes históricos de facturas generadas

---

## Estructura del Proyecto

```
fidecompro/
├── Servidor/                    # Aplicación del servidor
│   ├── Main.java                # Punto de entrada del servidor
│   ├── VentanaServidor.java     # GUI del servidor con log
│   ├── HiloCliente.java         # Hilo que atiende cada cliente
│   ├── ControladorBD.java       # Acceso a Java Derby
│   ├── Persona.java             # Clase abstracta base
│   ├── Usuario.java             # Hereda de Persona
│   ├── Cliente.java             # Hereda de Persona
│   ├── Producto.java
│   ├── DetalleFactura.java
│   ├── Factura.java
│   ├── Peticion.java            # Mensaje cliente-servidor
│   ├── DatosDuplicadosException.java
│   └── StockInsuficienteException.java
│
├── Cliente/                     # Aplicación del cliente
│   ├── Main.java                # Punto de entrada del cliente
│   ├── VentanaLogin.java
│   ├── VentanaMenuPrincipal.java
│   ├── VentanaClientes.java
│   ├── VentanaProductos.java
│   ├── VentanaFacturacion.java
│   ├── ClienteRed.java          # Helper de comunicación TCP
│   └── (clases modelo compartidas con el servidor)
│
└── README.md
```

---

## Requisitos

- **Java JDK 8 o superior** (probado con JDK 21 y JDK 26)
- **NetBeans IDE** (recomendado) o cualquier IDE para Java
- **Apache Derby** (Java DB Driver)

---

## Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/TuUsuario/fidecompro.git
cd fidecompro
```

### 2. Configurar Apache Derby en el proyecto Servidor

Si tu JDK no incluye Derby, descargalo desde [Apache Derby](https://db.apache.org/derby/derby_downloads.html) y agregá los siguientes JARs al classpath del proyecto Servidor:

- `derby.jar`
- `derbyshared.jar`
- `derbytools.jar` (opcional)

En NetBeans: clic derecho en el proyecto Servidor → Properties → Libraries → Add JAR/Folder

---

## Uso

### Paso 1: Iniciar el Servidor

1. Abrir el proyecto **Servidor** en NetBeans
2. Ejecutar `Main.java`
3. En la ventana del servidor, presionar **Iniciar Servidor**
4. La base de datos `FidecomproDB` se creará automáticamente
5. Esperar el mensaje: `Servidor escuchando en puerto 5050`

### Paso 2: Iniciar el Cliente

1. Abrir el proyecto **Cliente** en NetBeans
2. Ejecutar `Main.java`
3. Aparecerá la ventana de login

### Paso 3: Iniciar Sesión

Credenciales por defecto:

| Usuario | Contraseña | Rol           |
|---------|------------|---------------|
| admin   | 1234       | Administrador |
| cajero  | 1234       | Cajero        |

---

## Conceptos Implementados

| Concepto         | Implementación                                                  |
|------------------|----------------------------------------------------------------|
| Herencia         | `Persona` (abstracta) → `Usuario`, `Cliente`                   |
| Polimorfismo     | Método abstracto `obtenerDetalle()` implementado por hijas     |
| Excepciones      | `DatosDuplicadosException`, `StockInsuficienteException`        |
| Colecciones      | `ArrayList` con sort, búsqueda y manipulación                   |
| Serialización    | Todas las clases modelo implementan `Serializable`              |
| GUI Swing        | 5 ventanas: Login, Menu, Clientes, Productos, Facturación       |
| Multihilos       | `HiloCliente extends Thread` por cada conexión                  |
| Redes            | Sockets TCP/IP en puerto 5050                                   |
| Base de Datos    | Java Derby embebido con 5 tablas                                |

---

## Historias de Usuario Implementadas

| ID    | Historia                          | Estado |
|-------|-----------------------------------|--------|
| HU-01 | Inicio de sesión                  | Completa |
| HU-02 | Registro de clientes              | Completa |
| HU-03 | Consulta y edición de clientes    | Completa |
| HU-04 | Registro de productos             | Completa |
| HU-05 | Gestión de inventario             | Completa |
| HU-06 | Creación de facturas              | Completa |
| HU-07 | Generación de factura física      | Completa |

---

## Estructura de la Base de Datos

**Base de datos:** `FidecomproDB` (Java Derby Embedded)

| Tabla              | Descripción                                |
|--------------------|--------------------------------------------|
| `usuarios`         | Usuarios del sistema con rol y credenciales |
| `clientes`         | Clientes registrados con cédula única       |
| `productos`        | Inventario con código de barras único       |
| `facturas`         | Facturas generadas con totales              |
| `detalles_factura` | Líneas de productos por factura             |

---

## Autor

**Josué Daniel Torres Toribio**
Estudiante de Ingeniería en Ciberseguridad
Universidad Fidélitas - I Cuatrimestre 2026

---

## Licencia

Proyecto académico desarrollado con fines educativos para la Universidad Fidélitas.
