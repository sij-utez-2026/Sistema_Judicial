package mx.edu.utez.sij.oficialia.model.dao;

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
            "SELECT d.id_demanda, d.folio, d.anio, d.consecutivo, d.id_materia, "
            + "COALESCE(m.nombre, '') AS materia, d.tipo, d.descripcion, "
            + "d.id_oficialia, COALESCE(o.nombre, '') AS oficialia, "
            + "o.id_juzgado, COALESCE(j.nombre, '') AS juzgado, "
            + "DATE_FORMAT(d.fecha_recepcion, '%d/%m/%Y %H:%i') AS fecha_texto, "
            + "d.estado, d.motivo_no_procedencia, "
            + "pd.id_persona AS id_dem, pd.tipo_persona AS tipo_dem, pd.nombre AS nom_dem, "
            + "pd.apellido_paterno AS pat_dem, pd.apellido_materno AS mat_dem, "
            + "pd.rfc AS rfc_dem, pd.curp AS curp_dem, "
            + "pdd.id_persona AS id_ddo, pdd.tipo_persona AS tipo_ddo, pdd.nombre AS nom_ddo, "
            + "pdd.apellido_paterno AS pat_ddo, pdd.apellido_materno AS mat_ddo, "
            + "pdd.rfc AS rfc_ddo, pdd.curp AS curp_ddo, "
            + "e.num_expediente, e.estado AS estado_expediente, COALESCE(ma.nombre_mesa, '') AS nombre_mesa "
            + "FROM demanda_Ofc d "
            + "LEFT JOIN materia_Ofc m ON m.id_materia = d.id_materia "
            + "LEFT JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia "
            + "LEFT JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado "
            + "LEFT JOIN persona_Ofc pd ON pd.id_persona = d.id_demandante "
            + "LEFT JOIN persona_Ofc pdd ON pdd.id_persona = d.id_demandado "
            + "LEFT JOIN expediente_Ofc e ON e.folio = d.folio "
            + "LEFT JOIN mesa_audiencia_Aud ma ON ma.id_mesa = e.id_mesa ";

    public Oficialia obtenerOficialiaPorUsuario(long idUsuario) {
        String sqlAsignada =
                "SELECT o.id_oficialia, o.nombre, o.estado, o.id_juzgado, "
                + "COALESCE(j.nombre, '') AS juzgado, COALESCE(di.nombre, '') AS distrito "
                + "FROM oficialia_personal_Ofc op "
                + "JOIN oficialia_Ofc o ON o.id_oficialia = op.id_oficialia "
                + "LEFT JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado "
                + "LEFT JOIN distrito_Ofc di ON di.id_distrito = j.id_distrito "
                + "WHERE op.id_usuario = ? AND o.estado = 'ACTIVO' "
                + "ORDER BY op.id_op_trabajador ASC LIMIT 1";

        String sqlFallback =
                "SELECT o.id_oficialia, o.nombre, o.estado, o.id_juzgado, "
                + "COALESCE(j.nombre, '') AS juzgado, COALESCE(di.nombre, '') AS distrito "
                + "FROM oficialia_Ofc o "
                + "LEFT JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado "
                + "LEFT JOIN distrito_Ofc di ON di.id_distrito = j.id_distrito "
                + "WHERE o.estado = 'ACTIVO' "
                + "ORDER BY o.id_oficialia ASC LIMIT 1";

        try {
            return ConexionOficialia.ejecutar(con -> {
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
                return null;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo obtener la oficialía asignada al usuario.", e);
        }
    }

    public int[] contarResumen(String claveOficialia) {
        Integer idOficialia = parsearInt(claveOficialia);
        String filtroDem = idOficialia != null ? " WHERE d.id_oficialia = ?" : "";
        String sqlDem = "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(CASE WHEN d.estado = 'PENDIENTE' THEN 1 ELSE 0 END), 0) AS pendientes "
                + "FROM demanda_Ofc d" + filtroDem;
        String sqlSeg = "SELECT COUNT(*) AS total_seg "
                + "FROM segunda_instancia_Ofc si "
                + "JOIN expediente_Ofc e ON e.num_expediente = si.num_expediente "
                + "JOIN demanda_Ofc d ON d.folio = e.folio" + filtroDem;

        try {
            return ConexionOficialia.ejecutar(con -> {
                int[] totales = new int[3];
                try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                    if (idOficialia != null) {
                        ps.setInt(1, idOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            totales[0] = rs.getInt("total");
                            totales[1] = rs.getInt("pendientes");
                        }
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(sqlSeg)) {
                    if (idOficialia != null) {
                        ps.setInt(1, idOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            totales[2] = rs.getInt("total_seg");
                        }
                    }
                }
                return totales;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo obtener el resumen operativo de Oficialía.", e);
        }
    }

    public List<Demanda> buscarDuplicados(String claveMateria, Persona demandante, Persona demandado) {
        List<Demanda> coincidencias = new ArrayList<>();
        Integer idMateria = parsearInt(claveMateria);
        if (idMateria == null) {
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
                .append("WHERE d.id_materia = ? AND (");
        List<Object> params = new ArrayList<>();
        params.add(idMateria);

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
                .append(") ORDER BY d.fecha_recepcion DESC, d.id_demanda DESC LIMIT 10");

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Demanda> encontradas = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        ps.setObject(i + 1, params.get(i));
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            encontradas.add(mapearDemanda(rs));
                        }
                    }
                }
                return encontradas;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Error al verificar posible duplicidad de demandas.", e);
        }
    }

    public String registrar(Demanda demanda, Persona demandante, Persona demandado,
                            List<byte[]> archivos, Long idUsuario) {
        Integer idMateria = parsearInt(demanda.getClaveMateria());
        Integer idOficialia = parsearInt(demanda.getClaveOficialia());
        if (idMateria == null || idOficialia == null) {
            throw new IllegalArgumentException("Materia u oficialía inválida para registrar la demanda.");
        }
        if (archivos != null) {
            for (byte[] archivo : archivos) {
                if (archivo != null && archivo.length > MAX_BYTES_BLOB) {
                    throw new IllegalArgumentException(
                            "Uno de los documentos PDF supera el límite de 64 KB soportado por la columna BLOB.");
                }
            }
        }

        try (Connection con = ConexionOficialia.obtener()) {
            con.setAutoCommit(false);
            try {
                int anio = Year.now().getValue();
                int numJuzgado = obtenerNumJuzgado(con, idOficialia);
                int consecutivo = siguienteConsecutivoDemanda(con, anio, idOficialia);
                String folio = formatearFolio("OF", anio, numJuzgado, consecutivo, 16);

                Integer idDemandante = insertarPersonaSiAplica(con, demandante);
                Integer idDemandado = insertarPersonaSiAplica(con, demandado);
                String tipoBD = normalizarTipoDemanda(demanda.getTipo());

                String sqlDem = "INSERT INTO demanda_Ofc "
                        + "(folio, anio, consecutivo, id_materia, id_demandante, id_demandado, descripcion, id_oficialia, fecha_recepcion, estado, tipo) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), 'PENDIENTE', ?)";
                long idDemanda;
                try (PreparedStatement ps = con.prepareStatement(sqlDem, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, folio);
                    ps.setInt(2, anio);
                    ps.setInt(3, consecutivo);
                    ps.setInt(4, idMateria);
                    if (idDemandante != null) {
                        ps.setInt(5, idDemandante);
                    } else {
                        ps.setNull(5, Types.INTEGER);
                    }
                    if (idDemandado != null) {
                        ps.setInt(6, idDemandado);
                    } else {
                        ps.setNull(6, Types.INTEGER);
                    }
                    ps.setString(7, recortar(demanda.getDescripcion(), 255));
                    ps.setInt(8, idOficialia);
                    ps.setString(9, tipoBD);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se generó el identificador de demanda.");
                        }
                        idDemanda = keys.getLong(1);
                    }
                }

                if (archivos != null && !archivos.isEmpty()) {
                    String sqlDoc = "INSERT INTO documento_Ofc (id_demanda, ruta_archivo) VALUES (?, ?)";
                    try (PreparedStatement psDoc = con.prepareStatement(sqlDoc)) {
                        for (byte[] contenido : archivos) {
                            if (contenido != null && contenido.length > 0) {
                                psDoc.setLong(1, idDemanda);
                                psDoc.setBytes(2, contenido);
                                psDoc.addBatch();
                            }
                        }
                        psDoc.executeBatch();
                    }
                }

                String jsonAlta = "{\"folio\":\"" + escaparJson(folio) + "\",\"tipo\":\"" + tipoBD + "\"}";
                registrarBitacora(con, "demanda_Ofc", "INSERT", String.valueOf(idDemanda), idUsuario, null, jsonAlta);

                con.commit();
                demanda.setIdDemanda(idDemanda);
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
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        Integer idOficialia = parsearInt(claveOficialia);
        if (idOficialia != null) {
            sql.append("AND d.id_oficialia = ? ");
            params.add(idOficialia);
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
        Integer idMateria = parsearInt(claveMateria);
        if (idMateria != null) {
            sql.append("AND d.id_materia = ? ");
            params.add(idMateria);
        }
        if (tipo != null && !tipo.isBlank()) {
            String tNorm = normalizarTipoDemandaFiltro(tipo);
            if (tNorm != null) {
                sql.append("AND d.tipo = ? ");
                params.add(tNorm);
            }
        }

        if ("ANTIGUOS".equalsIgnoreCase(orden)) {
            sql.append("ORDER BY d.fecha_recepcion ASC, d.id_demanda ASC");
        } else {
            sql.append("ORDER BY d.fecha_recepcion DESC, d.id_demanda DESC");
        }

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<Demanda> resultados = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    for (int i = 0; i < params.size(); i++) {
                        ps.setObject(i + 1, params.get(i));
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            resultados.add(mapearDemanda(rs));
                        }
                    }
                }
                return resultados;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar las demandas de Oficialía.", e);
        }
    }

    public Demanda buscarPorFolio(String folio, String claveOficialia) {
        if (folio == null || folio.isBlank()) {
            return null;
        }
        Integer idOficialia = parsearInt(claveOficialia);
        StringBuilder sql = new StringBuilder(SELECT_BASE)
                .append("WHERE UPPER(d.folio) = UPPER(?) ");
        if (idOficialia != null) {
            sql.append("AND d.id_oficialia = ? ");
        }
        sql.append("LIMIT 1");

        try {
            return ConexionOficialia.ejecutar(con -> {
                Demanda demanda = null;
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    ps.setString(1, folio.trim());
                    if (idOficialia != null) {
                        ps.setInt(2, idOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            demanda = mapearDemanda(rs);
                        }
                    }
                }
                if (demanda != null) {
                    demanda.setDocumentos(listarDocumentos(con, demanda.getIdDemanda(), demanda.getFolio()));
                }
                return demanda;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("Error al consultar el detalle del folio " + folio, e);
        }
    }

    public DocumentoDemanda obtenerDocumento(long idDocumento, String claveOficialia) {
        Integer idOficialia = parsearInt(claveOficialia);
        StringBuilder sql = new StringBuilder(
                "SELECT doc.id_documento, d.folio, doc.ruta_archivo, OCTET_LENGTH(doc.ruta_archivo) AS tamano "
                + "FROM documento_Ofc doc "
                + "JOIN demanda_Ofc d ON d.id_demanda = doc.id_demanda "
                + "WHERE doc.id_documento = ? ");
        if (idOficialia != null) {
            sql.append("AND d.id_oficialia = ? ");
        }

        try {
            return ConexionOficialia.ejecutar(con -> {
                try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                    ps.setLong(1, idDocumento);
                    if (idOficialia != null) {
                        ps.setInt(2, idOficialia);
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
                }
                return null;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo recuperar el documento adjunto.", e);
        }
    }

    public List<MesaDisponible> listarMesasPorMateria(String claveMateria, String claveJuzgado) {
        Integer idMateria = parsearInt(claveMateria);
        if (idMateria == null) {
            return new ArrayList<>();
        }
        int idJuzgado = parsearInt(claveJuzgado) != null ? parsearInt(claveJuzgado) : 0;

        String sql = "SELECT ma.id_mesa, ma.nombre_mesa, ma.clave_juzgado, ma.clave_materia, "
                + "COUNT(CASE WHEN e.estado = 'ACTIVA' THEN 1 END) AS carga_activa "
                + "FROM mesa_audiencia_Aud ma "
                + "LEFT JOIN expediente_Ofc e ON e.id_mesa = ma.id_mesa "
                + "WHERE ma.clave_materia = ? "
                + "GROUP BY ma.id_mesa, ma.nombre_mesa, ma.clave_juzgado, ma.clave_materia "
                + "ORDER BY CASE WHEN ma.clave_juzgado = ? THEN 0 ELSE 1 END, carga_activa ASC, ma.id_mesa ASC";

        try {
            return ConexionOficialia.ejecutar(con -> {
                List<MesaDisponible> mesas = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, idMateria);
                    ps.setInt(2, idJuzgado);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            mesas.add(new MesaDisponible(
                                    rs.getInt("id_mesa"),
                                    rs.getString("nombre_mesa"),
                                    String.valueOf(rs.getInt("clave_juzgado")),
                                    String.valueOf(rs.getInt("clave_materia")),
                                    rs.getInt("carga_activa")
                            ));
                        }
                    }
                }
                return mesas;
            });
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar las mesas de audiencia disponibles.", e);
        }
    }

    public String dictaminarProcedente(String folio, String claveOficialia, Long idMesaElegida, Long idUsuario) {
        if (folio == null || folio.isBlank()) {
            return "Folio inválido.";
        }
        Integer idOficialia = parsearInt(claveOficialia);

        try (Connection con = ConexionOficialia.obtener()) {
            con.setAutoCommit(false);
            try {
                String sqlDem = "SELECT d.id_demanda, d.folio, d.id_materia, d.tipo, d.estado, "
                        + "COALESCE(o.id_juzgado, 0) AS id_juzgado, COALESCE(j.num_juzgado, 1) AS num_juzgado "
                        + "FROM demanda_Ofc d "
                        + "LEFT JOIN oficialia_Ofc o ON o.id_oficialia = d.id_oficialia "
                        + "LEFT JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado "
                        + "WHERE UPPER(d.folio) = UPPER(?) "
                        + (idOficialia != null ? "AND d.id_oficialia = ? " : "")
                        + "FOR UPDATE";

                long idDemanda = 0;
                String folioReal = null;
                int idMateria = 0;
                int idJuzgado = 0;
                int numJuzgado = 1;
                String estadoActual = null;
                String clasificacion = "PUBLICO";

                try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                    ps.setString(1, folio.trim());
                    if (idOficialia != null) {
                        ps.setInt(2, idOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idDemanda = rs.getLong("id_demanda");
                            folioReal = rs.getString("folio");
                            idMateria = rs.getInt("id_materia");
                            idJuzgado = rs.getInt("id_juzgado");
                            numJuzgado = Math.max(1, rs.getInt("num_juzgado"));
                            estadoActual = rs.getString("estado");
                            if ("PRIVADA".equalsIgnoreCase(rs.getString("tipo"))) {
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

                List<MesaDisponible> mesas = listarMesasPorMateriaEnConexion(con, idMateria, idJuzgado);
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

                String numExpediente = generarNumeroExpediente(con, numJuzgado);

                try (PreparedStatement psUpd = con.prepareStatement(
                        "UPDATE demanda_Ofc SET estado = 'PROCEDENTE' WHERE id_demanda = ?")) {
                    psUpd.setLong(1, idDemanda);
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

                registrarBitacora(con, "demanda_Ofc", "UPDATE", String.valueOf(idDemanda), idUsuario,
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
        Integer idOficialia = parsearInt(claveOficialia);
        String motivoRecortado = recortar(motivo, 255);

        try (Connection con = ConexionOficialia.obtener()) {
            con.setAutoCommit(false);
            try {
                String sqlDem = "SELECT d.id_demanda, d.folio, d.estado FROM demanda_Ofc d WHERE UPPER(d.folio) = UPPER(?) "
                        + (idOficialia != null ? "AND d.id_oficialia = ? " : "")
                        + "FOR UPDATE";

                long idDemanda = 0;
                String folioReal = null;
                String estadoActual = null;
                try (PreparedStatement ps = con.prepareStatement(sqlDem)) {
                    ps.setString(1, folio.trim());
                    if (idOficialia != null) {
                        ps.setInt(2, idOficialia);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idDemanda = rs.getLong("id_demanda");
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
                        "UPDATE demanda_Ofc SET estado = 'IMPROCEDENTE', motivo_no_procedencia = ? WHERE id_demanda = ?")) {
                    psUpd.setString(1, motivoRecortado);
                    psUpd.setLong(2, idDemanda);
                    psUpd.executeUpdate();
                }

                String jsonNuevo = "{\"estado\":\"IMPROCEDENTE\",\"motivo_no_procedencia\":\""
                        + escaparJson(motivoRecortado) + "\"}";
                registrarBitacora(con, "demanda_Ofc", "UPDATE", String.valueOf(idDemanda), idUsuario,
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

    private List<MesaDisponible> listarMesasPorMateriaEnConexion(Connection con, int idMateria, int idJuzgado)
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
            ps.setInt(1, idMateria);
            ps.setInt(2, idJuzgado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mesas.add(new MesaDisponible(
                            rs.getInt("id_mesa"),
                            rs.getString("nombre_mesa"),
                            String.valueOf(rs.getInt("clave_juzgado")),
                            String.valueOf(rs.getInt("clave_materia")),
                            rs.getInt("carga_activa")
                    ));
                }
            }
        }
        return mesas;
    }

    private List<DocumentoDemanda> listarDocumentos(Connection con, long idDemanda, String folio) throws SQLException {
        List<DocumentoDemanda> docs = new ArrayList<>();
        String sql = "SELECT id_documento, OCTET_LENGTH(ruta_archivo) AS tamano "
                + "FROM documento_Ofc WHERE id_demanda = ? ORDER BY id_documento ASC";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idDemanda);
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 1;
                while (rs.next()) {
                    docs.add(new DocumentoDemanda(
                            rs.getLong("id_documento"),
                            folio,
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
        String nombreFinal = p.getNombre();
        if (nombreFinal == null || nombreFinal.isBlank()) {
            String fallback = !p.getRfcOCurpTexto().isBlank() ? p.getRfcOCurpTexto() : p.getNombreCompleto();
            nombreFinal = (fallback == null || fallback.isBlank()) ? "Sin especificar" : fallback;
        }
        String sql = "INSERT INTO persona_Ofc (tipo_persona, nombre, apellido_paterno, apellido_materno, rfc, curp) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            String tipo = "MORAL".equalsIgnoreCase(p.getTipoPersona()) ? "MORAL" : "FISICA";
            ps.setString(1, tipo);
            ps.setString(2, recortar(nombreFinal, 50));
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

    private int obtenerNumJuzgado(Connection con, int idOficialia) throws SQLException {
        String sql = "SELECT j.num_juzgado FROM oficialia_Ofc o "
                + "JOIN juzgado_Ofc j ON j.id_juzgado = o.id_juzgado "
                + "WHERE o.id_oficialia = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOficialia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Math.max(1, rs.getInt("num_juzgado"));
                }
            }
        }
        return 1;
    }

    private int siguienteConsecutivoDemanda(Connection con, int anio, int idOficialia) throws SQLException {
        String sql = "SELECT COALESCE(MAX(consecutivo), 0) FROM demanda_Ofc "
                + "WHERE anio = ? AND id_oficialia = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, anio);
            ps.setInt(2, idOficialia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) + 1;
                }
            }
        }
        return 1;
    }

    private String generarNumeroExpediente(Connection con, int numJuzgado) throws SQLException {
        int anio = Year.now().getValue();
        String juzStr = String.format("%02d", numJuzgado);
        String prefijo = "DE-" + anio + "-" + juzStr + "-";
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(num_expediente, '-', -1) AS UNSIGNED)), 0) "
                + "FROM expediente_Ofc WHERE num_expediente LIKE ? FOR UPDATE";
        int next = 1;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, prefijo + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    next = rs.getInt(1) + 1;
                }
            }
        }
        return formatearFolio("DE", anio, numJuzgado, next, 20);
    }

    private String formatearFolio(String prefijo, int anio, int numJuzgado, int consecutivo, int maxLen) {
        String juzgadoTxt = String.format("%02d", numJuzgado);
        String candidato = prefijo + "-" + anio + "-" + juzgadoTxt + "-" + String.format("%05d", consecutivo);
        if (candidato.length() <= maxLen) {
            return candidato;
        }
        candidato = prefijo + "-" + anio + "-" + juzgadoTxt + "-" + String.format("%04d", consecutivo);
        if (candidato.length() <= maxLen) {
            return candidato;
        }
        return (prefijo + "-" + anio + "-" + numJuzgado + "-" + consecutivo);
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
        d.setIdDemanda(rs.getLong("id_demanda"));
        d.setFolio(rs.getString("folio"));
        d.setAnio(rs.getInt("anio"));
        d.setConsecutivo(rs.getInt("consecutivo"));
        d.setClaveMateria(String.valueOf(rs.getInt("id_materia")));
        d.setMateria(rs.getString("materia"));
        d.setTipo(rs.getString("tipo"));
        d.setDescripcion(rs.getString("descripcion"));
        d.setClaveOficialia(String.valueOf(rs.getInt("id_oficialia")));
        d.setOficialia(rs.getString("oficialia"));
        d.setClaveJuzgado(String.valueOf(rs.getInt("id_juzgado")));
        d.setJuzgado(rs.getString("juzgado"));
        d.setFechaTexto(rs.getString("fecha_texto"));
        d.setEstado(rs.getString("estado"));
        d.setMotivoNoProcedencia(rs.getString("motivo_no_procedencia"));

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
        o.setClave(String.valueOf(rs.getInt("id_oficialia")));
        o.setNombre(rs.getString("nombre"));
        o.setEstado(rs.getString("estado"));
        o.setClaveJuzgado(String.valueOf(rs.getInt("id_juzgado")));
        o.setJuzgado(rs.getString("juzgado"));
        o.setDistrito(rs.getString("distrito"));
        return o;
    }

    private String normalizarTipoDemanda(String tipo) {
        if ("PRIVADA".equalsIgnoreCase(tipo) || "PRIVADO".equalsIgnoreCase(tipo)) {
            return "PRIVADA";
        }
        return "PUBLICA";
    }

    private String normalizarTipoDemandaFiltro(String tipo) {
        if ("PRIVADA".equalsIgnoreCase(tipo) || "PRIVADO".equalsIgnoreCase(tipo)) {
            return "PRIVADA";
        }
        if ("PUBLICA".equalsIgnoreCase(tipo) || "PUBLICO".equalsIgnoreCase(tipo)) {
            return "PUBLICA";
        }
        return null;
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
