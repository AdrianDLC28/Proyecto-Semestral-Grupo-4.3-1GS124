package PizzzeriaBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteDao {

    // 1. CREATE: Registrar un cliente nuevo
    public boolean crearCliente(String nombre, String telefono, String direccion) {
        String sql = "INSERT INTO Clientes (nombre, telefono, direccion) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, telefono);
            ps.setString(3, direccion);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al crear cliente: " + e.getMessage());
            return false;
        }
    }

    // 2. READ: Leer/Listar todos los clientes en consola
    public void leerClientes() {
        String sql = "SELECT id_cliente, nombre, telefono, direccion FROM Clientes";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- LISTA DE CLIENTES EN LA BASE DE DATOS ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_cliente") +
                        " | Nombre: " + rs.getString("nombre") +
                        " | Tel: " + rs.getString("telefono") +
                        " | Dir: " + rs.getString("direccion"));
            }
            System.out.println("---------------------------------------------\n");

        } catch (SQLException e) {
            System.out.println("Error al leer clientes: " + e.getMessage());
        }
    }

    // 3. UPDATE: Actualizar la dirección de un cliente por su ID
    public boolean actualizarDireccionCliente(int idCliente, String nuevaDireccion) {
        String sql = "UPDATE Clientes SET direccion = ? WHERE id_cliente = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevaDireccion);
            ps.setInt(2, idCliente);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar cliente: " + e.getMessage());
            return false;
        }
    }

    // 4. DELETE: Eliminar un cliente por su ID
    public boolean eliminarCliente(int idCliente) {
        String sql = "DELETE FROM Clientes WHERE id_cliente = ?";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar cliente: " + e.getMessage());
            return false;
        }
    }
    // Nuevo método para la interfaz gráfica: Retorna todas las filas de clientes
    public ResultSet obtenerClientesRS() throws SQLException {
        Connection con = ConexionBD.obtenerConexion();
        String sql = "SELECT id_cliente, nombre, telefono, direccion FROM Clientes";
        PreparedStatement ps = con.prepareStatement(sql);
        return ps.executeQuery(); // La ventana se encargará de cerrarlo
    }
}
