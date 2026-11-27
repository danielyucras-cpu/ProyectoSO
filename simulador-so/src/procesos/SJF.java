package procesos;

import modelo.PCB;

/** Shortest Job First (no expropiativo): menor burst restante; empata el que llegó primero. */
public class SJF implements Planificador {
    @Override
    public PCB seleccionar(ColaListos cola) {
        PCB mejor = null;
        for (PCB p : cola.getLista()) {
            if (mejor == null || p.burstRestante < mejor.burstRestante) mejor = p;
        }
        return mejor;
    }

    @Override
    public boolean usaQuantum() { return false; }
}
