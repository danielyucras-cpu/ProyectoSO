package procesos;

import modelo.PCB;

/**
 * Round Robin con prioridades: elige la mayor prioridad (menor número);
 * entre iguales, el primero de la cola (turno rotativo). Usa quantum.
 */
public class RoundRobinPrioridad implements Planificador {
    @Override
    public PCB seleccionar(ColaListos cola) {
        PCB mejor = null;
        for (PCB p : cola.getLista()) {
            if (mejor == null || p.prioridad < mejor.prioridad) mejor = p;   // '<' estricto = FIFO en empate
        }
        return mejor;
    }

    @Override
    public boolean usaQuantum() { return true; }
}
