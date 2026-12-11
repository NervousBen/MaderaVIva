package cl.duoc.maderaviva.repositorio;

import cl.duoc.maderaviva.modelo.Comprador;
import cl.duoc.maderaviva.modelo.OrdenFabricacion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MaderaVivaRepository {

    private final MaderaVivaDAO dao;

    public MaderaVivaRepository(MaderaVivaDAO dao) {
        this.dao = dao;
    }

    public List<SolicitudResumen> listarSolicitudes() {
        List<OrdenFabricacion> solicitudes = dao.listarSolicitudes();
        Map<String, Integer> cantidadesPorComprador = new HashMap<>();
        for (OrdenFabricacion solicitud : solicitudes) {
            String codigoComprador = solicitud.getComprador().getCodigo();
            cantidadesPorComprador.merge(codigoComprador, 1, Integer::sum);
        }

        List<SolicitudResumen> resultado = new ArrayList<>();
        for (OrdenFabricacion solicitud : solicitudes) {
            boolean aplicaDescuento =
                    cantidadesPorComprador.get(solicitud.getComprador().getCodigo()) >= 3;
            resultado.add(new SolicitudResumen(
                    solicitud, solicitud.calcularValorFinal(aplicaDescuento)));
        }
        return resultado;
    }

    public boolean coincideBusqueda(SolicitudResumen solicitud, String criterio) {
        if (criterio == null || criterio.isBlank()) {
            return true;
        }
        String texto = criterio.trim().toLowerCase(Locale.ROOT);
        return solicitud.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                || solicitud.getComprador().toLowerCase(Locale.ROOT).contains(texto);
    }

    public boolean coincideBusqueda(SolicitudResumen solicitud, Comprador comprador) {
        return comprador != null
                && solicitud.getSolicitud().getComprador().getCodigo()
                .equals(comprador.getCodigo());
    }

    public List<Comprador> listarCompradores() {
        return dao.listarCompradores();
    }

    public void guardarSolicitud(OrdenFabricacion solicitud, boolean registrarComprador) {
        dao.guardarSolicitud(solicitud, registrarComprador);
    }

    public void actualizarSolicitud(OrdenFabricacion solicitud, boolean registrarComprador) {
        dao.actualizarSolicitud(solicitud, registrarComprador);
    }

    public void eliminarSolicitud(String codigo) {
        dao.eliminarSolicitud(codigo);
    }
}
