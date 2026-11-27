package pruebas;

import java.util.List;
import estadisticas.Estadisticas;
import modelo.Configuracion;
import modelo.PCB;
import modelo.Proceso;
import simulacion.MotorSimulacion;

/**
 * Prueba sin interfaz: verifica espera, retorno y cambios de contexto.
 * Ejecutar: java -cp out pruebas.PruebaCalculos
 */
public class PruebaCalculos {
    static int errores = 0;

    public static void main(String[] args) {
        // --- Round Robin, quantum 4 ---
        Configuracion c = base();
        c.algoritmo = Configuracion.Algoritmo.RR;
        c.quantum = 4;
        MotorSimulacion m = correr(c, List.of(
                new Proceso("P1", 0, 7, 1, 32, null), new Proceso("P2", 1, 5, 1, 48, null),
                new Proceso("P3", 2, 3, 1, 16, null), new Proceso("P4", 4, 6, 1, 64, null)));
        List<PCB> t = m.getGestorProcesos().todos;
        System.out.println("== RR (q=4) ==");
        verificar("fin P1", 18, t.get(0).tiempoFin);
        verificar("fin P2", 19, t.get(1).tiempoFin);
        verificar("fin P3", 11, t.get(2).tiempoFin);
        verificar("fin P4", 21, t.get(3).tiempoFin);
        verificar("espera prom", 10.25, Estadisticas.esperaPromedio(t));
        verificar("retorno prom", 15.5, Estadisticas.retornoPromedio(t));
        verificar("cambios de contexto", 6, Estadisticas.cambiosContexto(t));

        // --- FCFS ---
        c = base();
        c.algoritmo = Configuracion.Algoritmo.FCFS;
        Proceso.reiniciarContador();
        m = correr(c, List.of(new Proceso("A", 0, 5, 1, 16, null), new Proceso("B", 1, 3, 1, 16, null),
                new Proceso("C", 2, 1, 1, 16, null)));
        System.out.println("== FCFS ==");
        verificar("espera prom", 10.0 / 3, Estadisticas.esperaPromedio(m.getGestorProcesos().todos));

        // --- SJF ---
        c.algoritmo = Configuracion.Algoritmo.SJF;
        Proceso.reiniciarContador();
        m = correr(c, List.of(new Proceso("A", 0, 5, 1, 16, null), new Proceso("B", 1, 3, 1, 16, null),
                new Proceso("C", 2, 1, 1, 16, null)));
        System.out.println("== SJF ==");
        verificar("espera prom", 8.0 / 3, Estadisticas.esperaPromedio(m.getGestorProcesos().todos));

        System.out.println(errores == 0 ? "\nTODO OK" : "\nHAY " + errores + " ERRORES");
        System.exit(errores == 0 ? 0 : 1);
    }

    /** Config sin penalización por fallo de página, para comparar con cálculos "de papel". */
    static Configuracion base() {
        Configuracion c = new Configuracion();
        c.penalizacionFallo = 0;
        c.gradoMultiprogramacion = 10;
        return c;
    }

    static MotorSimulacion correr(Configuracion c, List<Proceso> ps) {
        MotorSimulacion m = new MotorSimulacion(c, ps);
        while (!m.terminado() && m.getReloj() < 1000) m.tick();
        return m;
    }

    static void verificar(String nombre, double esperado, double real) {
        boolean ok = Math.abs(esperado - real) < 0.001;
        if (!ok) errores++;
        System.out.printf("  %-22s esperado=%.2f real=%.2f  %s%n", nombre, esperado, real, ok ? "OK" : "FALLA");
    }
}
