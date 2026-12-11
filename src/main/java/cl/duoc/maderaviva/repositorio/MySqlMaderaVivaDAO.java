package cl.duoc.maderaviva.repositorio;

import cl.duoc.maderaviva.config.ConexionBD;
import cl.duoc.maderaviva.modelo.Caja;
import cl.duoc.maderaviva.modelo.Comprador;
import cl.duoc.maderaviva.modelo.OrdenFabricacion;
import cl.duoc.maderaviva.modelo.Repisa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class MySqlMaderaVivaDAO implements MaderaVivaDAO {

    private static final String LISTAR_SOLICITUDES = """
            SELECT o.codigo, o.descripcion, o.cantidad, o.estado, o.tipo,
                   c.codigo AS comprador_codigo, c.nombre AS comprador_nombre,
                   c.correo AS comprador_correo,
                   r.largo, r.madera, cj.tamano, cj.acabado
            FROM orden_fabricacion o
            JOIN comprador c ON c.codigo = o.comprador_codigo
            LEFT JOIN detalle_repisa r ON r.orden_codigo = o.codigo
            LEFT JOIN detalle_caja cj ON cj.orden_codigo = o.codigo
            ORDER BY o.codigo
            """;

    @Override
    public List<OrdenFabricacion> listarSolicitudes() {
        List<OrdenFabricacion> solicitudes = new ArrayList<>();
        try (Connection connection = ConexionBD.abrirConexion();
             PreparedStatement statement = connection.prepareStatement(LISTAR_SOLICITUDES);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Comprador comprador = new Comprador(
                        result.getString("comprador_codigo"),
                        result.getString("comprador_nombre"),
                        result.getString("comprador_correo"));
                String codigo = result.getString("codigo");
                String descripcion = result.getString("descripcion");
                int cantidad = result.getInt("cantidad");
                OrdenFabricacion solicitud;

                if ("REPISA".equals(result.getString("tipo"))) {
                    solicitud = new Repisa(codigo, descripcion, cantidad, comprador,
                            result.getInt("largo"), result.getString("madera"));
                } else {
                    solicitud = new Caja(codigo, descripcion, cantidad, comprador,
                            result.getString("tamano"), result.getString("acabado"));
                }
                solicitud.setEstado(result.getString("estado"));
                solicitudes.add(solicitud);
            }
            return solicitudes;
        } catch (SQLException | IllegalArgumentException exception) {
            throw new RepositorioException(
                    "No se pudieron cargar las solicitudes desde madera_viva. "
                            + "Verifica que XAMPP/MySQL esté iniciado y que las tablas tengan el esquema indicado.",
                    exception);
        }
    }

    @Override
    public List<Comprador> listarCompradores() {
        List<Comprador> compradores = new ArrayList<>();
        String sql = "SELECT codigo, nombre, correo FROM comprador ORDER BY nombre";
        try (Connection connection = ConexionBD.abrirConexion();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                compradores.add(new Comprador(result.getString("codigo"),
                        result.getString("nombre"), result.getString("correo")));
            }
            return compradores;
        } catch (SQLException | IllegalArgumentException exception) {
            throw new RepositorioException(
                    "No se pudieron cargar los compradores desde la base de datos.",
                    exception);
        }
    }

    @Override
    public void guardarSolicitud(OrdenFabricacion solicitud, boolean registrarComprador) {
        ejecutarTransaccion(solicitud, false, registrarComprador);
    }

    @Override
    public void actualizarSolicitud(OrdenFabricacion solicitud, boolean registrarComprador) {
        ejecutarTransaccion(solicitud, true, registrarComprador);
    }

    private void ejecutarTransaccion(OrdenFabricacion solicitud, boolean actualizar,
                                     boolean registrarComprador) {
        try (Connection connection = ConexionBD.abrirConexion()) {
            connection.setAutoCommit(false);
            try {
                if (registrarComprador) {
                    insertarComprador(connection, solicitud.getComprador());
                }
                if (actualizar) {
                    actualizarOrden(connection, solicitud);
                } else {
                    insertarOrden(connection, solicitud);
                }
                reemplazarDetalle(connection, solicitud);
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                if (exception instanceof RepositorioException repositorioException) {
                    throw repositorioException;
                }
                throw new RepositorioException(
                        actualizar
                                ? "No se pudo actualizar la solicitud. Verifica que el código exista y no esté duplicado."
                                : "No se pudo registrar la solicitud. Verifica que el código no esté duplicado.",
                        exception);
            }
        } catch (SQLException exception) {
            throw new RepositorioException(
                    "No se pudo conectar o guardar en la base de datos madera_viva.",
                    exception);
        }
    }

    private void insertarComprador(Connection connection, Comprador comprador)
            throws SQLException {
        String sql = "INSERT INTO comprador (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, comprador.getCodigo());
            statement.setString(2, comprador.getNombre());
            statement.setString(3, comprador.getCorreo());
            statement.executeUpdate();
        }
    }

    private void insertarOrden(Connection connection, OrdenFabricacion solicitud)
            throws SQLException {
        String sql = """
                INSERT INTO orden_fabricacion
                    (codigo, descripcion, cantidad, estado, tipo, comprador_codigo)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            prepararOrden(statement, solicitud);
            statement.executeUpdate();
        }
    }

    private void actualizarOrden(Connection connection, OrdenFabricacion solicitud)
            throws SQLException {
        String sql = """
                UPDATE orden_fabricacion
                SET descripcion = ?, cantidad = ?, estado = ?, tipo = ?, comprador_codigo = ?
                WHERE codigo = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, solicitud.getDescripcion());
            statement.setInt(2, solicitud.getCantidad());
            statement.setString(3, solicitud.getEstado());
            statement.setString(4, tipoDb(solicitud));
            statement.setString(5, solicitud.getComprador().getCodigo());
            statement.setString(6, solicitud.getCodigo());
            if (statement.executeUpdate() == 0) {
                throw new SQLException("La solicitud ya no existe: " + solicitud.getCodigo());
            }
        }
    }

    private void prepararOrden(PreparedStatement statement, OrdenFabricacion solicitud)
            throws SQLException {
        statement.setString(1, solicitud.getCodigo());
        statement.setString(2, solicitud.getDescripcion());
        statement.setInt(3, solicitud.getCantidad());
        statement.setString(4, solicitud.getEstado());
        statement.setString(5, tipoDb(solicitud));
        statement.setString(6, solicitud.getComprador().getCodigo());
    }

    private void reemplazarDetalle(Connection connection, OrdenFabricacion solicitud)
            throws SQLException {
        try (PreparedStatement borrarRepisa =
                     connection.prepareStatement("DELETE FROM detalle_repisa WHERE orden_codigo = ?");
             PreparedStatement borrarCaja =
                     connection.prepareStatement("DELETE FROM detalle_caja WHERE orden_codigo = ?")) {
            borrarRepisa.setString(1, solicitud.getCodigo());
            borrarRepisa.executeUpdate();
            borrarCaja.setString(1, solicitud.getCodigo());
            borrarCaja.executeUpdate();
        }

        if (solicitud instanceof Repisa repisa) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO detalle_repisa (orden_codigo, largo, madera) VALUES (?, ?, ?)")) {
                statement.setString(1, solicitud.getCodigo());
                statement.setInt(2, repisa.getLargo());
                statement.setString(3, repisa.getMadera());
                statement.executeUpdate();
            }
        } else if (solicitud instanceof Caja caja) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO detalle_caja (orden_codigo, tamano, acabado) VALUES (?, ?, ?)")) {
                statement.setString(1, solicitud.getCodigo());
                statement.setString(2, caja.getTamano());
                statement.setString(3, caja.getAcabado());
                statement.executeUpdate();
            }
        } else {
            throw new IllegalArgumentException("Tipo de solicitud no reconocido.");
        }
    }

    @Override
    public void eliminarSolicitud(String codigo) {
        try (Connection connection = ConexionBD.abrirConexion()) {
            connection.setAutoCommit(false);
            try {
                borrarDetalle(connection, "detalle_repisa", codigo);
                borrarDetalle(connection, "detalle_caja", codigo);
                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM orden_fabricacion WHERE codigo = ?")) {
                    statement.setString(1, codigo);
                    if (statement.executeUpdate() == 0) {
                        throw new SQLException("La solicitud ya no existe: " + codigo);
                    }
                }
                connection.commit();
            } catch (SQLException exception) {
                rollback(connection, exception);
                throw new RepositorioException(
                        "No se pudo eliminar la solicitud " + codigo + ".", exception);
            }
        } catch (SQLException exception) {
            throw new RepositorioException(
                    "No se pudo conectar o eliminar en la base de datos madera_viva.",
                    exception);
        }
    }

    private void borrarDetalle(Connection connection, String tabla, String codigo)
            throws SQLException {
        String sql = "DELETE FROM " + tabla + " WHERE orden_codigo = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, codigo);
            statement.executeUpdate();
        }
    }

    private void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            original.addSuppressed(rollbackException);
        }
    }

    private String tipoDb(OrdenFabricacion solicitud) {
        return solicitud instanceof Repisa ? "REPISA" : "CAJA";
    }
}
