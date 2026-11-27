package procesos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.EstadoProceso;
import modelo.PCB;

/** Cola de procesos listos, en orden de llegada a la cola. */
public class ColaListos {
    private final List<PCB> cola = new ArrayList<>();

    public void agregar(PCB p) { p.estado = EstadoProceso.LISTO; cola.add(p); }
    public void quitar(PCB p)  { cola.remove(p); }
    public boolean vacia()     { return cola.isEmpty(); }
    public List<PCB> getLista() { return Collections.unmodifiableList(cola); }
}
