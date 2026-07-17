package PizzzeriaBD;

public class DetalleTemporal {
    private int idPizza;
    private int idTamano;
    private int cantidad;

    public DetalleTemporal(int idPizza, int idTamano, int cantidad) {
        this.idPizza = idPizza;
        this.idTamano = idTamano;
        this.cantidad = cantidad;
    }

    public int getIdPizza() { return idPizza; }
    public int getIdTamano() { return idTamano; }
    public int getCantidad() { return cantidad; }
}