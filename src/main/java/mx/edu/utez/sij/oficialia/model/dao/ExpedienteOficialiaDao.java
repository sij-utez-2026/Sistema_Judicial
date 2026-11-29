package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.oficialia.model.ExpedienteOficialia;
import mx.edu.utez.sij.oficialia.model.SalaDisponible;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para consultar expedientes generados por Oficialía de Partes
 * y gestionar su turno a Segunda Instancia.
 */
public class ExpedienteOficialiaDao {

    private static final String BASE_SELECT =
            "SELECT e.num_expediente, e.folio, "
            + "DATE_FORMAT(e.fecha_creacion, '%d/%m/%Y %H:%i') AS fecha_texto, "
            + "e.estado, e.clasificacion, e.id_mesa, COALESCE(ma.nombre_mesa, '') AS nombre_mesa, "
            + "d.id_materia, COALESCE(m.nombre, '') AS materia, "
            + "j.id_distrito, COALESCE(j.nombre, '') AS juzgado, d.descripcion, "
            + "pd.nombre AS nom_dem, pd.apellido_paterno AS pat_dem, pd.apellido_materno AS mat_dem, "
            + "pd.rfc AS rfc_dem, pd.curp AS curp_dem, "
            + "pdd.nombre AS nom_ddo, pdd.apellido_paterno AS pat_ddo, pdd.apellido_materno AS mat_ddo, "
            + "pdd.rfc AS rfc_ddo, pdd.curp AS curp_ddo, "
            + "si.id_segunda_instancia, COALESCE(s.nombre, '') AS sala_segunda, si.estado AS estado_segunda, "
            + "DATE_FORMAT(si.fecha_registro, '%d/%m/%Y %H:%i') AS fecha_segunda "
            + "FROM expediente_Ofc e "
            + "JOIN demanda_Ofc d ON d.folio = e.folio "
            + "LEFT JOIN materia_Ofc m ON m.id_materia = d.id_materia "
            + "LEFT JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia "
            + "LEFT JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado "
            + "LEFT JOIN mesa_audiencia_Aud ma ON ma.id_mesa = e.id_mesa "
            + "LEFT JOIN persona_Ofc pd ON pd.id_persona = d.id_demandante "
            + "LEFT JOIN persona_Ofc pdd ON pdd.id_persona = d.id_demandado "
            + "LEFT JOIN segunda_instancia_Ofc si ON si.num_expediente = e.num_expediente "
            + "LEFT JOIN sala_Seg s ON s.id_sala = si.id_sala ";

    public List<ExpedienteOficialia> listarExpedientes(String claveOficialia, String q, String estado) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        Integer idOficialia = parsearInt(claveOficialia);
        if (idOficialia != null) {
            sql.append("AND d.id_oficialia = ? ");
            params.add(idOficialia);
        }
        if (q != null && !q.isBlank()) {
            sql.append("AND (UPPER(e.num_expediente) LIKE UPPER(?) OR UPPER(e.folio) LIKE UPPER(?)) ");
            String pattern = "%" + q.trim() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        if (estado != null && !estado.isBlank()
                && ("ACTIVA".equalsIgnoreCase(estado) || "CONCLUIDA".equalsIgnoreCase(estado))) {
            sql.append("AND e.estado = ? ");
            params.add(estado.toUpperCase());
        }
        sql.append("ORDER BY e.fecha_creacion DESC, e.num_expediente DESC");

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<ExpedienteOficialia> lista = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        ps.setObject(i + 1, params.get(i));
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            lista.add(mapearExpediente(rs));
                        }
                    }
                }
                return lista;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar los expedientes de oficialía.", e);
        }
    }

    public ExpedienteOficialia buscarPorNumero(String numExpediente, String claveOficialia) {
        if (numExpediente == null || numExpediente.isBlank()) {
            return null;
        }
        Integer idOficialia = parsearInt(claveOficialia);
        StringBuilder sql = new StringBuilder(BASE_SELECT)
                .append("WHERE UPPER(e.num_expediente) = UPPER(?) ");
        if (idOficialia != null) {
            sql.append("AND d.id_oficialia = ? ");
        }
        sql.append("ORDER BY si.id_segunda_instancia DESC LIMIT 1");

        try {
            return ConexionOficialia.ejecutar(con -> {
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    ps.setString(1, numExpediente.trim());
                    if (idOficialia != null) {
                        ps.setInt(2, idOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return mapearExpediente(rs);
                        }
                    }
                }
                return null;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar el expediente " + numExpediente, e);
        }
    }

    public List<SalaDisponible> listarSalasActivas(String claveDistrito) {
        int idDistrito = parsearInt(claveDistrito) != null ? parsearInt(claveDistrito) : 0;
        String sql = "SELECT s.id_sala, s.nombre, COALESCE(s.direccion, '') AS direccion, "
                + "s.clave_distrito, COALESCE(di.nombre, '') AS distrito "
                + "FROM sala_Seg s "
                + "LEFT JOIN distrito_Ofc di ON di.id_distrito = s.clave_distrito "
                + "WHERE s.estatus = TRUE "
                + "ORDER BY CASE WHEN s.clave_distrito = ? THEN 0 ELSE 1 END, s.nombre ASC";

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<SalaDisponible> salas = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idDistrito);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            salas.add(new SalaDisponible(
                                    rs.getLong("id_sala"),
                                    rs.getString("nombre"),
                                    rs.getString("direccion"),
                                    String.valueOf(rs.getInt("clave_distrito")),
                                    rs.getString("distrito")
                            ));
                        }
                    }
                }
                return salas;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar las salas activas de segunda instancia.", e);
        }
    }

    public String enviarASegundaInstancia(String numExpediente, long idSala, String claveOficialia, Long idUsuario) {
        if (numExpediente == null || numExpediente.isBlank()) {
            return "Captura el número de expediente.";
        }
        if (idSala <= 0) {
            return "Selecciona una sala de segunda instancia.";
        }
        Integer idOficialia = parsearInt(claveOficialia);

        try (Connection con = ConexionOficialia.obtener()) {
            con.setAutoCommit(false);
            try {
                String estadoActual = null;
                String sqlExp = "SELECT e.num_expediente, e.estado "
                        + "FROM expediente_Ofc e "
                        + "JOIN demanda_Ofc d ON d.folio = e.folio "
                        + "WHERE UPPER(e.num_expediente) = UPPER(?) "
                        + (idOficialia != null ? "AND d.id_oficialia = ? " : "")
                        + "FOR UPDATE";

                String numReal = null;
                try (PreparedStatement ps = con.prepareStatement(sqlExp)) {
                    ps.setString(1, numExpediente.trim());
                    if (idOficialia != null) {
                        ps.setInt(2, idOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            numReal = rs.getString("num_expediente");
                            estadoActual = rs.getString("estado");
                        }
                    }
                }

                if (numReal == null) {
                    con.rollback();
                    return "No se encontró el expediente especificado en esta oficialía.";
                }
                if (!"CONCLUIDA".equalsIgnoreCase(estadoActual)) {
                    con.rollback();
                    return "El expediente " + numReal + " se encuentra en estado " + estadoActual
                            + ". Solo los expedientes con estado CONCLUIDA pueden turnarse a segunda instancia.";
                }

                try (PreparedStatement psDup = con.prepareStatement(
                        "SELECT id_segunda_instancia FROM segunda_instancia_Ofc WHERE num_expediente = ? LIMIT 1")) {
                    psDup.setString(1, numReal);
                    try (ResultSet rs = psDup.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return "El expediente " + numReal + " ya fue turnado a segunda instancia.";
                        }
                    }
                }

                try (PreparedStatement psSala = con.prepareStatement(
                        "SELECT id_sala FROM sala_Seg WHERE id_sala = ? AND estatus = TRUE LIMIT 1")) {
                    psSala.setLong(1, idSala);
                    try (ResultSet rs = psSala.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return "La sala seleccionada no existe o no está activa.";
                        }
                    }
                }

                int idSegunda;
                try (PreparedStatement psIns = con.prepareStatement(
                        "INSERT INTO segunda_instancia_Ofc (num_expediente, id_sala, fecha_registro, estado) "
                                + "VALUES (?, ?, NOW(), 'ENVIADA')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    psIns.setString(1, numReal);
                    psIns.setLong(2, idSala);
                    psIns.executeUpdate();
                    try (ResultSet keys = psIns.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se generó el identificador de segunda instancia.");
                        }
                        idSegunda = keys.getInt(1);
                    }
                }

                String jsonNuevo = "{\"num_expediente\":\"" + DemandaDao.escaparJson(numReal)
                        + "\",\"id_sala\":" + idSala + ",\"estado\":\"ENVIADA\"}";
                try (PreparedStatement psBit = con.prepareStatement(
                        "INSERT INTO bitacora_Ofc (fecha_hora, fuente, nombre_tabla, operacion, id_registro, "
                                + "id_usuario_aplicacion, datos_nuevos) VALUES (NOW(), 'APLICACION', ?, 'INSERT', ?, ?, ?)")) {
                    psBit.setString(1, "segunda_instancia_Ofc");
                    psBit.setString(2, String.valueOf(idSegunda));
                    if (idUsuario != null && idUsuario > 0) {
                        psBit.setLong(3, idUsuario);
                    } else {
                        psBit.setNull(3, Types.INTEGER);
                    }
                    psBit.setString(4, jsonNuevo);
                    psBit.executeUpdate();
                }

                con.commit();
                return null;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al enviar el expediente a segunda instancia.", e);
        }
    }

    private ExpedienteOficialia mapearExpediente(ResultSet rs) throws SQLException {
        ExpedienteOficialia exp = new ExpedienteOficialia();
        exp.setNumExpediente(rs.getString("num_expediente"));
        exp.setFolio(rs.getString("folio"));
        exp.setFechaTexto(rs.getString("fecha_texto"));
        exp.setEstado(rs.getString("estado"));
        exp.setClasificacion(rs.getString("clasificacion"));
        exp.setIdMesa(rs.getInt("id_mesa"));
        exp.setNombreMesa(rs.getString("nombre_mesa"));
        exp.setClaveMateria(String.valueOf(rs.getInt("id_materia")));
        exp.setMateria(rs.getString("materia"));
        exp.setClaveDistrito(String.valueOf(rs.getInt("id_distrito")));
        exp.setJuzgado(rs.getString("juzgado"));
        exp.setDescripcion(rs.getString("descripcion"));

        exp.setDemandante(formatearParte(
                rs.getString("nom_dem"), rs.getString("pat_dem"), rs.getString("mat_dem"),
                rs.getString("rfc_dem"), rs.getString("curp_dem")));
        exp.setDemandado(formatearParte(
                rs.getString("nom_ddo"), rs.getString("pat_ddo"), rs.getString("mat_ddo"),
                rs.getString("rfc_ddo"), rs.getString("curp_ddo")));

        long idSeg = rs.getLong("id_segunda_instancia");
        if (!rs.wasNull()) {
            exp.setSegundaInstanciaId(idSeg);
            exp.setSalaSegunda(rs.getString("sala_segunda"));
            exp.setEstadoSegunda(rs.getString("estado_segunda"));
            exp.setFechaSegundaTexto(rs.getString("fecha_segunda"));
        }
        return exp;
    }

    private String formatearParte(String nombre, String pat, String mat, String rfc, String curp) {
        StringBuilder sb = new StringBuilder();
        if (nombre != null && !nombre.isBlank()) sb.append(nombre.trim());
        if (pat != null && !pat.isBlank()) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(pat.trim());
        }
        if (mat != null && !mat.isBlank()) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(mat.trim());
        }
        if (!sb.isEmpty()) return sb.toString();
        if (curp != null && !curp.isBlank() && rfc != null && !rfc.isBlank()) return rfc + " / " + curp;
        if (curp != null && !curp.isBlank()) return curp;
        if (rfc != null && !rfc.isBlank()) return rfc;
        return "Sin especificar";
    }

    private Integer parsearInt(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
