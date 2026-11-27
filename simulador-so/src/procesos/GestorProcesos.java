package procesos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import modelo.EstadoProceso;
import modelo.PCB;
import modelo.Proceso;

/** Mantiene todas las colas de procesos e incluye el planificador a LARGO plazo (admitir). */
public class GestorProcesos {
    public final List<PCB> todos = new ArrayList<>();
    public final List<PCB> nuevos = new ArrayList<>();
    public final ColaListos listos = new ColaListos();
    public final List<PCB> bloqueados = new ArrayList<>();
    public final List<PCB> terminados = new ArrayList<>();
    public PCB ejecutando;

    public GestorProcesos(List<Proceso> procesos, int paginaKB) {
        for (Proceso p : procesos) {
            PCB pcb = new PCB(p, paginaKB);
            todos.add(pcb);
            nuevos.add(pcb);
        }
        nuevos.sort(Comparator.comparingInt((PCB p) -> p.proceso.llegada));   // estable
    }

    /**
     * Planificador a largo plazo: pasa NUEVO -> LISTO si ya llegó, hay cupo
     * (grado de multiprogramación) y el proceso cabe en la RAM.
     */
    public List<PCB> admitir(int reloj, int grado, int totalFrames) {
        List<PCB> admitidos = new ArrayList<>();
        int activos = listos.getLista().size() + bloqueados.size() + (ejecutando != null ? 1 : 0);
        Iterator<PCB> it = nuevos.iterator();
        while (it.hasNext()) {
            PCB p = it.next();
            if (p.proceso.llegada > reloj) break;               // la lista está ordenada por llegada
            if (activos >= grado) break;
            if (p.numPaginas > totalFrames) continue;           // nunca cabría (se valida antes de simular)
            it.remove();
            listos.agregar(p);
            admitidos.add(p);
            activos++;
        }
        return admitidos;
    }

    /** Pasa BLOQUEADO -> LISTO a los que ya cumplieron su espera (E/S o fallo de página). */
    public List<PCB> desbloquear(int reloj) {
        List<PCB> despertados = new ArrayList<>();
        Iterator<PCB> it = bloqueados.iterator();
        while (it.hasNext()) {
            PCB p = it.next();
            if (p.bloqueadoHasta <= reloj) {
                it.remove();
                listos.agregar(p);
                despertados.add(p);
            }
        }
        return despertados;
    }

    public boolean todosTerminaron() { return terminados.size() == todos.size(); }

    public void marcarTerminado(PCB p, int tiempoFin) {
        p.estado = EstadoProceso.TERMINADO;
        p.tiempoFin = tiempoFin;
        terminados.add(p);
        if (ejecutando == p) ejecutando = null;
    }
}
