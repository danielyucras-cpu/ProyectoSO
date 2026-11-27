package procesos;

import modelo.EstadoProceso;
import modelo.PCB;

/** Entrega la CPU a un proceso y cuenta los cambios de contexto. */
public class Dispatcher {
    private int ultimoPid = -1;

    /** Devuelve true si hubo cambio de contexto (la CPU pasó a un proceso distinto del anterior). */
    public boolean despachar(PCB siguiente, int reloj, int quantum) {
        boolean cambio = ultimoPid != -1 && ultimoPid != siguiente.pid;
        if (cambio) siguiente.cambiosContexto++;
        siguiente.estado = EstadoProceso.EJECUTANDO;
        siguiente.quantumRestante = quantum;
        if (siguiente.tiempoInicio < 0) siguiente.tiempoInicio = reloj;
        ultimoPid = siguiente.pid;
        return cambio;
    }
}
