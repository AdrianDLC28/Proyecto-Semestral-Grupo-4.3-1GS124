package PizzzeriaBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {


    public boolean registrarPedido(int idCliente, String tipoEntrega, List<DetalleTemporal> carrito) {
        String sqlPedido = "INSERT INTO Pedidos (id_cliente, tipo_entrega, estado) VALUES (?, ?, 'Pendiente')";
        String sqlDetalle = "INSERT INTO Detalle_Pedido (id_pedido, id_pizza, id_tamano, cantidad) VALUES (?, ?, ?, ?)";

        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false); // Transaccionalidad total

            // 1. Insertar el encabezado
            int idPedidoGenerado = -1;
            try (PreparedStatement psPed = con.prepareStatement(sqlPedido, PreparedStatement.RETURN_GENERATED_KEYS)) {
                psPed.setInt(1, idCliente);
                psPed.setString(2, tipoEntrega);
                psPed.executeUpdate();

                try (ResultSet rs = psPed.getGeneratedKeys()) {
                    if (rs.next()) {
                        idPedidoGenerado = rs.getInt(1);
                    }
                }
            }

            if (idPedidoGenerado == -1) {
                con.rollback();
                return false;
            }

            // 2. Insertar todos los detalles en lote (Batch)
            try (PreparedStatement psDet = con.prepareStatement(sqlDetalle)) {
                for (DetalleTemporal item : carrito) {
                    psDet.setInt(1, idPedidoGenerado);
                    psDet.setInt(2, item.getIdPizza());
                    psDet.setInt(3, item.getIdTamano());
                    psDet.setInt(4, item.getCantidad());
                    psDet.addBatch();
                }
                psDet.executeBatch();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            System.out.println("Error en transacción de pedido: " + e.getMessage());
            return false;
        }
    }



    public void listarPedidos() {
        String sql = "SELECT p.id_pedido, c.nombre AS cliente, p.fecha_hora, p.estado, p.tipo_entrega, p.total " +
                "FROM Pedidos p INNER JOIN Clientes c ON p.id_cliente = c.id_cliente";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--------------------------------------------------------------------------------");
            System.out.println("                     HISTORIAL DE PEDIDOS REGISTRADOS                       ");
            System.out.println("--------------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.println("Pedido: #" + rs.getInt("id_pedido") +
                        " | Cliente: " + rs.getString("cliente") +
                        " | Tipo: " + rs.getString("tipo_entrega") +
                        " | Estado: [" + rs.getString("estado") + "]" +
                        " | Total: $" + rs.getBigDecimal("total"));
            }
            System.out.println("--------------------------------------------------------------------------------");

        } catch (SQLException e) {
            System.out.println("Error al consultar la lista de pedidos: " + e.getMessage());
        }
    }


    public boolean actualizarEstadoPedido(int idPedido, String nuevoEstado) {
        String sql = "UPDATE Pedidos SET estado = ? WHERE id_pedido = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setInt(2, idPedido);

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("¡Pedido #" + idPedido + " cambiado a estado [" + nuevoEstado + "] exitosamente!");
                return true;
            } else {
                System.out.println("No se encontró ningún pedido con el ID: " + idPedido);
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar el estado del pedido: " + e.getMessage());
            return false;
        }
    }


    public boolean eliminarPedido(int idPedido) {
        // Nota: Debido a las llaves foráneas, SQL Server borrará en cascada
        // si lo configuraron así, o se debe limpiar primero Detalle_Pedido.
        String sqlDetalle = "DELETE FROM Detalle_Pedido WHERE id_pedido = ?";
        String sqlPedido = "DELETE FROM Pedidos WHERE id_pedido = ?";

        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false); // Transaccional

            try (PreparedStatement ps1 = con.prepareStatement(sqlDetalle);
                 PreparedStatement ps2 = con.prepareStatement(sqlPedido)) {

                ps1.setInt(1, idPedido);
                ps1.executeUpdate();

                ps2.setInt(1, idPedido);
                int filas = ps2.executeUpdate();

                con.commit();
                return filas > 0;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error al eliminar pedido: " + e.getMessage());
            return false;
        }
    }


    public ResultSet obtenerPedidosRS() throws SQLException {
        Connection con = ConexionBD.obtenerConexion();
        String sql = "SELECT p.id_pedido, c.nombre AS cliente, p.fecha_hora, p.estado, p.tipo_entrega, p.total " +
                "FROM Pedidos p INNER JOIN Clientes c ON p.id_cliente = c.id_cliente";
        PreparedStatement ps = con.prepareStatement(sql);
        return ps.executeQuery();
    }
}