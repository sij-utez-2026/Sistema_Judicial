package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.io.EOFException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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

    private static final String CONDICION_DEMANDA_ACTIVA =
            "(d.estado = 'PENDIENTE' OR (d.estado = 'PROCEDENTE' AND (e.num_expediente IS NULL OR e.estado = 'ACTIVA')))";

    /**
     * Reglas de bloqueo para desactivar catálogos administrativos de Oficialía
     * cuando aún existen demandas pendientes o expedientes activos asociados.
     */
    enum CatalogoEstado {
        DISTRITO(
                "distrito_Ofc",
                "id_distrito",
                "JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia "
                        + "JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado "
                        + "WHERE j.id_distrito = ?",
                "No se encontró el distrito especificado.",
                "No se puede desactivar el distrito porque tiene un juzgado con una oficialía que tiene demandas o expedientes activos.",
                "No se pudo cambiar el estado del distrito"
        ),
        JUZGADO(
                "juzgado_Ofc",
                "id_juzgado",
                "JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia "
                        + "WHERE o.id_juzgado = ?",
                "No se encontró el juzgado especificado.",
                "No se puede desactivar el juzgado porque tiene una oficialía con demandas o expedientes activos.",
                "No se pudo cambiar el estado del juzgado"
        ),
        OFICIALIA(
                "oficialia_Ofc",
                "id_oficialia",
                "WHERE d.id_oficialia = ?",
                "No se encontró la oficialía especificada.",
                "No se puede desactivar la oficialía porque tiene demandas o expedientes activos.",
                "No se pudo cambiar el estado de la oficialía"
        ),
        MATERIA(
                "materia_Ofc",
                "id_materia",
                "WHERE d.id_materia = ?",
                "No se encontró la materia especificada.",
                "No se puede desactivar la materia porque tiene demandas o expedientes activos.",
                "No se pudo cambiar el estado de la materia"
        );

        private final String tabla;
        private final String columnaId;
        private final String filtroDemandasActivas;
        private final String mensajeNoEncontrado;
        private final String mensajeConDemandas;
        private final String mensajeErrorSql;

        CatalogoEstado(String tabla, String columnaId, String filtroDemandasActivas,
                       String mensajeNoEncontrado, String mensajeConDemandas, String mensajeErrorSql) {
            this.tabla = tabla;
            this.columnaId = columnaId;
            this.filtroDemandasActivas = filtroDemandasActivas;
            this.mensajeNoEncontrado = mensajeNoEncontrado;
            this.mensajeConDemandas = mensajeConDemandas;
            this.mensajeErrorSql = mensajeErrorSql;
        }
    }

    /**
     * Alterna el estado ACTIVO/INACTIVO de un catálogo; al intentar desactivar,
     * bloquea la operación si existen demandas pendientes o expedientes activos.
     */
    static String alternarEstadoCatalogo(CatalogoEstado catalogo, int id) {
        try {
            return ejecutar(con -> alternarEstadoCatalogo(con, catalogo, id));
        } catch (SQLException e) {
            throw new IllegalStateException(catalogo.mensajeErrorSql, e);
        }
    }

    static String alternarEstadoCatalogo(Connection con, CatalogoEstado catalogo, int id) throws SQLException {
        String sqlEstado = "SELECT estado FROM " + catalogo.tabla + " WHERE " + catalogo.columnaId + " = ?";
        String sqlDemandas = "SELECT 1 FROM demanda_Ofc d "
                + "LEFT JOIN expediente_Ofc e ON e.folio = d.folio "
                + catalogo.filtroDemandasActivas
                + " AND " + CONDICION_DEMANDA_ACTIVA
                + " LIMIT 1";
        String sqlUpdate = "UPDATE " + catalogo.tabla + " SET estado = ? WHERE " + catalogo.columnaId + " = ?";

        String estadoActual = null;
        try (PreparedStatement ps = con.prepareStatement(sqlEstado)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    estadoActual = rs.getString("estado");
                }
            }
        }
        if (estadoActual == null) {
            return catalogo.mensajeNoEncontrado;
        }
        boolean activo = "ACTIVO".equalsIgnoreCase(estadoActual);
        if (activo) {
            try (PreparedStatement psDem = con.prepareStatement(sqlDemandas)) {
                psDem.setInt(1, id);
                try (ResultSet rsDem = psDem.executeQuery()) {
                    if (rsDem.next()) {
                        return catalogo.mensajeConDemandas;
                    }
                }
            }
        }
        String nuevoEstado = activo ? "INACTIVO" : "ACTIVO";
        try (PreparedStatement psUpd = con.prepareStatement(sqlUpdate)) {
            psUpd.setString(1, nuevoEstado);
            psUpd.setInt(2, id);
            psUpd.executeUpdate();
        }
        return null;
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
