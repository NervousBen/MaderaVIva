package cl.duoc.maderaviva.modelo;

import java.util.Locale;

public class Repisa extends OrdenFabricacion implements Resumible {
    private int largo;
    private String madera;


    public Repisa(String codigo, String descripcion, int cantidad, Comprador comprador, int largo, String madera) {
        super(codigo, descripcion, cantidad, comprador);

        setLargo(largo);
        setMadera(madera);
    }


    public int getLargo() {
        return largo;
    }

    public void setLargo(int largo) {
        if (largo < 1 || largo > 500) {
            throw new IllegalArgumentException("El largo de la repisa debe estar entre 1 y los 500 cm");
        }
        this.largo = largo;
    }

    public String getMadera() {
        return madera;
    }

    public void setMadera(String madera) {
        if (madera == null || !(madera.equalsIgnoreCase("pino") || madera.equalsIgnoreCase("roble"))) {
            throw new IllegalArgumentException("La madera debe ser de pino o roble");
        }
        this.madera = madera.toLowerCase();
    }

    @Override
    public int calcularValor() {
        int tarifa;
        if (madera.equalsIgnoreCase("pino")){
            tarifa=50;
        } else {
            tarifa = 150;
        }
        return getCantidad()*largo*tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Repisa de " + madera + ", largo: " + largo + "cm. Cantidad: " + getCantidad();
    }
}
