package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.oficialia.model.dao.ConexionOficialia.CatalogoEstado;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para la regla de bloqueo al desactivar catálogos con demandas activas.
 */
class CatalogoEstadoTest {

    @Test
    void bloqueaDesactivarCadaCatalogoCuandoTieneDemandasActivas() throws SQLException {
        for (CatalogoEstado catalogo : CatalogoEstado.values()) {
            JdbcGrabador jdbc = new JdbcGrabador("ACTIVO", true);
            String error = ConexionOficialia.alternarEstadoCatalogo(jdbc.conexion(), catalogo, 7);

            assertNotNull(error, "Debió bloquear la desactivación de " + catalogo);
            assertTrue(error.contains("demandas o expedientes activos"));
            assertTrue(jdbc.updatesEjecutados.isEmpty(), "No debió ejecutar UPDATE para " + catalogo);
            assertTrue(jdbc.sqlsEjecutados.stream().anyMatch(sql -> sql.contains("expediente_Ofc")
                    && sql.contains("PENDIENTE")
                    && sql.contains("PROCEDENTE")
                    && sql.contains("ACTIVA")));
        }
    }

    @Test
    void permiteDesactivarCuandoNoHayDemandasActivas() throws SQLException {
        for (CatalogoEstado catalogo : CatalogoEstado.values()) {
            JdbcGrabador jdbc = new JdbcGrabador("ACTIVO", false);
            String error = ConexionOficialia.alternarEstadoCatalogo(jdbc.conexion(), catalogo, 5);

            assertNull(error, "Debió permitir desactivar " + catalogo + " sin demandas activas");
            assertEquals(List.of("INACTIVO"), jdbc.updatesEjecutados);
        }
    }

    @Test
    void permiteReactivarAunqueExistanDemandasActivas() throws SQLException {
        JdbcGrabador jdbc = new JdbcGrabador("INACTIVO", true);
        String error = ConexionOficialia.alternarEstadoCatalogo(jdbc.conexion(), CatalogoEstado.OFICIALIA, 3);

        assertNull(error);
        assertEquals(List.of("ACTIVO"), jdbc.updatesEjecutados);
        assertEquals(2, jdbc.sqlsEjecutados.size(), "Al activar no necesita consultar demandas activas");
    }

    @Test
    void retornaErrorCuandoElRegistroNoExiste() throws SQLException {
        JdbcGrabador jdbc = new JdbcGrabador(null, false);
        String error = ConexionOficialia.alternarEstadoCatalogo(jdbc.conexion(), CatalogoEstado.DISTRITO, 99);

        assertEquals("No se encontró el distrito especificado.", error);
        assertTrue(jdbc.updatesEjecutados.isEmpty());
    }

    @Test
    void validaClavesInvalidasAntesDeAbrirConexion() {
        assertEquals("No se encontró el distrito especificado.", new DistritoDao().toggleEstado(""));
        assertEquals("No se encontró el juzgado especificado.", new JuzgadoDao().toggleEstado("abc"));
        assertEquals("No se encontró la oficialía especificada.", new OficialiaDao().toggleEstado(null));
        assertEquals("No se encontró la materia especificada.", new MateriaDao().toggleEstado(" "));
    }

    private static final class JdbcGrabador {
        private final String estadoActual;
        private final boolean hayDemandasActivas;
        private final List<String> sqlsEjecutados = new ArrayList<>();
        private final List<String> updatesEjecutados = new ArrayList<>();

        private JdbcGrabador(String estadoActual, boolean hayDemandasActivas) {
            this.estadoActual = estadoActual;
            this.hayDemandasActivas = hayDemandasActivas;
        }

        private Connection conexion() {
            return (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    (proxy, method, args) -> {
                        if ("prepareStatement".equals(method.getName())) {
                            String sql = (String) args[0];
                            sqlsEjecutados.add(sql);
                            return statement(sql);
                        }
                        if ("close".equals(method.getName())) {
                            return null;
                        }
                        throw new UnsupportedOperationException(method.getName());
                    }
            );
        }

        private PreparedStatement statement(String sql) {
            String[] primerParametro = new String[1];
            return (PreparedStatement) Proxy.newProxyInstance(
                    PreparedStatement.class.getClassLoader(),
                    new Class<?>[]{PreparedStatement.class},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "setString" -> {
                            if ((int) args[0] == 1) {
                                primerParametro[0] = (String) args[1];
                            }
                            yield null;
                        }
                        case "setInt" -> null;
                        case "executeQuery" -> resultSet(sql);
                        case "executeUpdate" -> {
                            updatesEjecutados.add(primerParametro[0]);
                            yield 1;
                        }
                        case "close" -> null;
                        default -> throw new UnsupportedOperationException(method.getName());
                    }
            );
        }

        private ResultSet resultSet(String sql) {
            boolean[] consumido = new boolean[1];
            boolean esConsultaEstado = sql.startsWith("SELECT estado");
            return (ResultSet) Proxy.newProxyInstance(
                    ResultSet.class.getClassLoader(),
                    new Class<?>[]{ResultSet.class},
                    (proxy, method, args) -> switch (method.getName()) {
                        case "next" -> {
                            if (consumido[0]) {
                                yield false;
                            }
                            consumido[0] = true;
                            yield esConsultaEstado ? estadoActual != null : hayDemandasActivas;
                        }
                        case "getString" -> estadoActual;
                        case "close" -> null;
                        default -> throw new UnsupportedOperationException(method.getName());
                    }
            );
        }
    }
}
