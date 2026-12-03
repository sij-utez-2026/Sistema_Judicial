package mx.edu.utez.sij.nucleo.apariencia;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.Properties;

/**
 * Guarda la apariencia en archivos del servidor (INTEGRADORES), fuera del .war para que no se pierda al volver
 * a desplegar la aplicación:
 *
 *   &lt;carpeta&gt;/apariencia.properties   colores, nombre de cada imagen y versión
 *   &lt;carpeta&gt;/menu.png (o .jpg, .webp, .svg)   imagen del menú lateral
 *   &lt;carpeta&gt;/login.png (...)                  imagen del inicio de sesión
 *   &lt;carpeta&gt;/favicon.png (...)                ícono de la pestaña del navegador
 *
 * &lt;carpeta&gt; es, en este orden: la variable de entorno SIJ_APARIENCIA_DIR; &lt;Tomcat&gt;/sij-apariencia
 * (catalina.base); o &lt;carpeta del usuario&gt;/sij-apariencia.
 *
 * Se lee una vez y queda en memoria (actual()); guardar(...) escribe los archivos y la reemplaza.
 */
public final class AparienciaArchivos {

    public static final long MAXIMO_BYTES = 2L * 1024 * 1024;   // 2 MB por imagen
    public static final String TIPOS_ACEPTADOS = ".png,.jpg,.jpeg,.webp,.svg";

    private static final String ARCHIVO = "apariencia.properties";
    private static volatile Apariencia actual;

    private AparienciaArchivos() {
    }

    /** La apariencia vigente (la de por omisión si nunca se ha guardado o si el archivo no se puede leer). */
    public static Apariencia actual() {
        Apariencia a = actual;
        if (a == null) {
            synchronized (AparienciaArchivos.class) {
                if (actual == null) {
                    actual = leer();
                }
                a = actual;
            }
        }
        return a;
    }

    /**
     * Guarda los colores y, si llegan, las imágenes nuevas. imagen == null = no cambia; quitar = vuelve a la de
     * por omisión. Las imágenes ya vienen validadas (TipoImagen). Regresa la apariencia nueva.
     */
    public static synchronized Apariencia guardar(String colorPrimario, String colorSecundario,
                                                  ImagenSubida menu, boolean quitarMenu,
                                                  ImagenSubida login, boolean quitarLogin,
                                                  ImagenSubida favicon, boolean quitarFavicon) throws IOException {
        Apariencia anterior = actual();
        Path carpeta = carpeta();
        Files.createDirectories(carpeta);

        String nombreMenu = cambiarImagen(carpeta, "menu", anterior.getImagenMenu(), menu, quitarMenu);
        String nombreLogin = cambiarImagen(carpeta, "login", anterior.getImagenLogin(), login, quitarLogin);
        String nombreFavicon = cambiarImagen(carpeta, "favicon", anterior.getImagenFavicon(), favicon, quitarFavicon);

        Apariencia nueva = new Apariencia(colorPrimario, colorSecundario, nombreMenu, nombreLogin, nombreFavicon,
                System.currentTimeMillis());
        Properties p = new Properties();
        p.setProperty("colorPrimario", nueva.getColorPrimario());
        p.setProperty("colorSecundario", nueva.getColorSecundario());
        p.setProperty("imagenMenu", nombreMenu == null ? "" : nombreMenu);
        p.setProperty("imagenLogin", nombreLogin == null ? "" : nombreLogin);
        p.setProperty("imagenFavicon", nombreFavicon == null ? "" : nombreFavicon);
        p.setProperty("version", String.valueOf(nueva.getVersion()));
        // Primero a un temporal y luego se reemplaza: si algo falla a la mitad, el archivo anterior sigue bien
        Path temporal = carpeta.resolve(ARCHIVO + ".tmp");
        try (Writer w = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
            p.store(w, "Apariencia del Sistema Judicial Integral (la cambia el administrador general en /admin/apariencia)");
        }
        Files.move(temporal, carpeta.resolve(ARCHIVO), StandardCopyOption.REPLACE_EXISTING);
        actual = nueva;
        return nueva;
    }

    /** El archivo de la imagen ("menu", "login" o "favicon") si existe; null si se usa la de por omisión. */
    public static Path archivoImagen(String tipo) {
        Apariencia a = actual();
        String nombre = switch (tipo == null ? "" : tipo) {
            case "menu" -> a.getImagenMenu();
            case "login" -> a.getImagenLogin();
            case "favicon" -> a.getImagenFavicon();
            default -> null;
        };
        if (nombre == null) {
            return null;
        }
        Path archivo = carpeta().resolve(nombre);
        return Files.isRegularFile(archivo) ? archivo : null;
    }

    public static Path carpeta() {
        String variable = System.getenv("SIJ_APARIENCIA_DIR");
        if (variable != null && !variable.isBlank()) {
            return Path.of(variable.trim());
        }
        String tomcat = System.getProperty("catalina.base");
        String base = (tomcat != null && !tomcat.isBlank()) ? tomcat : System.getProperty("user.home");
        return Path.of(base, "sij-apariencia");
    }

    // ===================== Privados =====================

    private static Apariencia leer() {
        Path archivo = carpeta().resolve(ARCHIVO);
        if (!Files.isRegularFile(archivo)) {
            return Apariencia.porOmision();
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (IOException e) {
            return Apariencia.porOmision();
        }
        long version;
        try {
            version = Long.parseLong(p.getProperty("version", "0").trim());
        } catch (NumberFormatException e) {
            version = 0;
        }
        return new Apariencia(p.getProperty("colorPrimario"), p.getProperty("colorSecundario"),
                soloNombre(p.getProperty("imagenMenu")), soloNombre(p.getProperty("imagenLogin")),
                soloNombre(p.getProperty("imagenFavicon")), version);
    }

    // Escribe la imagen nueva como <tipo>.<ext> y borra las de otra extensión. Regresa el nombre que queda.
    private static String cambiarImagen(Path carpeta, String tipo, String anterior, ImagenSubida nueva, boolean quitar)
            throws IOException {
        if (nueva != null) {
            String nombre = tipo + "." + nueva.tipo().getExtension();
            Files.write(carpeta.resolve(nombre), nueva.bytes());
            borrarOtras(carpeta, tipo, nombre);
            return nombre;
        }
        if (quitar) {
            borrarOtras(carpeta, tipo, null);
            return null;
        }
        return anterior;
    }

    private static void borrarOtras(Path carpeta, String tipo, String conservar) throws IOException {
        for (TipoImagen t : TipoImagen.values()) {
            String nombre = tipo + "." + t.getExtension();
            if (!nombre.equals(conservar)) {
                Files.deleteIfExists(carpeta.resolve(nombre));
            }
        }
    }

    // Solo se aceptan menu.<ext>, login.<ext> o favicon.<ext> (el archivo de configuración no puede apuntar a otra ruta)
    private static String soloNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return null;
        }
        String limpio = nombre.trim().toLowerCase(Locale.ROOT);
        boolean valido = Arrays.stream(TipoImagen.values())
                .anyMatch(t -> limpio.equals("menu." + t.getExtension()) || limpio.equals("login." + t.getExtension())
                        || limpio.equals("favicon." + t.getExtension()));
        return valido ? limpio : null;
    }

    /** Imagen ya validada, lista para guardar. */
    public record ImagenSubida(TipoImagen tipo, byte[] bytes) {
    }
}
