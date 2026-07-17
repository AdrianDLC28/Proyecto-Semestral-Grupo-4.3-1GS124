package PizzzeriaBD;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            System.out.println("Iniciando programa...");
            new VentanaPizzeriaVisual().setVisible(true);
        });
    }
}