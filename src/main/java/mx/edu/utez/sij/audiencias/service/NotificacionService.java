package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.NotificacionDAO;
import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;

import java.sql.SQLException;
import java.util.List;

public class NotificacionService {

    private final NotificacionDAO notificacionDAO =
            new NotificacionDAO();

    public List<AudienciaRecibida> listar(
            int idUsuario, String rol)
            throws SQLException {

        if (idUsuario <= 0) {

            throw new IllegalArgumentException(
                    "El usuario no es válido."
            );
        }

        if (!"AUDIENCIAS_ADMIN".equals(rol) &&
                !"AUDIENCIAS_ABOGADO".equals(rol)) {

            throw new IllegalArgumentException(
                    "El usuario no tiene permisos."
            );
        }

        return notificacionDAO.listar(idUsuario, rol);
    }
}