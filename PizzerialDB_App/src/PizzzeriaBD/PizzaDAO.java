package PizzzeriaBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PizzaDAO {


    public void listarMenuPizzas() {
        String sql = "SELECT id_pizza, nombre FROM Pizzas_Menu";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- MENÚ DE PIZZAS DISPONIBLES ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_pizza") + " | Especialidad: " + rs.getString("nombre"));
            }
            System.out.println("-------------------------------------");

        } catch (SQLException e) {
            System.out.println("Error al listar el menú de pizzas: " + e.getMessage());
        }
    }


    public void listarTamanos() {
        String sql = "SELECT id_tamano, descripcion, precio_base FROM Tamanos";

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n---TAMAÑOS Y PRECIOS BASE ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id_tamano") +
                        " | Tamaño: " + rs.getString("descripcion") +
                        " | Precio Base: $" + rs.getBigDecimal("precio_base"));
            }
            System.out.println("---------------------------------");

        } catch (SQLException e) {
            System.out.println("Error al listar los tamaños: " + e.getMessage());
        }
    }

    public ResultSet obtenerMenuPizzasRS() throws SQLException {
        Connection con = ConexionBD.obtenerConexion();
        String sql = "SELECT id_pizza, nombre FROM Pizzas_Menu";
        PreparedStatement ps = con.prepareStatement(sql);
        return ps.executeQuery();
    }


    public ResultSet obtenerTamanosRS() throws SQLException {
        Connection con = ConexionBD.obtenerConexion();
        String sql = "SELECT id_tamano, descripcion, precio_base FROM Tamanos";
        PreparedStatement ps = con.prepareStatement(sql);
        return ps.executeQuery();
    }
}