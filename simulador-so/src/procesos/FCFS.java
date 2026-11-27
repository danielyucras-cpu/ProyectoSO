package procesos;

import modelo.PCB;

/** First Come, First Served: el primero de la cola. No expropiativo. */
public class FCFS implements Planificador {
    @Override
    public PCB seleccionar(ColaListos cola) {
        return cola.vacia() ? null : cola.getLista().get(0);
    }

    @Override
    public boolean usaQuantum() { return false; }
}
