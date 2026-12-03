package mx.edu.utez.sij.nucleo.apariencia;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Apariencia del sistema (INTEGRADORES): color primario, color secundario e imágenes del menú lateral, del
 * inicio de sesión y de la pestaña del navegador (favicon). La cambia el administrador general en /admin/apariencia y se guarda en archivos del
 * servidor (AparienciaArchivos). Es inmutable: al guardar se crea una nueva.
 *
 * Los layouts la leen del atributo "apariencia" (lo pone FiltroNucleo) y escriben getCssVariables() en un
 * &lt;style&gt;, así que pisan los colores por omisión de estilos.css sin tocar ese archivo.
 *
 * Además de los dos colores, calcula las variantes que usan los estilos:
 *  - primario-hover : un poco más oscuro (o más claro si el primario es muy oscuro);
 *  - primario-claro : fondo suave para resaltar;
 *  - sobre-primario y texto-menu : blanco o casi negro, según el contraste con el primario
 *    (si alguien elige un primario claro, el menú y los botones siguen legibles);
 *  - primario-legible : el primario para texto y enlaces sobre fondo claro (si es claro, se oscurece).
 */
public final class Apariencia {

    public static final String PRIMARIO_POR_OMISION = "#1f3a2c";     // verde institucional
    public static final String SECUNDARIO_POR_OMISION = "#c9a54a";   // dorado
    public static final String IMAGEN_POR_OMISION = "/recursos/nucleo/img/emblema.png";
    // El mismo emblema en versión cuadrada: el navegador muestra el favicon en un cuadro
    public static final String ICONO_POR_OMISION = "/recursos/nucleo/img/favicon.png";

    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private final String colorPrimario;
    private final String colorSecundario;
    private final String imagenMenu;     // nombre del archivo subido (menu.png...) o null = la de por omisión
    private final String imagenLogin;
    private final String imagenFavicon;  // ícono de la pestaña del navegador
    private final long version;          // cambia en cada guardado: evita que el navegador use imágenes viejas

    public Apariencia(String colorPrimario, String colorSecundario, String imagenMenu, String imagenLogin,
                      String imagenFavicon, long version) {
        this.colorPrimario = esColorValido(colorPrimario) ? colorPrimario.toLowerCase(Locale.ROOT) : PRIMARIO_POR_OMISION;
        this.colorSecundario = esColorValido(colorSecundario) ? colorSecundario.toLowerCase(Locale.ROOT) : SECUNDARIO_POR_OMISION;
        this.imagenMenu = vacioANull(imagenMenu);
        this.imagenLogin = vacioANull(imagenLogin);
        this.imagenFavicon = vacioANull(imagenFavicon);
        this.version = version;
    }

    public static Apariencia porOmision() {
        return new Apariencia(PRIMARIO_POR_OMISION, SECUNDARIO_POR_OMISION, null, null, null, 0);
    }

    /** #RRGGBB (como lo entrega &lt;input type="color"&gt;). */
    public static boolean esColorValido(String color) {
        return color != null && COLOR.matcher(color).matches();
    }

    /**
     * Variables CSS para el &lt;style&gt; de los layouts. Los valores son colores validados (#RRGGBB) o números,
     * así que se pueden escribir sin escapar.
     */
    public String getCssVariables() {
        boolean oscuro = esOscuro(colorPrimario);
        String hover = oscuro ? mezclar(colorPrimario, "#ffffff", 0.12) : mezclar(colorPrimario, "#000000", 0.15);
        // Para texto y enlaces sobre fondo claro: si el primario es claro, se oscurece para que se lea
        String legible = oscuro ? colorPrimario : mezclar(colorPrimario, "#000000", 0.6);
        String rgbLegible = rgb(legible);
        return ":root{"
                + "--sij-primario:" + colorPrimario + ";"
                + "--sij-primario-hover:" + hover + ";"
                + "--sij-primario-claro:" + mezclar(colorPrimario, "#ffffff", 0.88) + ";"
                + "--sij-primario-rgb:" + rgb(colorPrimario) + ";"
                + "--sij-primario-legible:" + legible + ";"
                + "--sij-acento:" + colorSecundario + ";"
                + "--sij-sobre-primario:" + (oscuro ? "#ffffff" : "#1d1d1b") + ";"
                + "--sij-texto-menu:" + (oscuro ? "#e9eee9" : "#1d1d1b") + ";"
                + "--sij-texto-menu-suave:" + (oscuro ? "#a9b7ad" : "#4a4a44") + ";"
                + "--bs-link-color:" + legible + ";"
                + "--bs-link-color-rgb:" + rgbLegible + ";"
                + "--bs-link-hover-color:" + legible + ";"
                + "}";
    }

    /** Ruta (sin el contexto) de la imagen del menú lateral: la subida o la de por omisión. */
    public String getUrlImagenMenu() {
        return imagenMenu == null ? IMAGEN_POR_OMISION : "/apariencia/imagen?tipo=menu&v=" + version;
    }

    /** Ruta (sin el contexto) de la imagen del inicio de sesión: la subida o la de por omisión. */
    public String getUrlImagenLogin() {
        return imagenLogin == null ? IMAGEN_POR_OMISION : "/apariencia/imagen?tipo=login&v=" + version;
    }

    /** Ruta (sin el contexto) del favicon (ícono de la pestaña): el subido o el de por omisión. */
    public String getUrlImagenFavicon() {
        return imagenFavicon == null ? ICONO_POR_OMISION : "/apariencia/imagen?tipo=favicon&v=" + version;
    }

    // ===================== Colores =====================

    // Luminancia relativa (WCAG): por debajo de 0.4 el texto encima debe ser claro
    static boolean esOscuro(String color) {
        int[] c = componentes(color);
        double l = 0.2126 * lineal(c[0]) + 0.7152 * lineal(c[1]) + 0.0722 * lineal(c[2]);
        return l < 0.4;
    }

    // Mezcla color con otro: proporcion 0 = color, 1 = otro
    static String mezclar(String color, String otro, double proporcion) {
        int[] a = componentes(color);
        int[] b = componentes(otro);
        int[] r = new int[3];
        for (int i = 0; i < 3; i++) {
            r[i] = (int) Math.round(a[i] + (b[i] - a[i]) * proporcion);
        }
        return String.format("#%02x%02x%02x", r[0], r[1], r[2]);
    }

    static String rgb(String color) {
        int[] c = componentes(color);
        return c[0] + ", " + c[1] + ", " + c[2];
    }

    private static int[] componentes(String color) {
        return new int[]{
                Integer.parseInt(color.substring(1, 3), 16),
                Integer.parseInt(color.substring(3, 5), 16),
                Integer.parseInt(color.substring(5, 7), 16)
        };
    }

    private static double lineal(int canal) {
        double c = canal / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static String vacioANull(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    // ===================== Getters =====================

    public String getColorPrimario() {
        return colorPrimario;
    }

    public String getColorSecundario() {
        return colorSecundario;
    }

    public String getImagenMenu() {
        return imagenMenu;
    }

    public String getImagenLogin() {
        return imagenLogin;
    }

    public String getImagenFavicon() {
        return imagenFavicon;
    }

    public long getVersion() {
        return version;
    }

    public boolean isImagenMenuPropia() {
        return imagenMenu != null;
    }

    public boolean isImagenLoginPropia() {
        return imagenLogin != null;
    }

    public boolean isImagenFaviconPropia() {
        return imagenFavicon != null;
    }
}
