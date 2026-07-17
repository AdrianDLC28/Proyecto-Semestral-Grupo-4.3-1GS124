package PizzzeriaBD;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=PizzeriaDB;integratedSecurity=true;encrypt=true;trustServerCertificate=true;";

    public static Connection obtenerConexion() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            return DriverManager.getConnection(URL);
        } catch (ClassNotFoundException e) {
            System.out.println("¡Error! No se encontró el Driver JDBC: " + e.getMessage());
            return null;
        } catch (SQLException e) {
            System.out.println("¡Error! No se pudo conectar a SQL Server: " + e.getMessage());
            return null;
        }
    }
}