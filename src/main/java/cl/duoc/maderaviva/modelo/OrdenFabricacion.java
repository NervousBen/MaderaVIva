
package cl.duoc.maderaviva.modelo;

public abstract class OrdenFabricacion {

    private final String codigo;
    private String descripcion;
    private int cantidad;
    private String estado;
    private Comprador comprador;

    public OrdenFabricacion(String codigo, String descripcion,
                            int cantidad, Comprador comprador) {
        this.codigo = validarCodigo(codigo);
        setDescripcion(descripcion);
        setCantidad(cantidad);
        setEstado("Pendiente");
        setComprador(comprador);
    }

    private String validarCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("MAD-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato MAD-0001");
        }

        return codigo.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La descripción no puede quedar vacía");
        }

        this.descripcion = descripcion.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 100) {
            throw new IllegalArgumentException(
                    "La cantidad debe estar entre 1 y 100");
        }

        this.cantidad = cantidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null ||
                !(estado.equals("Pendiente")
                        || estado.equals("En Proceso")
                        || estado.equals("Finalizada"))) {
            throw new IllegalArgumentException(
                    "Estado de solicitud no válido");
        }

        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        if (comprador == null) {
            throw new IllegalArgumentException(
                    "La solicitud debe estar asociada a un comprador");
        }

        this.comprador = comprador;
    }

    public abstract int calcularValor();

    public int calcularValorFinal(boolean aplicaDescuento) {
        int valorOriginal = calcularValor();

        if (aplicaDescuento) {
            return (int) Math.round(valorOriginal * 0.90);
        }

        return valorOriginal;
    }

}
