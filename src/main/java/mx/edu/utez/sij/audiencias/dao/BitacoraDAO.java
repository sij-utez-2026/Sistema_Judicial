package mx.edu.utez.sij.audiencias.dao;

import mx.edu.utez.sij.audiencias.model.Bitacora;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BitacoraDAO {

    public List<Bitacora> listar()
            throws SQLException {

        List<Bitacora> registros = new ArrayList<>();

        String sql = """
                SELECT
                    b.id_bitacora,
                    b.id_usuario,
                    b.tipo_accion,
                    b.operacion,
                    b.referencia,
                    b.fecha_hora,
                    CONCAT_WS(' ',
                        u.nombre,
                        u.apellido_paterno,
                        u.apellido_materno
                    ) AS nombre_usuario,
                    r.rol
                FROM bitacora_Aud b
                LEFT JOIN user_Aud u
                    ON b.id_usuario = u.id_usuario
                LEFT JOIN Rol r
                    ON u.id_rol = r.id_rol
                ORDER BY b.fecha_hora DESC,
                         b.id_bitacora DESC
                """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                registros.add(mapearBitacora(rs));
            }
        }

        return registros;
    }

    public List<Bitacora> listarPorJuzgado(
            int claveJuzgado)
            throws SQLException {

        List<Bitacora> registros = new ArrayList<>();

        String sql = """
            SELECT
                b.id_bitacora,
                b.id_usuario,
                b.tipo_accion,
                b.operacion,
                b.referencia,
                b.fecha_hora,
                CONCAT_WS(' ',
                    u.nombre,
                    u.apellido_paterno,
                    u.apellido_materno
                ) AS nombre_usuario,
                r.rol

            FROM bitacora_Aud b

            INNER JOIN user_Aud u
                ON b.id_usuario = u.id_usuario

            INNER JOIN Rol r
                ON u.id_rol = r.id_rol

            WHERE (
                r.rol = 'AUDIENCIAS_ADMIN'
                AND u.clave_juzgado = ?
            )
            OR (
                r.rol = 'AUDIENCIAS_ABOGADO'
                AND EXISTS (
                    SELECT 1
                    FROM mesa_audiencia_Aud m
                    WHERE m.id_abogado_asignado = u.id_usuario
                      AND m.clave_juzgado = ?
                )
            )

            ORDER BY b.fecha_hora DESC,
                     b.id_bitacora DESC
            """;

        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claveJuzgado);
            ps.setInt(2, claveJuzgado);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    registros.add(mapearBitacora(rs));
                }
            }
        }

        return registros;
    }

    public boolean registrar(Bitacora bitacora)
            throws SQLException {

        try (Connection con = ConexionBD.obtener()) {

            return registrar(con, bitacora);
        }
    }

    public boolean registrar(Connection con,
                             Bitacora bitacora)
            throws SQLException {

        String sql = """
                INSERT INTO bitacora_Aud (
                    id_usuario,
                    tipo_accion,
                    operacion,
                    referencia
                )
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            if (bitacora.getIdUsuario() == null) {

                ps.setNull(1, Types.INTEGER);

            } else {

                ps.setInt(1, bitacora.getIdUsuario());
            }

            ps.setString(2, bitacora.getTipoAccion());
            ps.setString(3, bitacora.getOperacion());
            ps.setString(4, bitacora.getReferencia());

            return ps.executeUpdate() > 0;
        }
    }

    private Bitacora mapearBitacora(ResultSet rs)
            throws SQLException {

        Bitacora bitacora = new Bitacora();

        bitacora.setIdBitacora(
                rs.getLong("id_bitacora")
        );

        bitacora.setIdUsuario(
                rs.getObject("id_usuario", Integer.class)
        );

        bitacora.setTipoAccion(
                rs.getString("tipo_accion")
        );

        bitacora.setOperacion(
                rs.getString("operacion")
        );

        bitacora.setReferencia(
                rs.getString("referencia")
        );

        bitacora.setFechaHora(
                rs.getObject(
                        "fecha_hora",
                        LocalDateTime.class
                )
        );

        bitacora.setNombreUsuario(
                rs.getString("nombre_usuario")
        );

        bitacora.setRol(
                rs.getString("rol")
        );

        return bitacora;
    }
}