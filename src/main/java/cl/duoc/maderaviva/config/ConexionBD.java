package cl.duoc.maderaviva.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/madera_viva?serverTimezone=America/Santiago&useSSL=false&allowPublicKeyRetrieval=true";

    private ConexionBD() {
    }

    public static Connection abrirConexion() throws SQLException {
        String url = setting("MADERAVIVA_DB_URL", DEFAULT_URL);
        String user = setting("MADERAVIVA_DB_USER", "root");
        String password = setting("MADERAVIVA_DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null ? defaultValue : value;
    }
}
