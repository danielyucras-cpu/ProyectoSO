package util;

import java.awt.Color;
import modelo.EstadoProceso;

public class Colores {
    public static final Color LIBRE = new Color(0xE6E6E6);

    private static final Color[] PALETA = {
        new Color(0x6FA8DC), new Color(0xE57373), new Color(0x81C784), new Color(0xBA68C8),
        new Color(0xFFB74D), new Color(0x4DB6AC), new Color(0xF06292), new Color(0xA1887F),
        new Color(0x9FA8DA), new Color(0xDCE775)
    };

    /** Color por ESTADO (colas, tabla PCB y línea de tiempo). */
    public static Color estado(EstadoProceso e) {
        return switch (e) {
            case NUEVO -> new Color(0xD9D9D9);
            case LISTO -> new Color(0xFFE066);
            case EJECUTANDO -> new Color(0x7BD88F);
            case BLOQUEADO -> new Color(0xFFB366);
            case TERMINADO -> new Color(0x8FB8FF);
        };
    }

    /** Color por PROCESO (mapa de memoria y fila CPU). */
    public static Color proceso(int pid) {
        return PALETA[(pid - 1) % PALETA.length];
    }
}
