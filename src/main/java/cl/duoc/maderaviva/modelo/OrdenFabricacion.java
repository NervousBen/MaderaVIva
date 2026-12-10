package cl.duoc.maderaviva.modelo;

public abstract class OrdenFabricacion {
    private String codigo;
    private String descripcion;
    private int cantidad;
    private String estado;
    private Comprador comprador;

    public OrdenFabricacion(String codigo, String descripcion, int cantidad, Comprador comprador) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantidad(cantidad);
        this.estado = "pendiente";
        setComprador(comprador);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo==null || !codigo.matches("MAD-\\d{4}")){
            throw new IllegalArgumentException("El codigo no es valido");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion==null || descripcion.trim().isEmpty()){
            throw new IllegalArgumentException("La descripcion no puede quedar vacia");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1 || cantidad > 100){
            throw new IllegalArgumentException("la cantidad debe estar entre 1 y 100");
        }
        this.cantidad = cantidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !(estado.equals("Pendiente") || estado.equals("En Proceso") || estado.equals("Finalizado"))) {
            throw new IllegalArgumentException("Estado de solicitud no valido");
        }
        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        if (comprador==null){
            throw new IllegalArgumentException("La solicitud debe estar asociada a un comprador");
        }
        this.comprador = comprador;
    }

    public abstract int calcularValor();
}
