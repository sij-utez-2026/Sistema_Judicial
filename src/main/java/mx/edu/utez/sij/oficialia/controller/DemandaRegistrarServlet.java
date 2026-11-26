package mx.edu.utez.sij.oficialia.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import mx.edu.utez.sij.nucleo.acceso.UsuarioSesion;
import mx.edu.utez.sij.nucleo.web.FlashMessage;
import mx.edu.utez.sij.nucleo.web.Parametros;
import mx.edu.utez.sij.nucleo.web.Vistas;
import mx.edu.utez.sij.oficialia.model.Demanda;
import mx.edu.utez.sij.oficialia.model.Materia;
import mx.edu.utez.sij.oficialia.model.Oficialia;
import mx.edu.utez.sij.oficialia.model.Persona;
import mx.edu.utez.sij.oficialia.model.dao.DemandaDao;
import mx.edu.utez.sij.oficialia.model.dao.MateriaDao;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/oficialia/demandas/nueva")
@MultipartConfig(
        fileSizeThreshold = 1024 * 64,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 25 * 1024 * 1024
)
public class DemandaRegistrarServlet extends HttpServlet {

    private final DemandaDao demandaDao = new DemandaDao();
    private final MateriaDao materiaDao = new MateriaDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        OficialiaAuth.cargarContextoOperativo(request, usuario);
        request.setAttribute("materias", listarMateriasActivas());
        request.setAttribute("tipoDemanda", "PUBLICA");
        Vistas.mostrar(request, response, "oficialia/demandas/registro");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = OficialiaAuth.exigirOperativo(request, response);
        if (usuario == null) {
            return;
        }
        Oficialia oficialia = OficialiaAuth.cargarContextoOperativo(request, usuario);

        String claveMateria = Parametros.texto(request, "claveMateria");
        String tipoDemanda = Parametros.texto(request, "tipo");
        String descripcion = Parametros.texto(request, "descripcion");
        String confirmarDuplicado = Parametros.texto(request, "confirmarDuplicado");

        Persona demandante = construirPersona(request, "demandante");
        Persona demandado = construirPersona(request, "demandado");

        conservarFormulario(request, claveMateria, tipoDemanda, descripcion, demandante, demandado);

        if (oficialia == null) {
            mostrarErrorFormulario(request, response,
                    "No hay una Oficialía de Partes activa asignada para registrar la demanda.");
            return;
        }
        if (claveMateria == null || claveMateria.isBlank()) {
            request.setAttribute("errorMateria", "Selecciona la materia de la demanda.");
            mostrarErrorFormulario(request, response, "Revisa los campos obligatorios marcados con *.");
            return;
        }
        if (tipoDemanda == null
                || (!"PUBLICA".equalsIgnoreCase(tipoDemanda)
                && !"PRIVADA".equalsIgnoreCase(tipoDemanda)
                && !"PUBLICO".equalsIgnoreCase(tipoDemanda)
                && !"PRIVADO".equalsIgnoreCase(tipoDemanda))) {
            request.setAttribute("errorTipo", "Selecciona el tipo de demanda.");
            mostrarErrorFormulario(request, response, "Revisa los campos obligatorios marcados con *.");
            return;
        }
        if (descripcion == null || descripcion.isBlank()) {
            request.setAttribute("errorDescripcion", "Ingresa una descripción breve del asunto.");
            mostrarErrorFormulario(request, response, "Revisa los campos obligatorios marcados con *.");
            return;
        }
        if (!cumpleMinimoPartes(demandante, demandado)) {
            request.setAttribute("errorPartes",
                    "Debes capturar al menos un dato de identificación de las partes: "
                            + "nombre del demandante, nombre del demandado, o RFC/CURP de alguno de los dos.");
            mostrarErrorFormulario(request, response,
                    "No se puede registrar una demanda sin al menos un nombre o RFC/CURP de demandante o demandado.");
            return;
        }

        if (!"true".equalsIgnoreCase(confirmarDuplicado)) {
            List<Demanda> duplicados = demandaDao.buscarDuplicados(claveMateria, demandante, demandado);
            if (!duplicados.isEmpty()) {
                request.setAttribute("duplicados", duplicados);
                request.setAttribute("mostrarAlertaDuplicado", Boolean.TRUE);
                request.setAttribute("materias", listarMateriasActivas());
                Vistas.mostrar(request, response, "oficialia/demandas/registro");
                return;
            }
        }

        List<byte[]> archivos = new ArrayList<>();
        for (Part part : request.getParts()) {
            if ("archivos".equals(part.getName()) && part.getSize() > 0) {
                String nombreArchivo = part.getSubmittedFileName() != null ? part.getSubmittedFileName() : "";
                String contentType = part.getContentType() != null ? part.getContentType() : "";
                if (!nombreArchivo.toLowerCase().endsWith(".pdf") && !"application/pdf".equalsIgnoreCase(contentType)) {
                    mostrarErrorFormulario(request, response, "Solo se permiten archivos en formato PDF.");
                    return;
                }
                if (part.getSize() > DemandaDao.MAX_BYTES_BLOB) {
                    mostrarErrorFormulario(request, response,
                            "El archivo '" + nombreArchivo + "' supera el máximo permitido de 64 KB por almacenamiento en base de datos.");
                    return;
                }
                try (InputStream is = part.getInputStream()) {
                    archivos.add(is.readAllBytes());
                }
            }
        }

        Demanda demanda = new Demanda();
        demanda.setClaveMateria(claveMateria.trim());
        demanda.setTipo(tipoDemanda.trim().toUpperCase());
        demanda.setDescripcion(descripcion.trim());
        demanda.setClaveOficialia(oficialia.getClave());

        try {
            String folio = demandaDao.registrar(demanda, demandante, demandado, archivos, usuario.getId());
            FlashMessage.exito(request, "Demanda registrada correctamente",
                    "Se generó el folio automático " + folio + ".");
            Vistas.redirigir(request, response,
                    "/oficialia/demandas/detalle?folio=" + URLEncoder.encode(folio, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            mostrarErrorFormulario(request, response, e.getMessage());
        }
    }

    static Persona construirPersona(HttpServletRequest request, String prefijo) {
        Persona p = new Persona();
        String tipoPersona = Parametros.texto(request, prefijo + "TipoPersona");
        p.setTipoPersona("MORAL".equalsIgnoreCase(tipoPersona) ? "MORAL" : "FISICA");
        p.setNombre(Parametros.texto(request, prefijo + "Nombre"));
        p.setApellidoPaterno(Parametros.texto(request, prefijo + "Paterno"));
        p.setApellidoMaterno(Parametros.texto(request, prefijo + "Materno"));

        String rfc = Parametros.texto(request, prefijo + "Rfc");
        String curp = Parametros.texto(request, prefijo + "Curp");
        String curpORfc = Parametros.texto(request, prefijo + "CurpORfc");

        if (rfc != null && !rfc.isBlank()) {
            p.setRfc(rfc.trim().toUpperCase());
        }
        if (curp != null && !curp.isBlank()) {
            p.setCurp(curp.trim().toUpperCase());
        }
        if ((p.getRfc() == null || p.getRfc().isBlank())
                && (p.getCurp() == null || p.getCurp().isBlank())
                && curpORfc != null && !curpORfc.isBlank()) {
            String limpio = curpORfc.trim().toUpperCase().replaceAll("\\s+", "");
            if (limpio.length() >= 14) {
                p.setCurp(limpio.length() > 18 ? limpio.substring(0, 18) : limpio);
            } else {
                p.setRfc(limpio.length() > 13 ? limpio.substring(0, 13) : limpio);
            }
        }
        return p;
    }

    private boolean cumpleMinimoPartes(Persona demandante, Persona demandado) {
        boolean demOk = !demandante.getNombreCompleto().isBlank() || demandante.tieneRfcOCurp();
        boolean ddoOk = !demandado.getNombreCompleto().isBlank() || demandado.tieneRfcOCurp();
        return demOk || ddoOk;
    }

    private List<Materia> listarMateriasActivas() {
        return materiaDao.listar(null).stream().filter(Materia::isActivo).toList();
    }

    private void conservarFormulario(HttpServletRequest request, String claveMateria, String tipoDemanda,
                                     String descripcion, Persona demandante, Persona demandado) {
        request.setAttribute("claveMateria", claveMateria);
        request.setAttribute("tipoDemanda", tipoDemanda);
        request.setAttribute("descripcion", descripcion);
        request.setAttribute("demandante", demandante);
        request.setAttribute("demandado", demandado);
        request.setAttribute("demandanteCurpORfc", Parametros.texto(request, "demandanteCurpORfc"));
        request.setAttribute("demandadoCurpORfc", Parametros.texto(request, "demandadoCurpORfc"));
    }

    private void mostrarErrorFormulario(HttpServletRequest request, HttpServletResponse response, String mensaje)
            throws ServletException, IOException {
        request.setAttribute("errorGeneral", mensaje);
        request.setAttribute("materias", listarMateriasActivas());
        Vistas.mostrar(request, response, "oficialia/demandas/registro");
    }
}

