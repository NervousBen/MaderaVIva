package cl.duoc.maderaviva.repositorio;

import cl.duoc.maderaviva.modelo.Caja;
import cl.duoc.maderaviva.modelo.OrdenFabricacion;
import cl.duoc.maderaviva.modelo.Repisa;

public final class SolicitudResumen {

    private final OrdenFabricacion solicitud;
    private final int valorFinal;

    public SolicitudResumen(OrdenFabricacion solicitud, int valorFinal) {
        this.solicitud = solicitud;
        this.valorFinal = valorFinal;
    }

    public OrdenFabricacion getSolicitud() {
        return solicitud;
    }

    public String getCodigo() {
        return solicitud.getCodigo();
    }

    public String getTipo() {
        return solicitud instanceof Repisa ? "Repisa" : "Caja";
    }

    public String getComprador() {
        return solicitud.getComprador().getNombre();
    }

    public String getEstado() {
        return solicitud.getEstado();
    }

    public int getValorFinal() {
        return valorFinal;
    }
}
