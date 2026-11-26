package mx.edu.utez.sij.oficialia.model.dao;

import mx.edu.utez.sij.nucleo.bd.ConexionBD;
import mx.edu.utez.sij.oficialia.model.Demanda;
import mx.edu.utez.sij.oficialia.model.DocumentoDemanda;
import mx.edu.utez.sij.oficialia.model.MesaDisponible;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.Persona;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * DAO operativo para la recepción, búsqueda, validación de duplicidad
 * y dictamen de procedencia de demandas en Oficialía de Partes.
 */
public class DemandaDao {

    public static final int MAX_BYTES_BLOB = 65535;

    private static final String SELECT_BASE =
            "SELECT d.folio, d.clave_materia, COALESCE(m.nombre, '') AS materia, "
            + "d.descripcion, d.clave_oficialia, COALESCE(o.nombre, '') AS oficialia, "
            + "COALESCE(j.clave_juzgado, '') AS clave_juzgado, COALESCE(j.nombre, '') AS juzgado, "
            + "DATE_FORMAT(d.fecha_recepcion, '%d/%m/%Y %H:%i') AS fecha_texto, d.estado, "
            + "pd.id_persona AS id_dem, pd.tipo_persona AS tipo_dem, pd.nombre AS nom_dem, "
            + "pd.apellido_paterno AS pat_dem, pd.apellido_materno AS mat_dem, "
            + "pd.rfc AS rfc_dem, pd.curp AS curp_dem, "
            + "pdd.id_persona AS id_ddo, pdd.tipo_persona AS tipo_ddo, pdd.nombre AS nom_ddo, "
            + "pdd.apellido_paterno AS pat_ddo, pdd.apellido_materno AS mat_ddo, "
            + "pdd.rfc AS rfc_ddo, pdd.curp AS curp_ddo, "
            + "e.num_expediente, e.estado AS estado_expediente, COALESCE(ma.nombre_mesa, '') AS nombre_mesa, "
            + "(SELECT b.datos_nuevos FROM bitacora_Ofc b "
            + "  WHERE b.nombre_tabla = 'demanda_Ofc' AND b.operacion = 'INSERT' AND b.id_registro = d.folio "
            + "  ORDER BY b.id_bitacora DESC LIMIT 1) AS bitacora_alta, "
            + "(SELECT b2.datos_nuevos FROM bitacora_Ofc b2 "
            + "  WHERE b2.nombre_tabla = 'demanda_Ofc' AND b2.operacion = 'UPDATE' AND b2.id_registro = d.folio "
            + "  ORDER BY b2.id_bitacora DESC LIMIT 1) AS bitacora_update "
            + "FROM demanda_Ofc d "
            + "LEFT JOIN materia_Ofc m ON m.clave_materia = d.clave_materia "
            + "LEFT JOIN oficialia_Ofc o ON o.clave_oficialia = d.clave_oficialia "
            + "LEFT JOIN juzgado_Ofc j ON j.clave_juzgado = o.clave_juzgado "
            + "LEFT JOIN persona_Ofc pd ON pd.id_persona = d.id_demandante "
            + "LEFT JOIN persona_Ofc pdd ON pdd.id_persona = d.id_demandado "
            + "LEFT JOIN expediente_Ofc e ON e.folio = d.folio "
            + "LEFT JOIN mesa_audiencia_Aud ma ON ma.id_mesa = e.id_mesa ";

    public Oficialia obtenerOficialiaPorUsuario(long idUsuario) {
        String sqlAsignada =
                "SELECT o.clave_oficialia, o.nombre, o.estado, o.clave_juzgado, "
                + "COALESCE(j.nombre, '') AS juzgado, COALESCE(di.nombre, '') AS distrito "
                + "FROM oficialia_personal_Ofc op "
                + "JOIN oficialia_Ofc o ON o.clave_oficialia = op.clave_oficialia "
                + "LEFT JOIN juzgado_Ofc j ON j.clave_juzgado = o.clave_juzgado "
                + "LEFT JOIN distrito_Ofc di ON di.clave_distrito = j.clave_distrito "
                + "WHERE op.id_usuario = ? AND o.estado = 'ACTIVO' "
                + "ORDER BY op.id_op_trabajador ASC LIMIT 1";

        String sqlFallback =
                "SELECT o.clave_oficialia, o.nombre, o.estado, o.clave_juzgado, "
                + "COALESCE(j.nombre, '') AS juzgado, COALESCE(di.nombre, '') AS distrito "
                + "FROM oficialia_Ofc o "
                + "LEFT JOIN juzgado_Ofc j ON j.clave_juzgado = o.clave_juzgado "
                + "LEFT JOIN distrito_Ofc di ON di.clave_distrito = j.clave_distrito "
                + "WHERE o.estado = 'ACTIVO' "
                + "ORDER BY o.clave_oficialia ASC LIMIT 1";

        try (Connection con = ConexionBD.obtener()) {
            try (PreparedStatement ps = con.prepareStatement(sqlAsignada)) {
                ps.setLong(1, idUsuario);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearOficialia(rs);
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlFallback);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOficialia(rs);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo obtener la oficialía asignada al usuario.", e);
        }
        return null;
    }

    public int[] contarResumen(String claveOficialia) {
        int[] totales = new int[3];
        String filtroDem = (claveOficialia != null && !claveOficialia.isBlank()) ? " WHERE d.clave_oficialia = ?" : "";
        String sqlDem = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(CASE WHEN d.estado = 'PENDIENTE' THEN 1 ELSE 0 END), 0) AS pendientes "
                + "FROM demanda_Ofc d" + filtroDem;
        String sqlSeg = "SELECT COUNT(*) AS total_seg "
                + "FROM segunda_instancia_Ofc si "
                + "JOIN expediente_Ofc e ON e.num_expediente = si.num_expediente "
                + "JOIN demanda_Ofc d ON d.folio = e.folio" + filtroDem;

        try (Connection con = ConexionBD.obtener()) {
            try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                if (!filtroDem.isEmpty()) {
                    ps.setString(1, claveOficialia);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totales[0] = rs.getInt("total");
                        totales[1] = rs.getInt("pendientes");
                    }
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlSeg)) {
                if (!filtroDem.isEmpty()) {
                    ps.setString(1, claveOficialia);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        totales[2] = rs.getInt("total_seg");
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo obtener el resumen operativo de Oficialía.", e);
        }
        return totales;
    }

    public List<Demanda> buscarDuplicados(String claveMateria, Persona demandante, Persona demandado) {
        List<Demanda> coincidencias = new ArrayList<>();
        if (claveMateria == null || claveMateria.isBlank()) {
            return coincidencias;
        }

        Set<String> nombres = new LinkedHashSet<>();
        Set<String> rfcs = new LinkedHashSet<>();
        Set<String> curps = new LinkedHashSet<>();
        recolectarCriterios(demandante, nombres, rfcs, curps);
        recolectarCriterios(demandado, nombres, rfcs, curps);

        if (nombres.isEmpty() && rfcs.isEmpty() && curps.isEmpty()) {
            return coincidencias;
        }

        StringBuilder sql = new StringBuilder(SELECT_BASE)
                .append("WHERE d.clave_materia = ? AND (");
        List<Object> params = new ArrayList<>();
        params.add(claveMateria.trim());

        List<String> condiciones = new ArrayList<>();
        for (String nom : nombres) {
            String exprDem = "LOWER(TRIM(CONCAT_WS(' ', NULLIF(TRIM(pd.nombre), ''), "
                    + "NULLIF(TRIM(pd.apellido_paterno), ''), NULLIF(TRIM(pd.apellido_materno), ''))))";
            String exprDdo = "LOWER(TRIM(CONCAT_WS(' ', NULLIF(TRIM(pdd.nombre), ''), "
                    + "NULLIF(TRIM(pdd.apellido_paterno), ''), NULLIF(TRIM(pdd.apellido_materno), ''))))";
            condiciones.add("(" + exprDem + " = ? OR " + exprDdo + " = ?)");
            params.add(nom);
            params.add(nom);
        }
        for (String rfc : rfcs) {
            condiciones.add("(UPPER(TRIM(pd.rfc)) = ? OR UPPER(TRIM(pdd.rfc)) = ?)");
            params.add(rfc);
            params.add(rfc);
        }
        for (String curp : curps) {
            condiciones.add("(UPPER(TRIM(pd.curp)) = ? OR UPPER(TRIM(pdd.curp)) = ?)");
            params.add(curp);
            params.add(curp);
        }

        sql.append(String.join(" OR ", condiciones))
                .append(") ORDER BY d.fecha_recepcion DESC, d.folio DESC LIMIT 10");

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    coincidencias.add(mapearDemanda(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al verificar posible duplicidad de demandas.", e);
        }
        return coincidencias;
    }

    public String registrar(Demanda demanda, Persona demandante, Persona demandado,
                            List<byte[]> archivos, Long idUsuario) {
        if (archivos != null) {
            for (byte[] archivo : archivos) {
                if (archivo != null && archivo.length > MAX_BYTES_BLOB) {
                    throw new IllegalArgumentException(
                            "Uno de los documentos PDF supera el límite de 64 KB soportado por la columna BLOB.");
                }
            }
        }

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                String claveJuzgado = obtenerClaveJuzgado(con, demanda.getClaveOficialia());
                String folio = generarConsecutivo(con, "OF", "demanda_Ofc", "folio", claveJuzgado);

                Integer idDemandante = insertarPersonaSiAplica(con, demandante);
                Integer idDemandado = insertarPersonaSiAplica(con, demandado);

                String sqlDem = "INSERT INTO demanda_Ofc "
                        + "(folio, clave_materia, id_demandante, id_demandado, descripcion, clave_oficialia, fecha_recepcion, estado) "
                        + "VALUES (?, ?, ?, ?, ?, ?, NOW(), 'PENDIENTE')";
                try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                    ps.setString(1, folio);
                    ps.setString(2, demanda.getClaveMateria());
                    if (idDemandante != null) {
                        ps.setInt(3, idDemandante);
                    } else {
                        ps.setNull(3, Types.INTEGER);
                    }
                    if (idDemandado != null) {
                        ps.setInt(4, idDemandado);
                    } else {
                        ps.setNull(4, Types.INTEGER);
                    }
                    ps.setString(5, recortar(demanda.getDescripcion(), 255));
                    ps.setString(6, demanda.getClaveOficialia());
                    ps.executeUpdate();
                }

                if (archivos != null && !archivos.isEmpty()) {
                    String sqlDoc = "INSERT INTO documento_Ofc (folio, ruta_archivo) VALUES (?, ?)";
                    try (PreparedStatement psDoc = con.prepareStatement(sqlDoc)) {
                        for (byte[] contenido : archivos) {
                            if (contenido != null && contenido.length > 0) {
                                psDoc.setString(1, folio);
                                psDoc.setBytes(2, contenido);
                                psDoc.addBatch();
                            }
                        }
                        psDoc.executeBatch();
                    }
                }

                String tipoNorm = "PRIVADO".equalsIgnoreCase(demanda.getTipo()) ? "PRIVADO" : "PUBLICO";
                String jsonAlta = "{\"folio\":\"" + escaparJson(folio) + "\",\"tipo\":\"" + tipoNorm + "\"}";
                registrarBitacora(con, "demanda_Ofc", "INSERT", folio, idUsuario, null, jsonAlta);

                con.commit();
                demanda.setFolio(folio);
                return folio;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar la demanda en la base de datos.", e);
        }
    }

    public List<Demanda> listar(String claveOficialia, String folio, String tipo,
                                String estado, String claveMateria, String orden) {
        List<Demanda> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (claveOficialia != null && !claveOficialia.isBlank()) {
            sql.append("AND d.clave_oficialia = ? ");
            params.add(claveOficialia);
        }
        if (folio != null && !folio.isBlank()) {
            sql.append("AND UPPER(d.folio) LIKE UPPER(?) ");
            params.add("%" + folio.trim() + "%");
        }
        if (estado != null && !estado.isBlank()
                && ("PENDIENTE".equalsIgnoreCase(estado)
                || "PROCEDENTE".equalsIgnoreCase(estado)
                || "IMPROCEDENTE".equalsIgnoreCase(estado))) {
            sql.append("AND d.estado = ? ");
            params.add(estado.toUpperCase());
        }
        if (claveMateria != null && !claveMateria.isBlank()) {
            sql.append("AND d.clave_materia = ? ");
            params.add(claveMateria.trim());
        }
        if (tipo != null && !tipo.isBlank()
                && ("PUBLICO".equalsIgnoreCase(tipo) || "PRIVADO".equalsIgnoreCase(tipo))) {
            sql.append("AND EXISTS (SELECT 1 FROM bitacora_Ofc bt "
                    + "WHERE bt.nombre_tabla = 'demanda_Ofc' AND bt.operacion = 'INSERT' "
                    + "AND bt.id_registro = d.folio AND bt.datos_nuevos LIKE ?) ");
            params.add("%\"tipo\":\"" + tipo.toUpperCase() + "\"%");
        }

        if ("ANTIGUOS".equalsIgnoreCase(orden)) {
            sql.append("ORDER BY d.fecha_recepcion ASC, d.folio ASC");
        } else {
            sql.append("ORDER BY d.fecha_recepcion DESC, d.folio DESC");
        }

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDemanda(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar las demandas de Oficialía.", e);
        }
        return lista;
    }

    public Demanda buscarPorFolio(String folio, String claveOficialia) {
        if (folio == null || folio.isBlank()) {
            return null;
        }
        StringBuilder sql = new StringBuilder(SELECT_BASE)
                .append("WHERE UPPER(d.folio) = UPPER(?) ");
        if (claveOficialia != null && !claveOficialia.isBlank()) {
            sql.append("AND d.clave_oficialia = ? ");
        }
        sql.append("LIMIT 1");

        try (Connection con = ConexionBD.obtener()) {
            Demanda demanda = null;
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                ps.setString(1, folio.trim());
                if (claveOficialia != null && !claveOficialia.isBlank()) {
                    ps.setString(2, claveOficialia);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        demanda = mapearDemanda(rs);
                    }
                }
            }
            if (demanda != null) {
                demanda.setDocumentos(listarDocumentos(con, demanda.getFolio()));
            }
            return demanda;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar el detalle del folio " + folio, e);
        }
    }

    public DocumentoDemanda obtenerDocumento(long idDocumento, String claveOficialia) {
        StringBuilder sql = new StringBuilder(
                "SELECT doc.id_documento, doc.folio, doc.ruta_archivo, OCTET_LENGTH(doc.ruta_archivo) AS tamano "
                + "FROM documento_Ofc doc "
                + "JOIN demanda_Ofc d ON d.folio = doc.folio "
                + "WHERE doc.id_documento = ? ");
        if (claveOficialia != null && !claveOficialia.isBlank()) {
            sql.append("AND d.clave_oficialia = ? ");
        }

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            ps.setLong(1, idDocumento);
            if (claveOficialia != null && !claveOficialia.isBlank()) {
                ps.setString(2, claveOficialia);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DocumentoDemanda doc = new DocumentoDemanda(
                            rs.getLong("id_documento"),
                            rs.getString("folio"),
                            "Documento_" + rs.getLong("id_documento") + ".pdf",
                            rs.getInt("tamano")
                    );
                    doc.setContenido(rs.getBytes("ruta_archivo"));
                    return doc;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo recuperar el documento adjunto.", e);
        }
        return null;
    }

    public List<MesaDisponible> listarMesasPorMateria(String claveMateria, String claveJuzgado) {
        List<MesaDisponible> mesas = new ArrayList<>();
        if (claveMateria == null || claveMateria.isBlank()) {
            return mesas;
        }
        String sql = "SELECT ma.id_mesa, ma.nombre_mesa, ma.clave_juzgado, ma.clave_materia, "
                + "COUNT(CASE WHEN e.estado = 'ACTIVA' THEN 1 END) AS carga_activa "
                + "FROM mesa_audiencia_Aud ma "
                + "LEFT JOIN expediente_Ofc e ON e.id_mesa = ma.id_mesa "
                + "WHERE ma.clave_materia = ? "
                + "GROUP BY ma.id_mesa, ma.nombre_mesa, ma.clave_juzgado, ma.clave_materia "
                + "ORDER BY CASE WHEN ma.clave_juzgado = ? THEN 0 ELSE 1 END, carga_activa ASC, ma.id_mesa ASC";

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, claveMateria.trim());
            ps.setString(2, claveJuzgado != null ? claveJuzgado : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mesas.add(new MesaDisponible(
                            rs.getInt("id_mesa"),
                            rs.getString("nombre_mesa"),
                            rs.getString("clave_juzgado"),
                            rs.getString("clave_materia"),
                            rs.getInt("carga_activa")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar las mesas de audiencia disponibles.", e);
        }
        return mesas;
    }

    public String dictaminarProcedente(String folio, String claveOficialia, Long idMesaElegida, Long idUsuario) {
        if (folio == null || folio.isBlank()) {
            return "Folio inválido.";
        }

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                String sqlDem = "SELECT d.folio, d.clave_materia, d.clave_oficialia, d.estado, "
                        + "COALESCE(o.clave_juzgado, '') AS clave_juzgado, "
                        + "(SELECT b.datos_nuevos FROM bitacora_Ofc b "
                        + "  WHERE b.nombre_tabla = 'demanda_Ofc' AND b.operacion = 'INSERT' AND b.id_registro = d.folio "
                        + "  ORDER BY b.id_bitacora DESC LIMIT 1) AS bitacora_alta "
                        + "FROM demanda_Ofc d "
                        + "LEFT JOIN oficialia_Ofc o ON o.clave_oficialia = d.clave_oficialia "
                        + "WHERE UPPER(d.folio) = UPPER(?) "
                        + (claveOficialia != null && !claveOficialia.isBlank() ? "AND d.clave_oficialia = ? " : "")
                        + "FOR UPDATE";

                String folioReal = null;
                String claveMateria = null;
                String claveJuzgado = null;
                String estadoActual = null;
                String clasificacion = "PUBLICO";

                try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                    ps.setString(1, folio.trim());
                    if (claveOficialia != null && !claveOficialia.isBlank()) {
                        ps.setString(2, claveOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            folioReal = rs.getString("folio");
                            claveMateria = rs.getString("clave_materia");
                            claveJuzgado = rs.getString("clave_juzgado");
                            estadoActual = rs.getString("estado");
                            String tipoJson = extraerCampoJson(rs.getString("bitacora_alta"), "tipo");
                            if ("PRIVADO".equalsIgnoreCase(tipoJson)) {
                                clasificacion = "PRIVADO";
                            }
                        }
                    }
                }

                if (folioReal == null) {
                    con.rollback();
                    return "No se encontró el folio solicitado en esta oficialía.";
                }
                if (!"PENDIENTE".equalsIgnoreCase(estadoActual)) {
                    con.rollback();
                    return "La demanda ya fue dictaminada con estado " + estadoActual + ".";
                }

                List<MesaDisponible> mesas = listarMesasPorMateriaEnConexion(con, claveMateria, claveJuzgado);
                if (mesas.isEmpty()) {
                    con.rollback();
                    return "No hay mesas de audiencia registradas para la materia de esta demanda. "
                            + "Registra una mesa en Audiencias antes de marcarla como procedente.";
                }

                Integer idMesaFinal = null;
                if (idMesaElegida != null && idMesaElegida > 0) {
                    for (MesaDisponible mesa : mesas) {
                        if (mesa.getIdMesa() == idMesaElegida) {
                            idMesaFinal = mesa.getIdMesa();
                            break;
                        }
                    }
                    if (idMesaFinal == null) {
                        con.rollback();
                        return "La mesa seleccionada no corresponde a la materia de la demanda.";
                    }
                } else {
                    idMesaFinal = mesas.get(0).getIdMesa();
                }

                String numExpediente = generarConsecutivo(con, "DE", "expediente_Ofc", "num_expediente", claveJuzgado);

                try (PreparedStatement psUpd = con.prepareStatement(
                        "UPDATE demanda_Ofc SET estado = 'PROCEDENTE' WHERE folio = ?")) {
                    psUpd.setString(1, folioReal);
                    psUpd.executeUpdate();
                }

                try (PreparedStatement psExp = con.prepareStatement(
                        "INSERT INTO expediente_Ofc (num_expediente, folio, fecha_creacion, estado, clasificacion, id_mesa) "
                                + "VALUES (?, ?, NOW(), 'ACTIVA', ?, ?)")) {
                    psExp.setString(1, numExpediente);
                    psExp.setString(2, folioReal);
                    psExp.setString(3, clasificacion);
                    psExp.setInt(4, idMesaFinal);
                    psExp.executeUpdate();
                }

                registrarBitacora(con, "demanda_Ofc", "UPDATE", folioReal, idUsuario,
                        "{\"estado\":\"PENDIENTE\"}",
                        "{\"estado\":\"PROCEDENTE\",\"num_expediente\":\"" + escaparJson(numExpediente) + "\"}");
                registrarBitacora(con, "expediente_Ofc", "INSERT", numExpediente, idUsuario, null,
                        "{\"num_expediente\":\"" + escaparJson(numExpediente)
                                + "\",\"folio\":\"" + escaparJson(folioReal)
                                + "\",\"id_mesa\":" + idMesaFinal + "}");

                con.commit();
                return null;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo marcar la demanda como procedente.", e);
        }
    }

    public String dictaminarImprocedente(String folio, String claveOficialia, String motivo, Long idUsuario) {
        if (folio == null || folio.isBlank()) {
            return "Folio inválido.";
        }
        if (motivo == null || motivo.isBlank()) {
            return "Debes ingresar el motivo de improcedencia.";
        }

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                String sqlDem = "SELECT d.folio, d.estado FROM demanda_Ofc d WHERE UPPER(d.folio) = UPPER(?) "
                        + (claveOficialia != null && !claveOficialia.isBlank() ? "AND d.clave_oficialia = ? " : "")
                        + "FOR UPDATE";

                String folioReal = null;
                String estadoActual = null;
                try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                    ps.setString(1, folio.trim());
                    if (claveOficialia != null && !claveOficialia.isBlank()) {
                        ps.setString(2, claveOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            folioReal = rs.getString("folio");
                            estadoActual = rs.getString("estado");
                        }
                    }
                }

                if (folioReal == null) {
                    con.rollback();
                    return "No se encontró el folio solicitado en esta oficialía.";
                }
                if (!"PENDIENTE".equalsIgnoreCase(estadoActual)) {
                    con.rollback();
                    return "La demanda ya fue dictaminada con estado " + estadoActual + ".";
                }

                try (PreparedStatement psUpd = con.prepareStatement(
                        "UPDATE demanda_Ofc SET estado = 'IMPROCEDENTE' WHERE folio = ?")) {
                    psUpd.setString(1, folioReal);
                    psUpd.executeUpdate();
                }

                String jsonNuevo = "{\"estado\":\"IMPROCEDENTE\",\"motivo_no_procedencia\":\""
                        + escaparJson(motivo.trim()) + "\"}";
                registrarBitacora(con, "demanda_Ofc", "UPDATE", folioReal, idUsuario,
                        "{\"estado\":\"PENDIENTE\"}", jsonNuevo);

                con.commit();
                return null;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo marcar la demanda como improcedente.", e);
        }
    }

    private List<MesaDisponible> listarMesasPorMateriaEnConexion(Connection con, String claveMateria, String claveJuzgado)
            throws SQLException {
        List<MesaDisponible> mesas = new ArrayList<>();
        String sql = "SELECT ma.id_mesa, ma.nombre_mesa, ma.clave_juzgado, ma.clave_materia, "
                + "COUNT(CASE WHEN e.estado = 'ACTIVA' THEN 1 END) AS carga_activa "
                + "FROM mesa_audiencia_Aud ma "
                + "LEFT JOIN expediente_Ofc e ON e.id_mesa = ma.id_mesa "
                + "WHERE ma.clave_materia = ? "
                + "GROUP BY ma.id_mesa, ma.nombre_mesa, ma.clave_juzgado, ma.clave_materia "
                + "ORDER BY CASE WHEN ma.clave_juzgado = ? THEN 0 ELSE 1 END, carga_activa ASC, ma.id_mesa ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, claveMateria);
            ps.setString(2, claveJuzgado != null ? claveJuzgado : "");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mesas.add(new MesaDisponible(
                            rs.getInt("id_mesa"),
                            rs.getString("nombre_mesa"),
                            rs.getString("clave_juzgado"),
                            rs.getString("clave_materia"),
                            rs.getInt("carga_activa")
                    ));
                }
            }
        }
        return mesas;
    }

    private List<DocumentoDemanda> listarDocumentos(Connection con, String folio) throws SQLException {
        List<DocumentoDemanda> docs = new ArrayList<>();
        String sql = "SELECT id_documento, folio, OCTET_LENGTH(ruta_archivo) AS tamano "
                + "FROM documento_Ofc WHERE folio = ? ORDER BY id_documento ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, folio);
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 1;
                while (rs.next()) {
                    docs.add(new DocumentoDemanda(
                            rs.getLong("id_documento"),
                            rs.getString("folio"),
                            "Anexo_" + idx + ".pdf",
                            rs.getInt("tamano")
                    ));
                    idx++;
                }
            }
        }
        return docs;
    }

    private Integer insertarPersonaSiAplica(Connection con, Persona p) throws SQLException {
        if (p == null || !p.tieneAlgunDato()) {
            return null;
        }
        String sql = "INSERT INTO persona_Ofc (tipo_persona, nombre, apellido_paterno, apellido_materno, rfc, curp) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            String tipo = "MORAL".equalsIgnoreCase(p.getTipoPersona()) ? "MORAL" : "FISICA";
            ps.setString(1, tipo);
            ps.setString(2, blancoANulo(recortar(p.getNombre(), 50)));
            ps.setString(3, blancoANulo(recortar(p.getApellidoPaterno(), 50)));
            ps.setString(4, blancoANulo(recortar(p.getApellidoMaterno(), 50)));
            ps.setString(5, blancoANulo(recortar(p.getRfc() != null ? p.getRfc().trim().toUpperCase() : null, 13)));
            ps.setString(6, blancoANulo(recortar(p.getCurp() != null ? p.getCurp().trim().toUpperCase() : null, 18)));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se generó el identificador de persona.");
    }

    private String obtenerClaveJuzgado(Connection con, String claveOficialia) throws SQLException {
        String sql = "SELECT clave_juzgado FROM oficialia_Ofc WHERE clave_oficialia = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, claveOficialia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("clave_juzgado");
                }
            }
        }
        return "01";
    }

    private String generarConsecutivo(Connection con, String prefijoTipo, String tabla,
                                      String columna, String claveJuzgado) throws SQLException {
        String anio = String.valueOf(Year.now().getValue());
        String numJuzgado = extraerNumeroJuzgado(claveJuzgado);
        String prefijo = prefijoTipo + "-" + anio + "-" + numJuzgado + "-";

        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(" + columna + ", '-', -1) AS UNSIGNED)), 0) "
                + "FROM " + tabla + " WHERE " + columna + " LIKE ? FOR UPDATE";
        long ultimo = 0;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefijo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ultimo = rs.getLong(1);
                }
            }
        }
        return prefijo + String.format("%05d", ultimo + 1);
    }

    private String extraerNumeroJuzgado(String claveJuzgado) {
        if (claveJuzgado == null || claveJuzgado.isBlank()) {
            return "01";
        }
        String soloDigitos = claveJuzgado.replaceAll("\\D+", "");
        if (soloDigitos.isEmpty()) {
            return "01";
        }
        if (soloDigitos.length() == 1) {
            return "0" + soloDigitos;
        }
        if (soloDigitos.length() > 4) {
            return soloDigitos.substring(soloDigitos.length() - 4);
        }
        return soloDigitos;
    }

    private void registrarBitacora(Connection con, String tabla, String operacion, String idRegistro,
                                   Long idUsuario, String jsonAnterior, String jsonNuevo) throws SQLException {
        String sql = "INSERT INTO bitacora_Ofc "
                + "(fecha_hora, fuente, nombre_tabla, operacion, id_registro, id_usuario_aplicacion, datos_anteriores, datos_nuevos) "
                + "VALUES (NOW(), 'APLICACION', ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, operacion);
            ps.setString(3, idRegistro);
            if (idUsuario != null && idUsuario > 0) {
                ps.setLong(4, idUsuario);
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            if (jsonAnterior != null) {
                ps.setString(5, jsonAnterior);
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            if (jsonNuevo != null) {
                ps.setString(6, jsonNuevo);
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.executeUpdate();
        }
    }

    private void recolectarCriterios(Persona p, Set<String> nombres, Set<String> rfcs, Set<String> curps) {
        if (p == null) {
            return;
        }
        String nom = p.getNombreCompleto();
        if (nom != null && !nom.isBlank()) {
            nombres.add(nom.trim().toLowerCase().replaceAll("\\s+", " "));
        }
        if (p.getRfc() != null && !p.getRfc().isBlank()) {
            rfcs.add(p.getRfc().trim().toUpperCase());
        }
        if (p.getCurp() != null && !p.getCurp().isBlank()) {
            curps.add(p.getCurp().trim().toUpperCase());
        }
    }

    private Demanda mapearDemanda(ResultSet rs) throws SQLException {
        Demanda d = new Demanda();
        d.setFolio(rs.getString("folio"));
        d.setClaveMateria(rs.getString("clave_materia"));
        d.setMateria(rs.getString("materia"));
        d.setDescripcion(rs.getString("descripcion"));
        d.setClaveOficialia(rs.getString("clave_oficialia"));
        d.setOficialia(rs.getString("oficialia"));
        d.setClaveJuzgado(rs.getString("clave_juzgado"));
        d.setJuzgado(rs.getString("juzgado"));
        d.setFechaTexto(rs.getString("fecha_texto"));
        d.setEstado(rs.getString("estado"));

        String tipoAlta = extraerCampoJson(rs.getString("bitacora_alta"), "tipo");
        d.setTipo("PRIVADO".equalsIgnoreCase(tipoAlta) ? "PRIVADO" : "PUBLICO");

        String motivo = extraerCampoJson(rs.getString("bitacora_update"), "motivo_no_procedencia");
        if (motivo != null && !motivo.isBlank()) {
            d.setMotivoNoProcedencia(motivo);
        }

        long idDem = rs.getLong("id_dem");
        if (!rs.wasNull()) {
            Persona p = new Persona();
            p.setId(idDem);
            p.setTipoPersona(rs.getString("tipo_dem"));
            p.setNombre(rs.getString("nom_dem"));
            p.setApellidoPaterno(rs.getString("pat_dem"));
            p.setApellidoMaterno(rs.getString("mat_dem"));
            p.setRfc(rs.getString("rfc_dem"));
            p.setCurp(rs.getString("curp_dem"));
            d.setDemandante(p);
        }

        long idDdo = rs.getLong("id_ddo");
        if (!rs.wasNull()) {
            Persona p = new Persona();
            p.setId(idDdo);
            p.setTipoPersona(rs.getString("tipo_ddo"));
            p.setNombre(rs.getString("nom_ddo"));
            p.setApellidoPaterno(rs.getString("pat_ddo"));
            p.setApellidoMaterno(rs.getString("mat_ddo"));
            p.setRfc(rs.getString("rfc_ddo"));
            p.setCurp(rs.getString("curp_ddo"));
            d.setDemandado(p);
        }

        d.setNumExpediente(rs.getString("num_expediente"));
        d.setEstadoExpediente(rs.getString("estado_expediente"));
        d.setNombreMesa(rs.getString("nombre_mesa"));
        return d;
    }

    private Oficialia mapearOficialia(ResultSet rs) throws SQLException {
        Oficialia o = new Oficialia();
        o.setClave(rs.getString("clave_oficialia"));
        o.setNombre(rs.getString("nombre"));
        o.setEstado(rs.getString("estado"));
        o.setClaveJuzgado(rs.getString("clave_juzgado"));
        o.setJuzgado(rs.getString("juzgado"));
        o.setDistrito(rs.getString("distrito"));
        return o;
    }

    public static String escaparJson(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    static String extraerCampoJson(String json, String clave) {
        if (json == null || json.isBlank() || clave == null) {
            return null;
        }
        String buscar = "\"" + clave + "\"";
        int idx = json.indexOf(buscar);
        if (idx < 0) {
            return null;
        }
        int colon = json.indexOf(':', idx + buscar.length());
        if (colon < 0) {
            return null;
        }
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) {
            i++;
        }
        if (i >= json.length() || json.charAt(i) != '"') {
            return null;
        }
        i++;
        StringBuilder valor = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char sig = json.charAt(i + 1);
                switch (sig) {
                    case '"' -> valor.append('"');
                    case '\\' -> valor.append('\\');
                    case 'n' -> valor.append('\n');
                    case 'r' -> valor.append('\r');
                    case 't' -> valor.append('\t');
                    default -> valor.append(sig);
                }
                i += 2;
            } else if (c == '"') {
                break;
            } else {
                valor.append(c);
                i++;
            }
        }
        return valor.toString();
    }

    private String blancoANulo(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private String recortar(String s, int max) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.length() > max ? t.substring(0, max) : t;
    }
}

