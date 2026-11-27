package memoria;

import java.util.Random;
import modelo.Frame;
import modelo.Pagina;
import modelo.PCB;

/** Paginación por demanda: atiende referencias a páginas, fallos y reemplazo. */
public class GestorPaginacion {
    private final GestorMemoria memoria;
    private final ReemplazoPaginas reemplazo;
    private final Random rnd = new Random(42);   // semilla fija = simulación reproducible

    public int fallosTotales;
    public String ultimoDetalle = "";

    public GestorPaginacion(GestorMemoria memoria, ReemplazoPaginas reemplazo) {
        this.memoria = memoria;
        this.reemplazo = reemplazo;
    }

    /** Referencia una página. Devuelve true si hubo fallo de página (y ya la deja cargada). */
    public boolean referenciar(PCB pcb, int pagina, int reloj) {
        Pagina pg = pcb.tablaPaginas.get(pagina);
        if (pg.presente) {
            memoria.ram.frames[pg.frame].ultimoUso = reloj;
            return false;
        }

        pcb.fallosPagina++;
        fallosTotales++;
        String det = pcb.proceso.nombre + " pág " + pagina;

        Frame f = FirstFit.buscar(memoria.ram);
        if (f == null) {                                         // RAM llena: reemplazo
            f = reemplazo.elegirVictima(memoria.ram.frames);
            PCB dueno = memoria.buscar(f.pid);
            Pagina vieja = dueno.tablaPaginas.get(f.pagina);
            vieja.presente = false;
            vieja.frame = -1;
            det += " -> frame " + f.indice + " (reemplaza " + dueno.proceso.nombre + " pág " + f.pagina + ")";
        } else {
            det += " -> frame " + f.indice + " (libre)";
        }

        f.pid = pcb.pid;
        f.pagina = pagina;
        f.tiempoCarga = reloj;
        f.ultimoUso = reloj;
        pg.presente = true;
        pg.frame = f.indice;
        ultimoDetalle = det;
        return true;
    }

    /** Genera la siguiente página referenciada: 60% la misma, 30% la siguiente, 10% salto aleatorio. */
    public int siguienteReferencia(PCB pcb) {
        if (pcb.numPaginas == 1) return 0;
        double r = rnd.nextDouble();
        if (r < 0.6) return pcb.paginaActual;
        if (r < 0.9) return (pcb.paginaActual + 1) % pcb.numPaginas;
        return rnd.nextInt(pcb.numPaginas);
    }
}
