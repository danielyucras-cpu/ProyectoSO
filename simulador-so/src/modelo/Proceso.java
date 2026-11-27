package modelo;

import java.util.ArrayList;
import java.util.List;

/**
 * Datos de ENTRADA de un proceso (lo que se llena en el formulario).
 * El estado dinámico vive en el PCB, que se crea al iniciar la simulación.
 */
public class Proceso {
    private static int contador = 1;

    public final int pid;
    public final String nombre;
    public final int llegada;
    public final int burst;
    public final int prioridad;      // menor número = mayor prioridad
    public final int tamanoKB;
    public final List<OperacionES> operacionesES;

    public Proceso(String nombre, int llegada, int burst, int prioridad, int tamanoKB, List<OperacionES> es) {
        this.pid = contador++;
        this.nombre = (nombre == null || nombre.isBlank()) ? "P" + pid : nombre.trim();
        this.llegada = llegada;
        this.burst = burst;
        this.prioridad = prioridad;
        this.tamanoKB = tamanoKB;
        this.operacionesES = (es == null) ? new ArrayList<>() : new ArrayList<>(es);
    }

    public static void reiniciarContador() { contador = 1; }
}
