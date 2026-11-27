package memoria;

import java.util.HashMap;
import java.util.Map;
import modelo.Frame;
import modelo.Pagina;
import modelo.PCB;

/** Dueño de la RAM: registra procesos y libera sus frames al terminar. */
public class GestorMemoria {
    public final MemoriaRAM ram;
    private final Map<Integer, PCB> procesos = new HashMap<>();

    public GestorMemoria(int totalFrames) { ram = new MemoriaRAM(totalFrames); }

    public void registrar(PCB p) { procesos.put(p.pid, p); }
    public PCB buscar(int pid)   { return procesos.get(pid); }

    public void liberar(PCB p) {
        for (Frame f : ram.frames) if (f.pid == p.pid) f.liberar();
        for (int i = 0; i < p.tablaPaginas.tamano(); i++) {
            Pagina pg = p.tablaPaginas.get(i);
            pg.presente = false;
            pg.frame = -1;
        }
    }
}
