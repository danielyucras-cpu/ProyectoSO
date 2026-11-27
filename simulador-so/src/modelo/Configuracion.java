package modelo;

/** Parámetros de la simulación. La interfaz los edita; el motor los lee. */
public class Configuracion {
    public enum Algoritmo { FCFS, SJF, RR }
    public enum Reemplazo { FIFO, LRU }

    public Algoritmo algoritmo = Algoritmo.FCFS;
    public int quantum = 4;
    public int ramKB = 256;
    public int paginaKB = 16;
    public Reemplazo reemplazo = Reemplazo.FIFO;
    public int gradoMultiprogramacion = 4;
    public int penalizacionFallo = 2;   // ticks bloqueado por fallo de página (0 = sin penalización)

    public int totalFrames() { return ramKB / paginaKB; }

    /** Devuelve un mensaje de error, o null si todo está bien. */
    public String validar() {
        if (quantum <= 0) return "El quantum debe ser mayor que 0.";
        if (ramKB <= 0 || paginaKB <= 0) return "La RAM y la página deben ser mayores que 0.";
        if (ramKB % paginaKB != 0) return "La RAM debe ser múltiplo del tamaño de página.";
        if (gradoMultiprogramacion <= 0) return "El grado de multiprogramación debe ser mayor que 0.";
        if (penalizacionFallo < 0) return "La penalización no puede ser negativa.";
        return null;
    }

    public void copiarDe(Configuracion o) {
        algoritmo = o.algoritmo; quantum = o.quantum; ramKB = o.ramKB; paginaKB = o.paginaKB;
        reemplazo = o.reemplazo; gradoMultiprogramacion = o.gradoMultiprogramacion;
        penalizacionFallo = o.penalizacionFallo;
    }
}
