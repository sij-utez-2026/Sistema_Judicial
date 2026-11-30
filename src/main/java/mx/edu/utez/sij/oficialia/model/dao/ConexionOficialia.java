package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.io.EOFException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLNonTransientConnectionException;
import java.sql.SQLTransientConnectionException;
import java.sql.Statement;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Obtiene y valida conexiones desde ConexionBD para evitar errores transitorios
 * por sockets cerrados o pausas de red con la base remota.
 */
final class ConexionOficialia {

    private static final int MAX_INTENTOS_CONEXION = 5;
    private static final int MAX_INTENTOS_CONSULTA = 3;
    private static final int TIMEOUT_RED_MS = 8_000;

    private static final Executor TIMEOUT_EXECUTOR = Executors.newCachedThreadPool(r -> {
        Thread hilo = new Thread(r, "oficialia-jdbc-timeout");
        hilo.setDaemon(true);
        return hilo;
    });

    @FunctionalInterface
    interface SqlAccion<T> {
        T ejecutar(Connection con) throws SQLException;
    }

    private ConexionOficialia() {
    }

    static Connection obtener() throws SQLException {
        SQLException ultimoError = null;
        for (int intento = 0; intento < MAX_INTENTOS_CONEXION; intento++) {
            Connection con = ConexionBD.obtener();
            aplicarTimeout(con);
            try (Statement st = con.createStatement()) {
                st.execute("SELECT 1");
                return con;
            } catch (SQLException e) {
                ultimoError = e;
                cerrarSinFallo(con);
            }
        }
        throw ultimoError != null ? ultimoError : new SQLException("No se pudo obtener una conexión activa.");
    }

    static <T> T ejecutar(SqlAccion<T> accion) throws SQLException {
        SQLException ultimoError = null;
        for (int intento = 0; intento < MAX_INTENTOS_CONSULTA; intento++) {
            Connection con = obtener();
            try (con) {
                return accion.ejecutar(con);
            } catch (SQLException e) {
                ultimoError = e;
                cerrarSinFallo(con);
                if (!esErrorDeConexion(e) || intento + 1 >= MAX_INTENTOS_CONSULTA) {
                    throw e;
                }
            }
        }
        throw ultimoError != null ? ultimoError : new SQLException("No se pudo completar la consulta.");
    }

    private static void aplicarTimeout(Connection con) {
        try {
            con.setNetworkTimeout(TIMEOUT_EXECUTOR, TIMEOUT_RED_MS);
        } catch (SQLException | AbstractMethodError ignored) {
        }
    }

    private static void cerrarSinFallo(Connection con) {
        try {
            con.close();
        } catch (SQLException ignored) {
        }
    }

    private static boolean esErrorDeConexion(Throwable error) {
        Throwable actual = error;
        int profundidad = 0;
        while (actual != null && profundidad < 10) {
            if (actual instanceof SQLTransientConnectionException
                    || actual instanceof SQLNonTransientConnectionException
                    || actual instanceof SocketException
                    || actual instanceof SocketTimeoutException
                    || actual instanceof EOFException
                    || actual.getClass().getSimpleName().contains("CommunicationsException")) {
                return true;
            }
            if (actual instanceof SQLException sqlEx) {
                String estado = sqlEx.getSQLState();
                if (estado != null && estado.startsWith("08")) {
                    return true;
                }
            }
            actual = actual.getCause();
            profundidad++;
        }
        return false;
    }
}
