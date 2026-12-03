package mx.edu.utez.sij.nucleo.web;

import java.util.List;

/**
 * Los cuatro módulos del sistema. Lo usan el layout (nombre en el menú lateral y el encabezado),
 * la página de inicio (/) para sus tarjetas y FiltroNucleo para el permiso por módulo.
 *
 * Copias Certificadas no es un módulo: es una sección de Oficialía de Partes. Sus URLs (/copias/...)
 * cuentan como de OFICIALIA (ver prefijosExtra) y sus pantallas usan el menú de Oficialía.
 *
 * El prefijo es el mismo de las URLs, del paquete Java y de la carpeta src/main/webapp/WEB-INF/jsp/&lt;prefijo&gt;/.
 */
public enum ModuloSistema {

    OFICIALIA("oficialia", "Oficialía de Partes", "Gestión y Recepción de Demandas", "Oficialía",
            "Recepción de demandas, duplicidad, procedencia, catálogos judiciales y copias certificadas.", 1, "copias"),
    AUDIENCIAS("audiencias", "Audiencias", "Sistema de Gestión y Control de Audiencias", "SGCA",
            "Mesas, abogados, agenda de audiencias, actas y resolución de primera instancia.", 2),
    PERITAJES("peritajes", "Peritajes", "Sistema para Gestión de Peritajes Judiciales", "SGPJ",
            "Catálogo de peritos, asignación por carga de trabajo y dictámenes.", 3),
    SEGUNDA("segunda", "Segunda Instancia", "Sistema de Gestión de Tocas de Segunda Instancia", "SSI",
            "Salas, magistrados, tocas, ponencias y resoluciones.", 4);

    private final String prefijo;
    private final String nombre;
    private final String nombreLargo;
    private final String sigla;
    private final String descripcion;
    private final int equipo;
    // Otras carpetas de URL que pertenecen al módulo (Oficialía: /copias)
    private final List<String> prefijosExtra;

    ModuloSistema(String prefijo, String nombre, String nombreLargo, String sigla, String descripcion, int equipo,
                  String... prefijosExtra) {
        this.prefijo = prefijo;
        this.nombre = nombre;
        this.nombreLargo = nombreLargo;
        this.sigla = sigla;
        this.descripcion = descripcion;
        this.equipo = equipo;
        this.prefijosExtra = List.of(prefijosExtra);
    }

    /** true si la ruta (/peritajes/casos, /copias/solicitudes...) es de este módulo. */
    public boolean esRutaDelModulo(String ruta) {
        if (esDeCarpeta(ruta, prefijo)) {
            return true;
        }
        for (String extra : prefijosExtra) {
            if (esDeCarpeta(ruta, extra)) {
                return true;
            }
        }
        return false;
    }

    private static boolean esDeCarpeta(String ruta, String carpeta) {
        return ruta.equals("/" + carpeta) || ruta.startsWith("/" + carpeta + "/");
    }

    public String getPrefijo() {
        return prefijo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNombreLargo() {
        return nombreLargo;
    }

    public String getSigla() {
        return sigla;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getEquipo() {
        return equipo;
    }
}
