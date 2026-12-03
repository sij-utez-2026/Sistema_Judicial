package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.dao.DesarrolloAudienciaDAO;
import mx.edu.utez.sij.audiencias.model.DesarrolloAudiencia;
import mx.edu.utez.sij.audiencias.model.ParticipanteAudiencia;
import mx.edu.utez.sij.nucleo.bd.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class DesarrolloAudienciaService {

    private final DesarrolloAudienciaDAO desarrolloDAO =
            new DesarrolloAudienciaDAO();

    private final BitacoraService bitacoraService =
            new BitacoraService();

    public DesarrolloAudiencia obtenerDesarrollo(
            int idAudiencia,
            int idAbogado) throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                desarrolloDAO.registrarParticipantesIniciales(
                        con,
                        idAudiencia
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }

        DesarrolloAudiencia desarrollo =
                desarrolloDAO.buscarPorId(
                        idAudiencia,
                        idAbogado
                );

        if (desarrollo == null) {

            throw new IllegalArgumentException(
                    "La audiencia no está disponible."
            );
        }

        return desarrollo;
    }

    public int registrarParticipante(
            int idAudiencia,
            int idAbogado,
            ParticipanteAudiencia participante)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        validarParticipante(participante);

        participante.setIdAudiencia(idAudiencia);

        participante.setAsistencia(null);

        participante.setMotivoAusencia(null);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                int idParticipante =
                        desarrolloDAO.registrarParticipante(
                                con,
                                participante
                        );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Registro de participante",
                        "CREACION",
                        "Audiencia #" + idAudiencia
                );

                con.commit();

                return idParticipante;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public void registrarAsistencia(
            int idAudiencia,
            int idAbogado,
            int idParticipante,
            Boolean asistencia,
            String motivoAusencia)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        if (idParticipante <= 0) {

            throw new IllegalArgumentException(
                    "El participante no es válido."
            );
        }

        if (asistencia == null) {

            throw new IllegalArgumentException(
                    "Debes indicar si el participante asistió."
            );
        }

        motivoAusencia = limpiarTexto(motivoAusencia);

        if (!asistencia && motivoAusencia == null) {

            throw new IllegalArgumentException(
                    "El motivo de ausencia es obligatorio."
            );
        }

        if (asistencia) {

            motivoAusencia = null;
        }

        if (motivoAusencia != null
                && motivoAusencia.length() > 500) {

            throw new IllegalArgumentException(
                    "El motivo de ausencia no puede superar los 500 caracteres."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                List<ParticipanteAudiencia> participantes =
                        desarrolloDAO.listarParticipantes(
                                con,
                                idAudiencia
                        );

                boolean existeParticipante =
                        participantes.stream().anyMatch(
                                participante ->
                                        participante.getIdParticipante()
                                                == idParticipante
                        );

                if (!existeParticipante) {

                    throw new IllegalArgumentException(
                            "El participante no pertenece a esta audiencia."
                    );
                }

                desarrolloDAO.actualizarAsistencia(
                        con,
                        idParticipante,
                        idAudiencia,
                        asistencia,
                        motivoAusencia
                );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Registro de asistencia",
                        "EDICION",
                        "Audiencia #" + idAudiencia
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public void guardarActa(
            int idAudiencia,
            int idAbogado,
            String declaracionDemandante,
            String declaracionDemandado,
            String declaracionRepresentantes,
            String actaAudiencia)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        declaracionDemandante =
                limpiarTexto(declaracionDemandante);

        declaracionDemandado =
                limpiarTexto(declaracionDemandado);

        declaracionRepresentantes =
                limpiarTexto(declaracionRepresentantes);

        actaAudiencia = validarFormatoActa(
                limpiarTexto(actaAudiencia)
        );

        validarLongitud(
                declaracionDemandante,
                16000,
                "La declaración del demandante"
        );

        validarLongitud(
                declaracionDemandado,
                16000,
                "La declaración del demandado"
        );

        validarLongitud(
                declaracionRepresentantes,
                16000,
                "La declaración de los representantes"
        );

        validarLongitud(
                actaAudiencia,
                100000,
                "El acta de audiencia"
        );

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                desarrolloDAO.guardarActa(
                        con,
                        idAudiencia,
                        idAbogado,
                        declaracionDemandante,
                        declaracionDemandado,
                        declaracionRepresentantes,
                        actaAudiencia
                );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Guardado de acta de audiencia",
                        "EDICION",
                        "Audiencia #" + idAudiencia
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public boolean tieneAusenciasObligatorias(
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                boolean resultado =
                        desarrolloDAO
                                .tieneParticipantesObligatoriosAusentes(
                                        con,
                                        idAudiencia
                                );

                con.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public boolean tieneAsistenciasPendientes(
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                boolean resultado =
                        desarrolloDAO.tieneAsistenciasPendientes(
                                con,
                                idAudiencia
                        );

                con.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    private void validarIdentificadores(
            int idAudiencia,
            int idAbogado) {

        if (idAudiencia <= 0) {

            throw new IllegalArgumentException(
                    "La audiencia no es válida."
            );
        }

        if (idAbogado <= 0) {

            throw new IllegalArgumentException(
                    "El abogado no es válido."
            );
        }
    }

    private void validarAudienciaEnProceso(
            Connection con,
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        boolean disponible =
                desarrolloDAO.bloquearAudiencia(
                        con,
                        idAudiencia,
                        idAbogado
                );

        if (!disponible) {

            throw new IllegalArgumentException(
                    "La audiencia no está en proceso o no te pertenece."
            );
        }
    }

    private void validarParticipante(
            ParticipanteAudiencia participante) {

        if (participante == null) {

            throw new IllegalArgumentException(
                    "Los datos del participante son obligatorios."
            );
        }

        participante.setNombre(
                limpiarTexto(participante.getNombre())
        );

        participante.setApellidoPaterno(
                limpiarTexto(participante.getApellidoPaterno())
        );

        participante.setApellidoMaterno(
                limpiarTexto(participante.getApellidoMaterno())
        );

        participante.setRolParticipante(
                limpiarTexto(participante.getRolParticipante())
        );

        if (participante.getNombre() == null) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        if (participante.getApellidoPaterno() == null) {

            throw new IllegalArgumentException(
                    "El apellido paterno es obligatorio."
            );
        }

        validarLongitud(
                participante.getNombre(),
                50,
                "El nombre"
        );

        validarLongitud(
                participante.getApellidoPaterno(),
                50,
                "El apellido paterno"
        );

        validarLongitud(
                participante.getApellidoMaterno(),
                50,
                "El apellido materno"
        );

        String rol = participante.getRolParticipante();

        if (rol == null) {

            throw new IllegalArgumentException(
                    "El rol del participante es obligatorio."
            );
        }

        List<String> rolesPermitidos = List.of(
                "REP_LEGAL",
                "PERITO",
                "TESTIGO",
                "OTRO"
        );

        if (!rolesPermitidos.contains(rol)) {

            throw new IllegalArgumentException(
                    "El rol del participante no es válido."
            );
        }
    }

    private void validarLongitud(
            String texto,
            int longitudMaxima,
            String campo) {

        if (texto != null
                && texto.length() > longitudMaxima) {

            throw new IllegalArgumentException(
                    campo + " no puede superar los "
                            + longitudMaxima
                            + " caracteres."
            );
        }
    }

    private String limpiarTexto(String texto) {

        if (texto == null || texto.isBlank()) {

            return null;
        }

        return texto.trim();
    }

    public void suspenderAudiencia(
            int idAudiencia,
            int idAbogado,
            String motivo)
            throws SQLException {

        validarIdentificadores(
                idAudiencia,
                idAbogado
        );

        motivo = limpiarTexto(motivo);

        if (motivo == null) {

            throw new IllegalArgumentException(
                    "El motivo de suspensión es obligatorio."
            );
        }

        validarLongitud(
                motivo,
                16000,
                "El motivo de suspensión"
        );

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                boolean asistenciasPendientes =
                        desarrolloDAO.tieneAsistenciasPendientes(
                                con,
                                idAudiencia
                        );

                if (asistenciasPendientes) {

                    throw new IllegalArgumentException(
                            "Debes registrar la asistencia de todos los participantes."
                    );
                }

                boolean existenAusencias =
                        desarrolloDAO.tieneParticipantesObligatoriosAusentes(
                                con,
                                idAudiencia
                        );

                if (!existenAusencias) {

                    throw new IllegalArgumentException(
                            "No existen participantes obligatorios ausentes."
                    );
                }

                boolean suspendida =
                        desarrolloDAO.suspenderAudiencia(
                                con,
                                idAudiencia,
                                idAbogado,
                                motivo,
                                LocalDateTime.now()
                        );

                if (!suspendida) {

                    throw new IllegalArgumentException(
                            "No fue posible suspender la audiencia."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Suspensión de audiencia por inasistencia",
                        "EDICION",
                        "Audiencia #" + idAudiencia
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public int solicitarPerito(
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                if (desarrolloDAO.existeSolicitudPerito(
                        con,
                        idAudiencia)) {

                    throw new IllegalArgumentException(
                            "Ya existe una solicitud de perito activa."
                    );
                }

                int idSolicitud =
                        desarrolloDAO.solicitarPerito(
                                con,
                                idAudiencia,
                                idAbogado
                        );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Solicitud de perito",
                        "CREACION",
                        "Solicitud #" + idSolicitud
                                + " / Audiencia #" + idAudiencia
                );

                con.commit();

                return idSolicitud;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public String consultarEstadoSolicitudPerito(
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                String estado =
                        desarrolloDAO.consultarEstadoSolicitudPerito(
                                con,
                                idAudiencia
                        );

                con.commit();

                return estado;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public boolean existeSolicitudPerito(
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                boolean existe =
                        desarrolloDAO.existeSolicitudPerito(
                                con,
                                idAudiencia
                        );

                con.commit();

                return existe;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public void finalizarAudiencia(
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                if (desarrolloDAO.tieneAsistenciasPendientes(
                        con,
                        idAudiencia)) {

                    throw new IllegalArgumentException(
                            "Registra todas las asistencias antes de finalizar."
                    );
                }

                if (desarrolloDAO.tieneParticipantesObligatoriosAusentes(
                        con,
                        idAudiencia)) {

                    throw new IllegalArgumentException(
                            "Existen participantes obligatorios ausentes."
                    );
                }

                if (!desarrolloDAO.tieneActaGuardada(
                        con,
                        idAudiencia)) {

                    throw new IllegalArgumentException(
                            "Debes guardar el acta antes de finalizar."
                    );
                }

                boolean finalizada =
                        desarrolloDAO.finalizarAudiencia(
                                con,
                                idAudiencia,
                                idAbogado,
                                LocalDateTime.now(
                                        java.time.ZoneId.of(
                                                "America/Mexico_City"
                                        )
                                )
                        );

                if (!finalizada) {

                    throw new IllegalArgumentException(
                            "No fue posible finalizar la audiencia."
                    );
                }

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Finalización de audiencia",
                        "FINALIZACION",
                        "Audiencia #" + idAudiencia
                );

                con.commit();

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public byte[] concluirDemanda(
            int idAudiencia,
            int idAbogado,
            String resolucion,
            String sentido)
            throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);

        resolucion = limpiarTexto(resolucion);

        if (resolucion == null || resolucion.isBlank()) {

            throw new IllegalArgumentException(
                    "Debes redactar la resolución definitiva."
            );
        }

        validarLongitud(
                resolucion,
                16000,
                "Resolución definitiva"
        );

        if (!"FAVOR_DEMANDANTE".equals(sentido)
                && !"FAVOR_DEMANDADO".equals(sentido)
                && !"ACUERDO_PARTES".equals(sentido)) {

            throw new IllegalArgumentException(
                    "Selecciona un sentido de resolución válido."
            );
        }

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                validarAudienciaEnProceso(
                        con,
                        idAudiencia,
                        idAbogado
                );

                if (desarrolloDAO.tieneAsistenciasPendientes(
                        con,
                        idAudiencia)) {

                    throw new IllegalArgumentException(
                            "Registra todas las asistencias."
                    );
                }

                if (desarrolloDAO.tieneParticipantesObligatoriosAusentes(
                        con,
                        idAudiencia)) {

                    throw new IllegalArgumentException(
                            "Existen participantes obligatorios ausentes."
                    );
                }

                if (!desarrolloDAO.tieneActaGuardada(
                        con,
                        idAudiencia)) {

                    throw new IllegalArgumentException(
                            "Debes guardar el acta."
                    );
                }

                String folio =
                        desarrolloDAO.obtenerFolioAudiencia(
                                con,
                                idAudiencia,
                                idAbogado
                        );

                if (folio == null) {

                    throw new IllegalArgumentException(
                            "No se encontró un expediente activo."
                    );
                }


                boolean resolucionRegistrada =
                        desarrolloDAO.registrarResolucion(
                                con,
                                folio,
                                idAbogado,
                                resolucion,
                                sentido
                        );

                if (!resolucionRegistrada) {

                    throw new SQLException(
                            "No fue posible registrar la resolución."
                    );
                }

                boolean audienciaFinalizada =
                        desarrolloDAO.finalizarAudiencia(
                                con,
                                idAudiencia,
                                idAbogado,
                                LocalDateTime.now(
                                        java.time.ZoneId.of(
                                                "America/Mexico_City"
                                        )
                                )
                        );

                if (!audienciaFinalizada) {

                    throw new SQLException(
                            "No fue posible finalizar la audiencia."
                    );
                }

                boolean expedienteConcluido =
                        desarrolloDAO.concluirExpediente(
                                con,
                                folio
                        );

                if (!expedienteConcluido) {

                    throw new SQLException(
                            "No fue posible concluir el expediente."
                    );
                }

                byte[] pdf = generarPdfExpediente(
                        con,
                        folio,
                        idAbogado
                );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Finalización de audiencia",
                        "FINALIZACION",
                        "Audiencia #" + idAudiencia
                );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Registro de resolución definitiva",
                        "CREACION",
                        "Folio " + folio
                );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Conclusión de expediente",
                        "FINALIZACION",
                        "Folio " + folio
                );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Generación de PDF del expediente",
                        "CREACION",
                        "Folio " + folio
                );

                con.commit();
                return pdf;


            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    private String validarFormatoActa(String acta) {

        if (acta == null) {

            return null;
        }

        validarLongitud(
                acta,
                100000,
                "El acta de audiencia"
        );

        String marca = "<!--ACTA_HTML_V1-->";

        if (!acta.startsWith(marca)) {

            throw new IllegalArgumentException(
                    "El formato del acta no es válido."
            );
        }

        String html = acta.substring(marca.length());

        java.util.regex.Pattern etiqueta =
                java.util.regex.Pattern.compile(
                        "<(/?)(p|div|br|span|b|strong|i|em|u|s|strike|font|ul|ol|li)([^<>]*)>"
                );

        java.util.regex.Pattern atributo =
                java.util.regex.Pattern.compile(
                        "\\s+(style|face|size|color|align)=\"([^\"<>]*)\""
                );

        java.util.ArrayDeque<String> abiertas =
                new java.util.ArrayDeque<>();

        int posicion = 0;

        while (posicion < html.length()) {

            int inicio = html.indexOf('<', posicion);

            if (inicio < 0) {

                break;
            }

            java.util.regex.Matcher m =
                    etiqueta.matcher(html);

            m.region(inicio, html.length());

            if (!m.lookingAt()) {

                throw formatoInvalido();
            }

            String nombre = m.group(2);

            String atributos = m.group(3);

            if (!m.group(1).isEmpty()) {

                if (!atributos.isEmpty()
                        || abiertas.isEmpty()
                        || !abiertas.pop().equals(nombre)) {

                    throw formatoInvalido();
                }

            } else {

                java.util.regex.Matcher a =
                        atributo.matcher(atributos);

                int fin = 0;

                java.util.Set<String> usados =
                        new java.util.HashSet<>();

                while (a.find()) {

                    if (a.start() != fin
                            || !usados.add(a.group(1))) {

                        throw formatoInvalido();
                    }

                    String valor = a.group(2)
                            .replace("&quot;", "\"");

                    boolean valido = switch (a.group(1)) {

                        case "style" ->
                                estiloActaValido(valor);

                        case "face" ->
                                nombre.equals("font")
                                        && fuenteActaValida(valor);

                        case "size" ->
                                nombre.equals("font")
                                        && valor.matches("[1-7]");

                        case "color" ->
                                nombre.equals("font")
                                        && valor.matches("#[0-9a-fA-F]{6}");

                        case "align" ->
                                valor.matches("left|center|right|justify");

                        default -> false;
                    };

                    if (!valido) {

                        throw formatoInvalido();
                    }

                    fin = a.end();
                }

                if (fin != atributos.length()) {

                    throw formatoInvalido();
                }

                if (!nombre.equals("br")) {

                    abiertas.push(nombre);
                }
            }

            posicion = m.end();
        }

        if (!abiertas.isEmpty()) {

            throw formatoInvalido();
        }

        String texto = html
                .replaceAll("<[^<>]*>", "")
                .replace("&nbsp;", " ")
                .replace('\u00a0', ' ');

        return texto.isBlank() ? marca : acta;
    }

    private IllegalArgumentException formatoInvalido() {

        return new IllegalArgumentException(
                "El acta contiene formato no permitido."
        );
    }

    private boolean fuenteActaValida(String valor) {

        return List.of(
                "Arial",
                "Georgia",
                "Times New Roman",
                "Verdana",
                "Calibri"
        ).contains(
                valor.replace("'", "")
                        .replace("\"", "")
        );
    }

    private boolean estiloActaValido(String estilo) {

        for (String regla : estilo.split(";")) {

            if (regla.isBlank()) {

                continue;
            }

            String[] partes = regla.split(":", 2);

            if (partes.length != 2) {

                return false;
            }

            String valor = partes[1].trim();

            boolean valido = switch (partes[0].trim()) {

                case "color", "background-color" ->
                        valor.matches(
                                "(?i)#[0-9a-f]{3,8}|rgba?\\([0-9., %]+\\)"
                        );

                case "font-family" ->
                        fuenteActaValida(valor);

                case "font-size" ->
                        valor.matches(
                                "[0-9]{1,2}(px|pt)|xx-small|x-small|small|medium|large|x-large|xx-large|xxx-large"
                        );

                case "text-align" ->
                        valor.matches(
                                "left|center|right|justify"
                        );

                case "font-weight" ->
                        valor.matches(
                                "bold|normal|700|400"
                        );

                case "font-style" ->
                        valor.matches(
                                "italic|normal"
                        );

                case "text-decoration-line" ->
                        valor.matches(
                                "(underline|line-through)( (underline|line-through))?"
                        );

                default -> false;
            };

            if (!valido) {

                return false;
            }
        }

        return true;
    }
    private byte[] generarPdfExpediente(
            Connection con,
            String folio,
            int idAbogado)
            throws SQLException {

        List<DesarrolloAudiencia> audiencias =
                desarrolloDAO.listarAudienciasExpediente(
                        con,
                        folio,
                        idAbogado
                );

        if (audiencias.isEmpty()) {

            throw new IllegalArgumentException(
                    "No existen audiencias registradas en el expediente."
            );
        }

        java.util.Map<String, String> resolucion =
                desarrolloDAO.obtenerResolucionExpediente(
                        con,
                        folio,
                        idAbogado
                );

        if (resolucion.isEmpty()) {

            throw new IllegalArgumentException(
                    "No existe una resolución definitiva."
            );
        }

        List<java.util.Map<String, String>> peritajes =
                desarrolloDAO.listarPeritajesExpediente(
                        con,
                        folio,
                        idAbogado
                );

        byte[] pdf = ExpedientePdfGenerator.generar(
                audiencias,
                resolucion,
                peritajes
        );

        if (pdf == null || pdf.length == 0) {

            throw new IllegalStateException(
                    "No fue posible generar el PDF del expediente."
            );
        }

        return pdf;
    }
    public byte[] obtenerPdfExpediente(
            int idAudiencia,
            int idAbogado)
            throws SQLException {

        validarIdentificadores(
                idAudiencia,
                idAbogado
        );

        try (Connection con = ConexionBD.obtener()) {

            con.setAutoCommit(false);

            try {

                String folio =
                        desarrolloDAO.obtenerFolioParaPdf(
                                con,
                                idAudiencia,
                                idAbogado
                        );

                if (folio == null) {

                    throw new IllegalArgumentException(
                            "El expediente no está concluido o no tienes autorización para consultar el documento."
                    );
                }

                byte[] pdf = generarPdfExpediente(
                        con,
                        folio,
                        idAbogado
                );

                bitacoraService.registrar(
                        con,
                        idAbogado,
                        "Consulta de PDF del expediente",
                        "CONSULTA",
                        "Folio " + folio
                );

                con.commit();

                return pdf;

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }
        }
    }

    public record VistaPreviaPdf(byte[] pdf, String token) { }

    public VistaPreviaPdf obtenerVistaPreviaPdf(
            int idAudiencia, int idAbogado,
            String resolucion, String sentido) throws SQLException {

        validarIdentificadores(idAudiencia, idAbogado);
        resolucion = limpiarTexto(resolucion);
        if (resolucion == null) {
            throw new IllegalArgumentException("Debes redactar la resolución.");
        }
        validarLongitud(resolucion, 16000, "Resolución definitiva");
        if (!List.of("FAVOR_DEMANDANTE", "FAVOR_DEMANDADO", "ACUERDO_PARTES")
                .contains(sentido == null ? "" : sentido)) {
            throw new IllegalArgumentException("Selecciona un sentido válido.");
        }

        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                validarAudienciaEnProceso(con, idAudiencia, idAbogado);
                if (desarrolloDAO.tieneAsistenciasPendientes(con, idAudiencia)
                        || desarrolloDAO.tieneParticipantesObligatoriosAusentes(con, idAudiencia)) {
                    throw new IllegalArgumentException("Revisa las asistencias.");
                }
                if (!desarrolloDAO.tieneActaGuardada(con, idAudiencia)) {
                    throw new IllegalArgumentException("Debes guardar el acta.");
                }
                String folio = desarrolloDAO.obtenerFolioAudiencia(con, idAudiencia, idAbogado);
                if (folio == null) {
                    throw new IllegalArgumentException("No se encontró un expediente activo.");
                }
                VistaPreviaPdf resultado = prepararVistaPrevia(
                        con, folio, idAudiencia, idAbogado, resolucion, sentido);
                con.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private VistaPreviaPdf prepararVistaPrevia(
            Connection con, String folio, int idAudiencia, int idAbogado,
            String resolucion, String sentido) throws SQLException {

        List<DesarrolloAudiencia> audiencias =
                desarrolloDAO.listarAudienciasVistaPrevia(con, folio, idAbogado);
        DesarrolloAudiencia actual = audiencias.stream()
                .filter(a -> a.getAudiencia().getIdAudiencia() == idAudiencia)
                .findFirst().orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la audiencia actual."));

        java.util.Map<String, String> borrador = new java.util.LinkedHashMap<>();
        borrador.put("folio", folio);
        borrador.put("resolucion", resolucion);
        borrador.put("sentido", sentido);
        borrador.put("abogado", actual.getAudiencia().getAbogado());

        List<java.util.Map<String, String>> peritajes =
                desarrolloDAO.listarPeritajesVistaPrevia(con, folio, idAbogado);

        byte[] pdf = ExpedientePdfGenerator.generarVistaPrevia(audiencias, borrador, peritajes);
        if (pdf == null || pdf.length == 0) {
            throw new IllegalStateException("No fue posible generar la vista previa.");
        }
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            digest.update((idAudiencia + ":" + idAbogado + ":").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            String token = java.util.HexFormat.of().formatHex(digest.digest(pdf));
            return new VistaPreviaPdf(pdf, token);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException("No fue posible verificar la revisión.", e);
        }
    }

    public List<java.util.Map<String, String>> consultarDictamenes(
            int idAudiencia, int idAbogado) throws SQLException {
        validarIdentificadores(idAudiencia, idAbogado);
        try (Connection con = ConexionBD.obtener()) {
            con.setAutoCommit(false);
            try {
                validarAudienciaEnProceso(con, idAudiencia, idAbogado);
                String folio = desarrolloDAO.obtenerFolioAudiencia(con, idAudiencia, idAbogado);
                if (folio == null) {
                    throw new IllegalArgumentException("No se encontró el expediente.");
                }
                List<java.util.Map<String, String>> dictamenes =
                        desarrolloDAO.listarPeritajesVistaPrevia(con, folio, idAbogado)
                                .stream().filter(p -> p.get("dictamen") != null).toList();
                for (java.util.Map<String, String> dictamen : dictamenes) {
                    dictamen.put("dictamen", ExpedientePdfGenerator.htmlATexto(dictamen.get("dictamen")));
                }
                con.commit();
                return dictamenes;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
