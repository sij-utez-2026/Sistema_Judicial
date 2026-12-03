package mx.edu.utez.sij.audiencias.service;

import mx.edu.utez.sij.audiencias.model.AudienciaRecibida;
import mx.edu.utez.sij.audiencias.model.DesarrolloAudiencia;
import mx.edu.utez.sij.audiencias.model.ParticipanteAudiencia;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.LinkedHashMap;

import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

public final class ExpedientePdfGenerator {

    private static final Charset PDF_CHARSET =
            Charset.forName("windows-1252");

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final String MARCA_HTML =
            "<!--ACTA_HTML_V1-->";

    private static final String VERDE =
            "0.16 0.29 0.22";

    private static final String GRIS =
            "0.35 0.35 0.35";

    private static final String NEGRO =
            "0.15 0.15 0.15";

    private static final String FONDO =
            "0.96 0.97 0.96";

    private static final String BORDE =
            "0.82 0.85 0.83";

    private ExpedientePdfGenerator() {
    }

    public static byte[] generar(
            List<DesarrolloAudiencia> audiencias,
            Map<String, String> resolucion,
            List<Map<String, String>> peritajes) {

        return generarDocumento(audiencias, resolucion, peritajes, false);
    }

    public static byte[] generarVistaPrevia(
            List<DesarrolloAudiencia> audiencias,
            Map<String, String> resolucion,
            List<Map<String, String>> peritajes) {

        return generarDocumento(audiencias, resolucion, peritajes, true);
    }

    private static byte[] generarDocumento(
            List<DesarrolloAudiencia> audiencias,
            Map<String, String> resolucion,
            List<Map<String, String>> peritajes,
            boolean borrador) {

        if (audiencias == null || audiencias.isEmpty()) {

            throw new IllegalArgumentException(
                    "No existen audiencias para generar el PDF."
            );
        }

        if (resolucion == null || resolucion.isEmpty()) {

            throw new IllegalArgumentException(
                    "No existe contenido de resolución."
            );
        }

        AudienciaRecibida datos =
                audiencias.get(0).getAudiencia();

        Documento documento = new Documento(
                datos.getNumExpediente(), borrador
        );

        documento.titulo(
                "ACTA Y RESOLUCIÓN DEL EXPEDIENTE"
        );

        documento.seccion("I. DATOS GENERALES");

        documento.filaDatos(
                "Expediente",
                visible(datos.getNumExpediente()),
                "Folio",
                visible(datos.getFolio())
        );

        documento.filaDatos(
                "Materia",
                visible(datos.getMateria()),
                "Distrito",
                visible(datos.getDistrito())
        );

        documento.filaDatos(
                "Juzgado",
                visible(datos.getJuzgado()),
                "Mesa",
                visible(datos.getMesa())
        );

        documento.filaDatos(
                "Demandante",
                visible(datos.getDemandante()),
                "Demandado",
                visible(datos.getDemandado())
        );

        documento.filaDatos(
                "Fecha de recepción",
                fecha(datos.getFechaRecepcion()),
                "Estado del expediente",
                documento.borrador ? "ACTIVO" : "CONCLUIDO"
        );

        documento.filaDatos(
                "Abogado responsable de la resolución",
                visible(resolucion.get("abogado")),
                "",
                ""
        );

        documento.espacio();

        documento.subtitulo(
                "Descripción de la demanda"
        );

        documento.texto(
                visible(datos.getDescripcion())
        );

        documento.seccion(
                "II. HISTORIAL DE AUDIENCIAS"
        );

        documento.texto(
                "Total de registros de audiencia: "
                        + audiencias.size()
        );

        for (int i = 0; i < audiencias.size(); i++) {

            documento.espacio();

            agregarAudiencia(
                    documento,
                    audiencias.get(i),
                    i + 1
            );
        }

        agregarPeritajes(
                documento,
                peritajes
        );

        agregarResolucion(
                documento,
                resolucion
        );

        agregarFirmasResolucion(
                documento,
                audiencias,
                resolucion
        );

        return construirPdf(documento);
    }

    private static void agregarAudiencia(
            Documento documento,
            DesarrolloAudiencia desarrollo,
            int numero) {

        AudienciaRecibida audiencia =
                desarrollo.getAudiencia();

        documento.encabezadoAudiencia(
                "AUDIENCIA " + numero
        );

        documento.filaDatos(
                "Identificador",
                String.valueOf(
                        audiencia.getIdAudiencia()
                ),
                "Estado",
                estadoAudiencia(
                        audiencia.getEstado()
                )
        );

        documento.filaDatos(
                "Abogado responsable",
                visible(audiencia.getAbogado()),
                "Mesa",
                visible(audiencia.getMesa())
        );

        documento.filaDatos(
                "Distrito",
                visible(audiencia.getDistrito()),
                "Juzgado",
                visible(audiencia.getJuzgado())
        );

        documento.filaDatos(
                "Fecha y hora programada",
                fecha(audiencia.getFechaHoraInicio()),
                "Fecha y hora de inicio real",
                fecha(desarrollo.getFechaHoraInicioReal())
        );

        documento.filaDatos(
                "Fecha y hora de finalización",
                documento.borrador && desarrollo.getFechaHoraFinReal() == null
                        ? "Pendiente de finalización"
                        : fecha(desarrollo.getFechaHoraFinReal()),
                "",
                ""
        );

        if (tieneContenido(
                desarrollo.getMotivoReprogramacion())) {

            documento.espacio();

            documento.subtitulo(
                    "Motivo de suspensión o reprogramación"
            );

            documento.texto(
                    desarrollo.getMotivoReprogramacion()
            );
        }

        documento.espacio();

        agregarParticipantes(
                documento,
                desarrollo.getParticipantes()
        );

        documento.espacio();

        agregarActa(
                documento,
                desarrollo
        );
    }

    private static void agregarParticipantes(
            Documento documento,
            List<ParticipanteAudiencia> participantes) {

        documento.subtitulo(
                "Registro de participantes y asistencias"
        );

        if (participantes == null
                || participantes.isEmpty()) {

            documento.texto(
                    "No existen participantes registrados."
            );

            return;
        }

        documento.encabezadoTablaParticipantes();

        for (ParticipanteAudiencia participante :
                participantes) {

            documento.filaParticipante(
                    nombreParticipante(participante),
                    rolParticipante(
                            participante.getRolParticipante()
                    ),
                    asistencia(
                            participante.getAsistencia()
                    ),
                    participante.isObligatorio()
                            ? "Sí"
                            : "No"
            );

            if (tieneContenido(
                    participante.getMotivoAusencia())) {

                documento.texto(
                        "Motivo de ausencia de "
                                + nombreParticipante(participante)
                                + ": "
                                + participante.getMotivoAusencia()
                );

                documento.espacio();
            }
        }
    }

    private static void agregarActa(
            Documento documento,
            DesarrolloAudiencia desarrollo) {

        documento.subtitulo(
                "DESARROLLO COMPLETO DE LA AUDIENCIA"
        );

        String acta =
                desarrollo.getActaAudiencia();

        boolean actaHtml =
                acta != null
                        && acta.startsWith(MARCA_HTML);

        if (actaHtml) {

            String contenido = acta.substring(
                    MARCA_HTML.length()
            );

            String texto = htmlATexto(contenido);

            if (tieneContenido(texto)) {

                documento.texto(texto);

            } else {

                documento.texto(
                        "No existe contenido registrado en el acta."
                );
            }

        } else {

            agregarDeclaracion(
                    documento,
                    "Declaración del demandante",
                    desarrollo.getDeclaracionDemandante()
            );

            agregarDeclaracion(
                    documento,
                    "Declaración del demandado",
                    desarrollo.getDeclaracionDemandado()
            );

            agregarDeclaracion(
                    documento,
                    "Declaraciones de representantes legales",
                    desarrollo.getDeclaracionRepresentantes()
            );

            if (tieneContenido(acta)) {

                documento.subtitulo(
                        "Acta de audiencia"
                );

                documento.texto(acta);

            } else {

                documento.texto(
                        "No existe contenido registrado en el acta."
                );
            }
        }

        documento.espacio();
    }

    private static void agregarDeclaracion(
            Documento documento,
            String titulo,
            String contenido) {

        if (tieneContenido(contenido)) {

            documento.subtitulo(titulo);

            documento.texto(contenido);

            documento.espacio();
        }
    }

    private static void agregarPeritajes(
            Documento documento,
            List<Map<String, String>> peritajes) {

        documento.seccion(
                "III. SOLICITUDES DE PERITAJES"
        );

        if (peritajes == null
                || peritajes.isEmpty()) {

            documento.texto(
                    "No se registraron solicitudes de peritos."
            );

            return;
        }

        documento.encabezadoTablaPeritajes();

        for (Map<String, String> peritaje :
                peritajes) {

            documento.filaPeritaje(
                    visible(peritaje.get("idSolicitud")),
                    visible(peritaje.get("materia")),
                    visible(peritaje.get("estado"))
            );
        }

        for (Map<String, String> peritaje : peritajes) {
            String dictamen = htmlATexto(peritaje.get("dictamen"));
            if (!dictamen.isBlank()) {
                documento.espacio();
                documento.subtitulo("DICTAMEN PERICIAL - Solicitud #" + visible(peritaje.get("idSolicitud")));
                documento.texto(dictamen);
            }
        }

        documento.espacio();
    }

    private static void agregarResolucion(
            Documento documento,
            Map<String, String> resolucion) {

        documento.seccion(
                documento.borrador ? "IV. RESOLUCIÓN PRELIMINAR" : "IV. RESOLUCIÓN DEFINITIVA"
        );

        documento.filaDatos(
                "Número de resolución",
                documento.borrador ? "Pendiente de asignación" : visible(resolucion.get("idResolucion")),
                "Folio",
                visible(resolucion.get("folio"))
        );

        documento.filaDatos(
                "Fecha de resolución",
                documento.borrador ? "Pendiente de confirmación" : visible(resolucion.get("fechaResolucion")),
                "Abogado responsable",
                visible(resolucion.get("abogado"))
        );

        documento.filaDatos(
                "Sentido de la resolución",
                sentidoResolucion(
                        resolucion.get("sentido")
                ),
                "Estado del expediente",
                documento.borrador ? "ACTIVO" : "CONCLUIDO"
        );

        documento.espacio();

        documento.subtitulo(
                "CONTENIDO DE LA RESOLUCIÓN"
        );

        documento.texto(
                visible(resolucion.get("resolucion"))
        );

        documento.espacio();
    }

    private static void agregarFirmasResolucion(
            Documento documento,
            List<DesarrolloAudiencia> audiencias,
            Map<String, String> resolucion) {

        Map<String, String[]> firmantes =
                new LinkedHashMap<>();

        for (DesarrolloAudiencia desarrollo :
                audiencias) {

            List<ParticipanteAudiencia> participantes =
                    desarrollo.getParticipantes();

            if (participantes != null) {

                for (ParticipanteAudiencia participante :
                        participantes) {

                    if (Boolean.TRUE.equals(
                            participante.getAsistencia())) {

                        String nombre =
                                nombreParticipante(
                                        participante
                                );

                        String rol =
                                rolParticipante(
                                        participante
                                                .getRolParticipante()
                                );

                        if (tieneContenido(nombre)) {

                            String clave =
                                    claveFirma(nombre, rol);

                            firmantes.putIfAbsent(
                                    clave,
                                    new String[]{
                                            nombre,
                                            rol
                                    }
                            );
                        }
                    }
                }
            }

            String abogado =
                    desarrollo.getAudiencia()
                            .getAbogado();

            if (desarrollo.getFechaHoraInicioReal() != null
                    && tieneContenido(abogado)) {

                firmantes.putIfAbsent(
                        claveFirma(abogado, "abogado"),
                        new String[]{
                                abogado,
                                "Abogado de audiencia"
                        }
                );
            }
        }

        String abogadoResolucion =
                resolucion.get("abogado");

        if (tieneContenido(abogadoResolucion)) {

            String claveAbogado =
                    claveFirma(
                            abogadoResolucion,
                            "abogado"
                    );

            firmantes.remove(claveAbogado);

            firmantes.put(
                    claveAbogado,
                    new String[]{
                            abogadoResolucion,
                            "Abogado responsable de la resolución"
                    }
            );
        }

        List<String[]> firmas =
                new ArrayList<>(
                        firmantes.values()
                );

        documento.comprobarEspacio(135);

        documento.seccion(documento.borrador ? "V. FIRMAS PREVISTAS" : "V. FIRMAS");

        if (firmas.isEmpty()) {

            documento.texto(
                    "No existen firmantes registrados."
            );

            return;
        }

        for (int i = 0; i < firmas.size(); i += 2) {

            String[] izquierda =
                    firmas.get(i);

            String[] derecha =
                    i + 1 < firmas.size()
                            ? firmas.get(i + 1)
                            : null;

            documento.filaFirmas(
                    izquierda,
                    derecha
            );
        }
    }

    private static String claveFirma(
            String nombre,
            String rol) {

        return textoSeguro(nombre)
                .trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT)
                + "|"
                + textoSeguro(rol)
                .toLowerCase(Locale.ROOT);
    }

    private static String nombreParticipante(
            ParticipanteAudiencia participante) {

        return (
                textoSeguro(participante.getNombre())
                        + " "
                        + textoSeguro(
                        participante.getApellidoPaterno()
                )
                        + " "
                        + textoSeguro(
                        participante.getApellidoMaterno()
                )
        ).trim().replaceAll("\\s+", " ");
    }

    private static String rolParticipante(
            String rol) {

        if (rol == null) {
            return "No registrado";
        }

        return switch (rol) {

            case "DEMANDANTE" ->
                    "Demandante";

            case "DEMANDADO" ->
                    "Demandado";

            case "REP_LEGAL" ->
                    "Representante legal";

            case "PERITO" ->
                    "Perito";

            case "TESTIGO" ->
                    "Testigo";

            case "OTRO" ->
                    "Otro participante";

            default -> rol;
        };
    }

    private static String estadoAudiencia(
            String estado) {

        if (estado == null) {
            return "No registrado";
        }

        return switch (estado) {

            case "PROGRAMADA" ->
                    "Programada";

            case "EN_PROCESO" ->
                    "En proceso";

            case "CELEBRADA" ->
                    "Celebrada";

            case "SUSPENDIDA_POR_INASISTENCIA" ->
                    "Suspendida por inasistencia";

            case "REPROGRAMADA" ->
                    "Reprogramada";

            default -> estado;
        };
    }

    private static String sentidoResolucion(
            String sentido) {

        if (sentido == null) {
            return "No registrado";
        }

        return switch (sentido) {

            case "FAVOR_DEMANDANTE" ->
                    "A favor del demandante";

            case "FAVOR_DEMANDADO" ->
                    "A favor del demandado";

            case "ACUERDO_PARTES" ->
                    "Acuerdo entre las partes";

            default -> sentido;
        };
    }

    private static String asistencia(
            Boolean asistencia) {

        if (asistencia == null) {
            return "Sin registrar";
        }

        return asistencia
                ? "Presente"
                : "Ausente";
    }

    private static String fecha(
            LocalDateTime fecha) {

        return fecha == null
                ? "No registrada"
                : fecha.format(FORMATO_FECHA);
    }

    private static boolean tieneContenido(
            String texto) {

        return texto != null
                && !texto.isBlank();
    }

    private static String textoSeguro(
            String texto) {

        return texto == null
                ? ""
                : texto;
    }

    private static String visible(
            String texto) {

        return tieneContenido(texto)
                ? texto
                : "No registrado";
    }

    public static String htmlATexto(
            String html) {

        if (html == null || html.isBlank()) {
            return "";
        }

        StringBuilder texto =
                new StringBuilder();

        try {

            new ParserDelegator().parse(
                    new StringReader(html),

                    new HTMLEditorKit.ParserCallback() {

                        @Override
                        public void handleText(
                                char[] data,
                                int pos) {

                            texto.append(data);
                        }

                        @Override
                        public void handleStartTag(
                                HTML.Tag tag,
                                MutableAttributeSet atributos,
                                int pos) {

                            if (tag == HTML.Tag.LI) {

                                saltoLinea(texto);

                                texto.append("- ");

                            } else if (
                                    tag == HTML.Tag.P
                                            || tag == HTML.Tag.DIV
                                            || tag == HTML.Tag.UL
                                            || tag == HTML.Tag.OL) {

                                saltoLinea(texto);
                            }
                        }

                        @Override
                        public void handleEndTag(
                                HTML.Tag tag,
                                int pos) {

                            if (tag == HTML.Tag.P
                                    || tag == HTML.Tag.DIV
                                    || tag == HTML.Tag.LI
                                    || tag == HTML.Tag.UL
                                    || tag == HTML.Tag.OL) {

                                saltoLinea(texto);
                            }
                        }

                        @Override
                        public void handleSimpleTag(
                                HTML.Tag tag,
                                MutableAttributeSet atributos,
                                int pos) {

                            if (tag == HTML.Tag.BR) {

                                texto.append('\n');
                            }
                        }
                    },

                    true
            );

        } catch (java.io.IOException ex) {

            throw new IllegalStateException(
                    "No fue posible procesar el contenido del acta.",
                    ex
            );
        }

        return texto.toString()
                .replace('\u00a0', ' ')
                .strip();
    }

    private static void saltoLinea(
            StringBuilder texto) {

        if (!texto.isEmpty()
                && texto.charAt(
                texto.length() - 1
        ) != '\n') {

            texto.append('\n');
        }
    }

    private static float medirTexto(
            String texto,
            String fuente,
            int tamano) {

        java.awt.Font font =
                new java.awt.Font(
                        "SansSerif",
                        "F2".equals(fuente)
                                ? java.awt.Font.BOLD
                                : java.awt.Font.PLAIN,
                        tamano
                );

        java.awt.font.FontRenderContext contexto =
                new java.awt.font.FontRenderContext(
                        null,
                        true,
                        true
                );

        return (float) font
                .getStringBounds(
                        textoSeguro(texto),
                        contexto
                )
                .getWidth();
    }

    private static List<String> envolver(
            String texto,
            float ancho,
            String fuente,
            int tamano) {

        List<String> lineas =
                new ArrayList<>();

        String normalizado =
                textoSeguro(texto)
                        .replace("\r\n", "\n")
                        .replace('\r', '\n')
                        .replace("\t", "    ");

        for (String parrafo :
                normalizado.split("\n", -1)) {

            String restante = parrafo;

            if (restante.isEmpty()) {

                lineas.add("");

                continue;
            }

            while (medirTexto(
                    restante,
                    fuente,
                    tamano
            ) > ancho) {

                int corte = 0;

                for (int i = 1;
                     i <= restante.length();
                     i++) {

                    String fragmento =
                            restante.substring(0, i);

                    if (medirTexto(
                            fragmento,
                            fuente,
                            tamano
                    ) > ancho) {

                        break;
                    }

                    corte = i;
                }

                if (corte == 0) {
                    corte = 1;
                }

                int espacio =
                        restante.lastIndexOf(
                                ' ',
                                corte
                        );

                if (espacio > 0) {
                    corte = espacio;
                }

                lineas.add(
                        restante.substring(0, corte)
                );

                restante = restante
                        .substring(corte)
                        .stripLeading();
            }

            lineas.add(restante);
        }

        return lineas;
    }

    private static final class Documento {

        private final String expediente;
        private final boolean borrador;

        private final List<StringBuilder> paginas =
                new ArrayList<>();

        private StringBuilder pagina;

        private float posicionY;

        private Documento(
                String expediente, boolean borrador) {

            this.borrador = borrador;

            this.expediente =
                    visible(expediente);

            nuevaPagina();
        }

        private void nuevaPagina() {

            pagina =
                    new StringBuilder();

            paginas.add(pagina);

            rectangulo(
                    pagina,
                    54,
                    765,
                    504,
                    5,
                    VERDE
            );

            textoCentrado(
                    pagina,
                    "PODER JUDICIAL DEL ESTADO DE MORELOS",
                    "F2",
                    12,
                    306,
                    745,
                    VERDE
            );

            textoCentrado(
                    pagina,
                    "TRIBUNAL SUPERIOR DE JUSTICIA",
                    "F2",
                    11,
                    306,
                    728,
                    VERDE
            );

            textoCentrado(
                    pagina,
                    "Sistema Judicial Integral",
                    "F1",
                    9,
                    306,
                    713,
                    GRIS
            );

            dibujarLinea(
                    pagina,
                    54,
                    702,
                    558,
                    702,
                    VERDE
            );

            posicionY = 680;

            if (borrador) {
                textoCentrado(pagina,
                        "BORRADOR - NO VÁLIDO COMO DOCUMENTO DEFINITIVO",
                        "F2", 11, 306, posicionY, "0.65 0.20 0.15");
                posicionY -= 25;
            }
        }

        private void comprobarEspacio(
                float espacio) {

            if (posicionY - espacio < 65) {

                nuevaPagina();
            }
        }

        private void titulo(
                String texto) {

            comprobarEspacio(40);

            textoCentrado(
                    pagina,
                    texto,
                    "F2",
                    15,
                    306,
                    posicionY,
                    VERDE
            );

            posicionY -= 28;
        }

        private void seccion(
                String texto) {

            comprobarEspacio(75);

            posicionY -= 10;

            rectangulo(
                    pagina,
                    54,
                    posicionY - 9,
                    504,
                    26,
                    VERDE
            );

            escribirTexto(
                    pagina,
                    texto,
                    "F2",
                    11,
                    65,
                    posicionY,
                    "1 1 1"
            );

            posicionY -= 25;
        }

        private void encabezadoAudiencia(
                String texto) {

            comprobarEspacio(90);

            rectangulo(
                    pagina,
                    54,
                    posicionY - 8,
                    504,
                    25,
                    FONDO
            );

            rectangulo(
                    pagina,
                    54,
                    posicionY - 8,
                    4,
                    25,
                    VERDE
            );

            escribirTexto(
                    pagina,
                    texto,
                    "F2",
                    11,
                    66,
                    posicionY,
                    VERDE
            );

            posicionY -= 27;
        }

        private void subtitulo(
                String texto) {

            comprobarEspacio(42);

            agregar(
                    texto,
                    "F2",
                    11,
                    17,
                    VERDE
            );
        }

        private void negrita(
                String texto) {

            agregar(
                    texto,
                    "F2",
                    11,
                    15,
                    NEGRO
            );
        }

        private void texto(
                String texto) {

            agregar(
                    texto,
                    "F1",
                    11,
                    15,
                    NEGRO
            );
        }

        private void agregar(
                String texto,
                String fuente,
                int tamano,
                int interlineado,
                String color) {

            for (String linea :
                    envolver(
                            texto,
                            490,
                            fuente,
                            tamano
                    )) {

                comprobarEspacio(
                        interlineado
                );

                escribirTexto(
                        pagina,
                        linea,
                        fuente,
                        tamano,
                        54,
                        posicionY,
                        color
                );

                posicionY -= interlineado;
            }
        }

        private void espacio() {

            posicionY -= 9;
        }

        private void filaDatos(
                String etiqueta1,
                String valor1,
                String etiqueta2,
                String valor2) {

            boolean unaColumna =
                    !tieneContenido(etiqueta2);

            float anchoPrimero =
                    unaColumna ? 484 : 232;

            List<String> etiquetas1 =
                    envolver(
                            etiqueta1,
                            anchoPrimero,
                            "F2",
                            9
                    );

            List<String> etiquetas2 =
                    envolver(
                            etiqueta2,
                            232,
                            "F2",
                            9
                    );

            List<String> lineas1 =
                    envolver(
                            valor1,
                            anchoPrimero,
                            "F1",
                            10
                    );

            List<String> lineas2 =
                    envolver(
                            valor2,
                            232,
                            "F1",
                            10
                    );

            int cantidadEtiquetas =
                    Math.max(
                            etiquetas1.size(),
                            etiquetas2.size()
                    );

            int cantidadValores =
                    Math.max(
                            lineas1.size(),
                            lineas2.size()
                    );

            float altura =
                    15
                            + 12 * cantidadEtiquetas
                            + 13 * cantidadValores;

            comprobarEspacio(altura + 5);

            float superior =
                    posicionY + 8;

            float inferior =
                    superior - altura;

            rectangulo(
                    pagina,
                    54,
                    inferior,
                    504,
                    altura,
                    FONDO
            );

            if (!unaColumna) {

                dibujarLinea(
                        pagina,
                        306,
                        superior,
                        306,
                        inferior,
                        BORDE
                );
            }

            dibujarLinea(
                    pagina,
                    54,
                    inferior,
                    558,
                    inferior,
                    BORDE
            );

            float yEtiqueta =
                    superior - 13;

            float y = yEtiqueta;

            for (String linea : etiquetas1) {

                escribirTexto(
                        pagina,
                        linea,
                        "F2",
                        9,
                        64,
                        y,
                        VERDE
                );

                y -= 12;
            }

            if (!unaColumna) {

                y = yEtiqueta;

                for (String linea : etiquetas2) {

                    escribirTexto(
                            pagina,
                            linea,
                            "F2",
                            9,
                            316,
                            y,
                            VERDE
                    );

                    y -= 12;
                }
            }

            float yValor =
                    yEtiqueta
                            - 12 * cantidadEtiquetas
                            - 2;

            y = yValor;

            for (String linea : lineas1) {

                escribirTexto(
                        pagina,
                        linea,
                        "F1",
                        10,
                        64,
                        y,
                        NEGRO
                );

                y -= 13;
            }

            if (!unaColumna) {

                y = yValor;

                for (String linea : lineas2) {

                    escribirTexto(
                            pagina,
                            linea,
                            "F1",
                            10,
                            316,
                            y,
                            NEGRO
                    );

                    y -= 13;
                }
            }

            posicionY =
                    inferior - 8;
        }

        private void encabezadoTablaParticipantes() {

            encabezadoTabla(
                    new String[]{
                            "Participante",
                            "Rol",
                            "Asistencia",
                            "Obligatorio"
                    },
                    new float[]{
                            194,
                            125,
                            100,
                            85
                    }
            );
        }

        private void filaParticipante(
                String nombre,
                String rol,
                String asistencia,
                String obligatorio) {

            filaTabla(
                    new String[]{
                            nombre,
                            rol,
                            asistencia,
                            obligatorio
                    },
                    new float[]{
                            194,
                            125,
                            100,
                            85
                    },
                    true
            );
        }

        private void encabezadoTablaPeritajes() {

            encabezadoTabla(
                    new String[]{
                            "Solicitud",
                            "Materia",
                            "Estado"
                    },
                    new float[]{
                            100,
                            180,
                            224
                    }
            );
        }

        private void filaPeritaje(
                String solicitud,
                String materia,
                String estado) {

            filaTabla(
                    new String[]{
                            solicitud,
                            materia,
                            estado
                    },
                    new float[]{
                            100,
                            180,
                            224
                    },
                    false
            );
        }

        private void encabezadoTabla(
                String[] encabezados,
                float[] anchos) {

            comprobarEspacio(65);

            float superior =
                    posicionY + 8;

            float inferior =
                    superior - 25;

            rectangulo(
                    pagina,
                    54,
                    inferior,
                    504,
                    25,
                    VERDE
            );

            float x = 54;

            for (int i = 0;
                 i < encabezados.length;
                 i++) {

                escribirTexto(
                        pagina,
                        encabezados[i],
                        "F2",
                        9,
                        x + 8,
                        superior - 16,
                        "1 1 1"
                );

                x += anchos[i];
            }

            posicionY =
                    inferior - 8;
        }

        private void filaTabla(
                String[] valores,
                float[] anchos,
                boolean participantes) {

            List<List<String>> columnas =
                    new ArrayList<>();

            int maximo = 1;

            for (int i = 0;
                 i < valores.length;
                 i++) {

                List<String> lineas =
                        envolver(
                                valores[i],
                                anchos[i] - 16,
                                "F1",
                                10
                        );

                columnas.add(lineas);

                maximo = Math.max(
                        maximo,
                        lineas.size()
                );
            }

            float altura =
                    14 + 13 * maximo;

            if (posicionY - altura < 65) {

                nuevaPagina();

                if (participantes) {

                    encabezadoTablaParticipantes();

                } else {

                    encabezadoTablaPeritajes();
                }
            }

            float superior =
                    posicionY + 8;

            float inferior =
                    superior - altura;

            rectangulo(
                    pagina,
                    54,
                    inferior,
                    504,
                    altura,
                    FONDO
            );

            float x = 54;

            for (int i = 0;
                 i < columnas.size();
                 i++) {

                float y =
                        superior - 15;

                for (String linea :
                        columnas.get(i)) {

                    escribirTexto(
                            pagina,
                            linea,
                            "F1",
                            10,
                            x + 8,
                            y,
                            NEGRO
                    );

                    y -= 13;
                }

                x += anchos[i];

                if (i < columnas.size() - 1) {

                    dibujarLinea(
                            pagina,
                            x,
                            superior,
                            x,
                            inferior,
                            BORDE
                    );
                }
            }

            dibujarLinea(
                    pagina,
                    54,
                    inferior,
                    558,
                    inferior,
                    BORDE
            );

            posicionY =
                    inferior - 8;
        }

        private void filaFirmas(
                String[] izquierda,
                String[] derecha) {

            int cantidadIzquierda =
                    envolver(
                            izquierda[0],
                            220,
                            "F2",
                            10
                    ).size()
                            + envolver(
                            izquierda[1],
                            220,
                            "F1",
                            9
                    ).size();

            int cantidadDerecha =
                    derecha == null
                            ? 0
                            : envolver(
                            derecha[0],
                            220,
                            "F2",
                            10
                    ).size()
                            + envolver(
                            derecha[1],
                            220,
                            "F1",
                            9
                    ).size();

            float altura =
                    44 + 12 * Math.max(
                            cantidadIzquierda,
                            cantidadDerecha
                    );

            if (posicionY - altura - 8 < 65) {

                nuevaPagina();

                subtitulo(
                        "FIRMAS (CONTINUACIÓN)"
                );
            }

            float yFirma =
                    posicionY - 32;

            if (derecha == null) {

                dibujarFirma(
                        izquierda,
                        306,
                        yFirma
                );

            } else {

                dibujarFirma(
                        izquierda,
                        171,
                        yFirma
                );

                dibujarFirma(
                        derecha,
                        441,
                        yFirma
                );
            }

            posicionY -= altura;
        }

        private void dibujarFirma(
                String[] firma,
                float centro,
                float yFirma) {

            dibujarLinea(
                    pagina,
                    centro - 105,
                    yFirma,
                    centro + 105,
                    yFirma,
                    GRIS
            );

            float y =
                    yFirma - 13;

            for (String linea :
                    envolver(
                            firma[0],
                            220,
                            "F2",
                            10
                    )) {

                textoCentrado(
                        pagina,
                        linea,
                        "F2",
                        10,
                        centro,
                        y,
                        NEGRO
                );

                y -= 12;
            }

            for (String linea :
                    envolver(
                            firma[1],
                            220,
                            "F1",
                            9
                    )) {

                textoCentrado(
                        pagina,
                        linea,
                        "F1",
                        9,
                        centro,
                        y,
                        GRIS
                );

                y -= 12;
            }
        }
    }

    private static void rectangulo(
            StringBuilder contenido,
            float x,
            float y,
            float ancho,
            float alto,
            String color) {

        contenido.append("q\n");

        contenido.append(color)
                .append(" rg\n");

        contenido.append(numero(x))
                .append(" ")
                .append(numero(y))
                .append(" ")
                .append(numero(ancho))
                .append(" ")
                .append(numero(alto))
                .append(" re f\n");

        contenido.append("Q\n");
    }

    private static void textoCentrado(
            StringBuilder contenido,
            String texto,
            String fuente,
            int tamano,
            float centro,
            float y,
            String color) {

        float ancho =
                medirTexto(
                        texto,
                        fuente,
                        tamano
                );

        escribirTexto(
                contenido,
                texto,
                fuente,
                tamano,
                centro - ancho / 2,
                y,
                color
        );
    }

    private static void escribirTexto(
            StringBuilder contenido,
            String texto,
            String fuente,
            int tamano,
            float x,
            float y,
            String color) {

        contenido.append("BT\n");

        contenido.append(color)
                .append(" rg\n");

        contenido.append("/")
                .append(fuente)
                .append(" ")
                .append(tamano)
                .append(" Tf\n");

        contenido.append("1 0 0 1 ")
                .append(numero(x))
                .append(" ")
                .append(numero(y))
                .append(" Tm\n");

        contenido.append("(")
                .append(pdfEscape(texto))
                .append(") Tj\n");

        contenido.append("ET\n");
    }

    private static void dibujarLinea(
            StringBuilder contenido,
            float x1,
            float y1,
            float x2,
            float y2,
            String color) {

        contenido.append("q\n");

        contenido.append(color)
                .append(" RG\n");

        contenido.append("0.6 w\n");

        contenido.append(numero(x1))
                .append(" ")
                .append(numero(y1))
                .append(" m\n");

        contenido.append(numero(x2))
                .append(" ")
                .append(numero(y2))
                .append(" l\n");

        contenido.append("S\nQ\n");
    }

    private static String numero(
            float numero) {

        return String.format(
                Locale.ROOT,
                "%.2f",
                numero
        );
    }

    private static byte[] construirPdf(
            Documento documento) {

        List<byte[]> objetos =
                new ArrayList<>();

        objetos.add(bytes(
                "<< /Type /Catalog /Pages 2 0 R >>"
        ));

        StringBuilder referencias =
                new StringBuilder();

        int totalPaginas =
                documento.paginas.size();

        for (int i = 0;
             i < totalPaginas;
             i++) {

            int idPagina =
                    5 + (i * 2);

            referencias.append(idPagina)
                    .append(" 0 R ");
        }

        objetos.add(bytes(
                "<< /Type /Pages /Kids ["
                        + referencias
                        + "] /Count "
                        + totalPaginas
                        + " >>"
        ));

        objetos.add(bytes(
                "<< /Type /Font "
                        + "/Subtype /Type1 "
                        + "/BaseFont /Helvetica "
                        + "/Encoding /WinAnsiEncoding >>"
        ));

        objetos.add(bytes(
                "<< /Type /Font "
                        + "/Subtype /Type1 "
                        + "/BaseFont /Helvetica-Bold "
                        + "/Encoding /WinAnsiEncoding >>"
        ));

        for (int i = 0;
             i < totalPaginas;
             i++) {

            int idContenido =
                    6 + (i * 2);

            objetos.add(bytes(
                    "<< /Type /Page "
                            + "/Parent 2 0 R "
                            + "/MediaBox [0 0 612 792] "
                            + "/Resources << /Font << "
                            + "/F1 3 0 R /F2 4 0 R >> >> "
                            + "/Contents "
                            + idContenido
                            + " 0 R >>"
            ));

            StringBuilder contenido =
                    new StringBuilder(
                            documento.paginas.get(i)
                    );

            dibujarLinea(
                    contenido,
                    54,
                    48,
                    558,
                    48,
                    VERDE
            );

            escribirTexto(
                    contenido,
                    "Expediente: "
                            + documento.expediente,
                    "F2",
                    9,
                    54,
                    33,
                    VERDE
            );

            textoCentrado(
                    contenido,
                    "Sistema Judicial Integral",
                    "F1",
                    8,
                    306,
                    33,
                    GRIS
            );

            String numeroPagina =
                    "Página "
                            + (i + 1)
                            + " de "
                            + totalPaginas;

            escribirTexto(
                    contenido,
                    numeroPagina,
                    "F1",
                    9,
                    558 - medirTexto(
                            numeroPagina,
                            "F1",
                            9
                    ),
                    33,
                    GRIS
            );

            byte[] contenidoBytes =
                    bytes(contenido.toString());

            ByteArrayOutputStream flujo =
                    new ByteArrayOutputStream();

            escribir(
                    flujo,
                    "<< /Length "
                            + contenidoBytes.length
                            + " >>\nstream\n"
            );

            flujo.writeBytes(
                    contenidoBytes
            );

            escribir(
                    flujo,
                    "\nendstream"
            );

            objetos.add(
                    flujo.toByteArray()
            );
        }

        ByteArrayOutputStream salida =
                new ByteArrayOutputStream();

        escribir(
                salida,
                "%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n"
        );

        List<Integer> offsets =
                new ArrayList<>();

        offsets.add(0);

        for (int i = 0;
             i < objetos.size();
             i++) {

            offsets.add(
                    salida.size()
            );

            escribir(
                    salida,
                    (i + 1)
                            + " 0 obj\n"
            );

            salida.writeBytes(
                    objetos.get(i)
            );

            escribir(
                    salida,
                    "\nendobj\n"
            );
        }

        int xref =
                salida.size();

        escribir(
                salida,
                "xref\n0 "
                        + (objetos.size() + 1)
                        + "\n0000000000 65535 f \n"
        );

        for (int i = 1;
             i < offsets.size();
             i++) {

            escribir(
                    salida,
                    String.format(
                            Locale.ROOT,
                            "%010d 00000 n \n",
                            offsets.get(i)
                    )
            );
        }

        escribir(
                salida,
                "trailer\n<< /Size "
                        + (objetos.size() + 1)
                        + " /Root 1 0 R >>\n"
                        + "startxref\n"
                        + xref
                        + "\n%%EOF\n"
        );

        return salida.toByteArray();
    }

    private static String pdfEscape(
            String texto) {

        String normalizado =
                textoSeguro(texto)
                        .replaceAll(
                                "[\\p{Cntrl}]",
                                " "
                        );

        if (!PDF_CHARSET.newEncoder()
                .canEncode(normalizado)) {

            throw new IllegalArgumentException(
                    "El documento contiene caracteres "
                            + "que la fuente PDF actual no admite."
            );
        }

        return normalizado
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private static byte[] bytes(
            String texto) {

        return texto.getBytes(
                PDF_CHARSET
        );
    }

    private static void escribir(
            ByteArrayOutputStream salida,
            String texto) {

        salida.writeBytes(
                bytes(texto)
        );
    }
}
