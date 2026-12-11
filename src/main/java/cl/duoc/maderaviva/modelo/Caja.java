
package cl.duoc.maderaviva.modelo;

import java.util.Locale;

public class Caja extends OrdenFabricacion implements Resumible {

    private String tamano;
    private String acabado;

    public Caja(String codigo, String descripcion, int cantidad,
                Comprador comprador, String tamano, String acabado) {
        super(codigo, descripcion, cantidad, comprador);

        setTamano(tamano);
        setAcabado(acabado);
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null) {
            throw new IllegalArgumentException(
                    "El tamano debe ser pequena o grande");
        }

        String tamanoNormalizado = tamano.trim().toLowerCase(Locale.ROOT);

        if (!tamanoNormalizado.equals("pequena")
                && !tamanoNormalizado.equals("grande")) {
            throw new IllegalArgumentException(
                    "El tamano debe ser pequena o grande");
        }

        this.tamano = tamanoNormalizado;
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        if (acabado == null) {
            throw new IllegalArgumentException(
                    "El acabado debe ser natural o barnizado");
        }

        String acabadoNormalizado = acabado.trim().toLowerCase(Locale.ROOT);

        if (!acabadoNormalizado.equals("natural")
                && !acabadoNormalizado.equals("barnizado")) {
            throw new IllegalArgumentException(
                    "El acabado debe ser natural o barnizado");
        }

        this.acabado = acabadoNormalizado;
    }

    @Override
    public int calcularValor() {
        int tarifa = tamano.equals("pequena") ? 2000 : 3500;
        int recargo = acabado.equals("barnizado") ? 500 : 0;

        return getCantidad() * (tarifa + recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Caja " + tamano
                + ", acabado: " + acabado
                + ", cantidad: " + getCantidad();
    }
}
