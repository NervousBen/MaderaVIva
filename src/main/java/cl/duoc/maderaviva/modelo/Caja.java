package cl.duoc.maderaviva.modelo;

public class Caja extends OrdenFabricacion implements Resumible{
    private String tamano;
    private String acabado;


    public Caja(String codigo, String descripcion, int cantidad, Comprador comprador, String tamano, String acabado) {
        super(codigo, descripcion, cantidad, comprador);

        setTamano(tamano);
        setAcabado(acabado);
    }


    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null || !(tamano.equalsIgnoreCase("pequeña") || tamano.equalsIgnoreCase("grande"))) {
            throw new IllegalArgumentException("El tamaño debe ser grande o pequeño");
        }
        this.tamano = tamano.toLowerCase();
    }

    public String getAcabado() {
        return acabado;
    }

    public void setAcabado(String acabado) {
        if (acabado == null || !(acabado.equalsIgnoreCase("natural") || acabado.equalsIgnoreCase("barnizado"))) {
            throw new IllegalArgumentException("El acabado debe ser natural o barnizado");
        }
        this.acabado = acabado.toLowerCase();
    }

    @Override
    public int calcularValor() {
        int tarifa;
        int recargo;

        if (tamano.equalsIgnoreCase("pequeña")){
            tarifa = 2000;
        } else {
            tarifa = 3500;
        }

        if (acabado.equalsIgnoreCase("natural")){
            recargo = 0;
        } else {
            recargo = 500;
        }
        return getCantidad()*(tarifa + recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Caja" + tamano + ", acabado: " + acabado + ", cantidad: " + getCantidad();
    }
}
