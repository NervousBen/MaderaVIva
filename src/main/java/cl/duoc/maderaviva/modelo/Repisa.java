
package cl.duoc.maderaviva.modelo;

import java.util.Locale;

public class Repisa extends OrdenFabricacion implements Resumible {

    private int largo;
    private String madera;

    public Repisa(String codigo, String descripcion, int cantidad,
                  Comprador comprador, int largo, String madera) {
        super(codigo, descripcion, cantidad, comprador);

        setLargo(largo);
        setMadera(madera);
    }

    public int getLargo() {
        return largo;
    }

    public void setLargo(int largo) {
        if (largo < 1 || largo > 500) {
            throw new IllegalArgumentException(
                    "El largo de la repisa debe estar entre 1 y 500 cm");
        }
        this.largo = largo;
    }

    public String getMadera() {
        return madera;
    }

    public void setMadera(String madera) {
        if (madera == null) {
            throw new IllegalArgumentException(
                    "La madera debe ser pino o roble");
        }

        String maderaNormalizada = madera.trim().toLowerCase(Locale.ROOT);

        if (!maderaNormalizada.equals("pino")
                && !maderaNormalizada.equals("roble")) {
            throw new IllegalArgumentException(
                    "La madera debe ser pino o roble");
        }

        this.madera = maderaNormalizada;
    }

    @Override
    public int calcularValor() {
        int tarifa = madera.equals("pino") ? 50 : 150;
        return getCantidad() * largo * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Repisa de " + madera
                + ", largo: " + largo + " cm"
                + ", cantidad: " + getCantidad();
    }
}
