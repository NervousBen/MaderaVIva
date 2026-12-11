package cl.duoc.maderaviva.repositorio;

import cl.duoc.maderaviva.modelo.Comprador;
import cl.duoc.maderaviva.modelo.OrdenFabricacion;

import java.util.List;

public interface MaderaVivaDAO {
    List<OrdenFabricacion> listarSolicitudes();

    List<Comprador> listarCompradores();

    void guardarSolicitud(OrdenFabricacion solicitud, boolean registrarComprador);

    void actualizarSolicitud(OrdenFabricacion solicitud, boolean registrarComprador);

    void eliminarSolicitud(String codigo);
}
