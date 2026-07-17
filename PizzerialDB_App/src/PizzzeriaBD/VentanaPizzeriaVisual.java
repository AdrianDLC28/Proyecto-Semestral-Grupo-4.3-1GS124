package PizzzeriaBD;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VentanaPizzeriaVisual extends JFrame {

    private ClienteDao clienteDAO = new ClienteDao();
    private PedidoDAO pedidoDAO = new PedidoDAO();
    private PizzaDAO pizzaDAO = new PizzaDAO();


    private List<DetalleTemporal> carritoTemp = new ArrayList<>();

    private JTable tablaDatos;
    private DefaultTableModel modeloTabla;

    public VentanaPizzeriaVisual() {
        setTitle("SISTEMA VISUAL INTEGRADO - PIZZERÍA UTP (CARRITO MULTI-PIZZA)");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- 1. PANEL SUPERIOR: FORMULARIOS (CREATE) ---
        JPanel panelFormularios = new JPanel(new GridLayout(1, 2, 20, 0));
        panelFormularios.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Formulario Clientes
        JPanel pnlCli = new JPanel(new GridLayout(4, 2, 5, 8));
        pnlCli.setBorder(BorderFactory.createTitledBorder("👤 Registro de Clientes"));
        JTextField txtNom = new JTextField();
        JTextField txtTel = new JTextField();
        JTextField txtDir = new JTextField();
        JButton btnGuardarCli = new JButton("Registrar Cliente");

        pnlCli.add(new JLabel("Nombre:")); pnlCli.add(txtNom);
        pnlCli.add(new JLabel("Teléfono:")); pnlCli.add(txtTel);
        pnlCli.add(new JLabel("Dirección:")); pnlCli.add(txtDir);
        pnlCli.add(new JLabel("")); pnlCli.add(btnGuardarCli);

        // Formulario Pedidos (Con Carrito de Compras)
        JPanel pnlPed = new JPanel(new GridLayout(7, 2, 5, 5));
        pnlPed.setBorder(BorderFactory.createTitledBorder("Procesamiento de Órdenes"));
        JTextField txtIdCli = new JTextField();
        JTextField txtTipo = new JTextField("Delivery");
        JTextField txtIdPiz = new JTextField();
        JTextField txtIdTam = new JTextField();
        JTextField txtCant = new JTextField();

        // Botones de control de orden
        JButton btnAddCarrito = new JButton("Añadir al Carrito");
        btnAddCarrito.setBackground(new Color(204, 230, 255));
        JButton btnGuardarPed = new JButton(" Confirmar y Enviar Pedido (0 ítems)");
        btnGuardarPed.setBackground(new Color(204, 255, 204));

        pnlPed.add(new JLabel("ID Cliente:")); pnlPed.add(txtIdCli);
        pnlPed.add(new JLabel("Tipo Entrega:")); pnlPed.add(txtTipo);
        pnlPed.add(new JLabel("ID Pizza:")); pnlPed.add(txtIdPiz);
        pnlPed.add(new JLabel("ID Tamaño:")); pnlPed.add(txtIdTam);
        pnlPed.add(new JLabel("Cantidad:")); pnlPed.add(txtCant);
        pnlPed.add(btnAddCarrito); pnlPed.add(btnGuardarPed);

        panelFormularios.add(pnlCli);
        panelFormularios.add(pnlPed);

        // --- 2. PANEL CENTRAL: SECCIÓN DE CONSULTAS, MODIFICACIONES Y ELIMINACIONES ---
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelAcciones.setBorder(BorderFactory.createTitledBorder("Panel de Control Global (READ - UPDATE - DELETE)"));

        JButton btnVerClientes = new JButton("Ver Clientes");
        JButton btnVerPedidos = new JButton("Ver Pedidos");
        JButton btnVerPizzas = new JButton("Ver Menú Pizzas");
        JButton btnVerTamanos = new JButton("Ver Tamaños");

        JLabel lblUpdate = new JLabel("ID Ped:");
        JTextField txtIdPedUpdate = new JTextField(3);
        JLabel lblEstado = new JLabel("Estado:");
        JTextField txtEstUpdate = new JTextField(7);
        JButton btnUpdateEstado = new JButton("Estado");

        JLabel lblDelCli = new JLabel("ID Cli:");
        JTextField txtDelCliId = new JTextField(3);
        JButton btnDelCli = new JButton("Borrar Cli");
        btnDelCli.setBackground(new Color(255, 204, 204));

        JLabel lblDelPed = new JLabel("ID Ped:");
        JTextField txtDelPedId = new JTextField(3);
        JButton btnDelPed = new JButton("Borrar Ped");
        btnDelPed.setBackground(new Color(255, 204, 204));

        JButton btnSalir = new JButton("Salir");
        btnSalir.setBackground(new Color(255, 102, 102));

        panelAcciones.add(btnVerClientes);
        panelAcciones.add(btnVerPedidos);
        panelAcciones.add(btnVerPizzas);
        panelAcciones.add(btnVerTamanos);
        panelAcciones.add(new JSeparator(SwingConstants.VERTICAL));
        panelAcciones.add(lblUpdate); panelAcciones.add(txtIdPedUpdate);
        panelAcciones.add(lblEstado); panelAcciones.add(txtEstUpdate);
        panelAcciones.add(btnUpdateEstado);
        panelAcciones.add(new JSeparator(SwingConstants.VERTICAL));
        panelAcciones.add(lblDelCli); panelAcciones.add(txtDelCliId); panelAcciones.add(btnDelCli);
        panelAcciones.add(lblDelPed); panelAcciones.add(txtDelPedId); panelAcciones.add(btnDelPed);
        panelAcciones.add(new JSeparator(SwingConstants.VERTICAL));
        panelAcciones.add(btnSalir);

        // --- 3. PANEL INFERIOR: LA JTABLE GRÁFICA ---
        modeloTabla = new DefaultTableModel();
        tablaDatos = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaDatos);
        scrollTabla.setPreferredSize(new Dimension(1050, 250));
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Visualizador Dinámico de Registros (SQL Server)"));

        // --- ASIGNACIÓN DE EVENTOS ---

        // Registrar Cliente
        btnGuardarCli.addActionListener(e -> {
            String nom = txtNom.getText();
            String tel = txtTel.getText();
            String dir = txtDir.getText();
            if (!nom.isEmpty() && !tel.isEmpty() && !dir.isEmpty()) {
                if (clienteDAO.crearCliente(nom, tel, dir)) {
                    JOptionPane.showMessageDialog(this, "¡Cliente registrado!");
                    txtNom.setText(""); txtTel.setText(""); txtDir.setText("");
                    mostrarClientesGrafico();
                }
            }
        });

        // 1. EVENTO: Añadir al Carrito (No guarda en Base de Datos aún)
        btnAddCarrito.addActionListener(e -> {
            try {
                int idP = Integer.parseInt(txtIdPiz.getText());
                int idT = Integer.parseInt(txtIdTam.getText());
                int cant = Integer.parseInt(txtCant.getText());

                // Guardamos en la lista local de Java
                carritoTemp.add(new DetalleTemporal(idP, idT, cant));

                JOptionPane.showMessageDialog(this, "¡Pizza añadida al carrito!");

                // Actualizamos el contador del botón de guardar
                btnGuardarPed.setText("Confirmar y Enviar Pedido (" + carritoTemp.size() + " ítems)");

                // Limpiamos solo los campos de pizza para agregar otra
                txtIdPiz.setText("");
                txtIdTam.setText("");
                txtCant.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Por favor complete los datos de Pizza, Tamaño y Cantidad.");
            }
        });

        // 2. EVENTO: Confirmar y Enviar Todo el Pedido
        btnGuardarPed.addActionListener(e -> {
            if (carritoTemp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El carrito de compras está vacío. Agregue al menos una pizza.");
                return;
            }
            try {
                int idC = Integer.parseInt(txtIdCli.getText());
                String tipo = txtTipo.getText();


                boolean pedidoExito = pedidoDAO.registrarPedido(idC, tipo, carritoTemp);

                if (pedidoExito) {
                    JOptionPane.showMessageDialog(this, "¡Pedido de pizzas registrado con éxito!");

                    // Limpiamos los campos y el carrito
                    txtIdCli.setText("");
                    carritoTemp.clear();
                    btnGuardarPed.setText("Confirmar y Enviar Pedido (0 ítems)");
                    mostrarPedidosGrafico();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al registrar el pedido transaccional.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Asegúrese de ingresar un ID de Cliente válido.");
            }
        });

        // Actualizar Estado
        btnUpdateEstado.addActionListener(e -> {
            try {
                int idPed = Integer.parseInt(txtIdPedUpdate.getText());
                String nuevoEst = txtEstUpdate.getText();
                if (!nuevoEst.isEmpty()) {
                    if (pedidoDAO.actualizarEstadoPedido(idPed, nuevoEst)) {
                        JOptionPane.showMessageDialog(this, "¡Estado de pedido actualizado!");
                        txtIdPedUpdate.setText(""); txtEstUpdate.setText("");
                        mostrarPedidosGrafico();
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "ID inválido.");
            }
        });

        // Eliminar Cliente
        btnDelCli.addActionListener(e -> {
            try {
                int idCli = Integer.parseInt(txtDelCliId.getText());
                int confirmar = JOptionPane.showConfirmDialog(this, "¿Seguro que deseas eliminar al cliente ID: " + idCli + "?", "Alerta", JOptionPane.YES_NO_OPTION);
                if (confirmar == JOptionPane.YES_OPTION) {
                    if (clienteDAO.eliminarCliente(idCli)) {
                        JOptionPane.showMessageDialog(this, "¡Cliente eliminado!");
                        txtDelCliId.setText("");
                        mostrarClientesGrafico();
                    }
                }
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "ID inválido."); }
        });

        // Eliminar Pedido
        btnDelPed.addActionListener(e -> {
            try {
                int idPed = Integer.parseInt(txtDelPedId.getText());
                int confirmar = JOptionPane.showConfirmDialog(this, "¿Seguro que deseas eliminar el pedido #" + idPed + "?", "Alerta", JOptionPane.YES_NO_OPTION);
                if (confirmar == JOptionPane.YES_OPTION) {
                    if (pedidoDAO.eliminarPedido(idPed)) {
                        JOptionPane.showMessageDialog(this, "¡Pedido eliminado con éxito!");
                        txtDelPedId.setText("");
                        mostrarPedidosGrafico();
                    }
                }
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "ID inválido."); }
        });

        // Botón de Salir
        btnSalir.addActionListener(e -> {
            int respuesta = JOptionPane.showConfirmDialog(this, "¿Deseas salir del sistema?", "Salir", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) System.exit(0);
        });

        // Botones de consulta
        btnVerClientes.addActionListener(e -> mostrarClientesGrafico());
        btnVerPedidos.addActionListener(e -> mostrarPedidosGrafico());
        btnVerPizzas.addActionListener(e -> mostrarPizzasGrafico());
        btnVerTamanos.addActionListener(e -> mostrarTamanosGrafico());

        setLayout(new BorderLayout(10, 10));
        add(panelFormularios, BorderLayout.NORTH);
        add(panelAcciones, BorderLayout.CENTER);
        add(scrollTabla, BorderLayout.SOUTH);

        mostrarClientesGrafico();
    }

    private void mostrarClientesGrafico() {
        modeloTabla.setRowCount(0);
        modeloTabla.setColumnIdentifiers(new String[]{"ID Cliente", "Nombre", "Teléfono", "Dirección"});
        try (ResultSet rs = clienteDAO.obtenerClientesRS()) {
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{rs.getInt("id_cliente"), rs.getString("nombre"), rs.getString("telefono"), rs.getString("direccion")});
            }
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private void mostrarPedidosGrafico() {
        modeloTabla.setRowCount(0);
        modeloTabla.setColumnIdentifiers(new String[]{"ID Pedido", "Cliente", "Fecha y Hora", "Estado Logístico", "Tipo Entrega", "Monto Total"});
        try (ResultSet rs = pedidoDAO.obtenerPedidosRS()) {
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{rs.getInt("id_pedido"), rs.getString("cliente"), rs.getTimestamp("fecha_hora"), rs.getString("estado"), rs.getString("tipo_entrega"), "$" + rs.getBigDecimal("total")});
            }
        } catch (SQLException e) { System.out.println("Error: " + e.getMessage()); }
    }

    private void mostrarPizzasGrafico() {
        modeloTabla.setRowCount(0);
        modeloTabla.setColumnIdentifiers(new String[]{"ID Pizza", "Especialidad / Nombre"});
        try (ResultSet rs = pizzaDAO.obtenerMenuPizzasRS()) {
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{rs.getInt("id_pizza"), rs.getString("nombre")});
            }
        } catch (SQLException e) { System.out.println("Error menú gráfico: " + e.getMessage()); }
    }

    private void mostrarTamanosGrafico() {
        modeloTabla.setRowCount(0);
        modeloTabla.setColumnIdentifiers(new String[]{"ID Tamaño", "Descripción Tamaño", "Precio Base"});
        try (ResultSet rs = pizzaDAO.obtenerTamanosRS()) {
            while (rs.next()) {
                modeloTabla.addRow(new Object[]{rs.getInt("id_tamano"), rs.getString("descripcion"), "$" + rs.getBigDecimal("precio_base")});
            }
        } catch (SQLException e) { System.out.println("Error tamaños gráficos: " + e.getMessage()); }
    }
}