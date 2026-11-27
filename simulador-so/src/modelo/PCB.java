package modelo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Bloque de Control de Proceso: todo el estado dinámico de un proceso. Lo llena el sistema. */
public class PCB {
    // Identificación
    public final Proceso proceso;
    public final int pid;
    public EstadoProceso estado = EstadoProceso.NUEVO;

    // CPU
    public int pc;                  // program counter simulado = unidades de CPU ya ejecutadas
    public int burstRestante;
    public int quantumRestante;
    public int prioridad;

    // Tiempos
    public int tiempoInicio = -1;   // primera vez en CPU
    public int tiempoFin = -1;
    public int espera;              // tiempo acumulado en la cola de listos
    public int cambiosContexto;

    // Memoria
    public final int numPaginas;
    public final TablaPaginas tablaPaginas;
    public int paginaActual;        // página que referencia la siguiente instrucción
    public int fallosPagina;

    // E/S
    public final List<OperacionES> esPendientes;
    public int bloqueadoHasta;
    public String motivoBloqueo = "";

    public PCB(Proceso p, int paginaKB) {
        proceso = p;
        pid = p.pid;
        burstRestante = p.burst;
        prioridad = p.prioridad;
        numPaginas = Math.max(1, (int) Math.ceil((double) p.tamanoKB / paginaKB));
        tablaPaginas = new TablaPaginas(numPaginas);
        esPendientes = new ArrayList<>(p.operacionesES);
        esPendientes.sort(Comparator.comparingInt(o -> o.instante));
    }

    public int retorno()   { return tiempoFin - proceso.llegada; }
    public int respuesta() { return tiempoInicio - proceso.llegada; }

    /** Texto para mostrar el PCB completo (doble clic en la tabla). */
    public String detalle() {
        StringBuilder sb = new StringBuilder();
        sb.append("PID: ").append(pid).append("   Nombre: ").append(proceso.nombre).append('\n');
        sb.append("Estado: ").append(estado).append('\n');
        sb.append("PC (CPU ejecutada): ").append(pc).append(" / ").append(proceso.burst).append('\n');
        sb.append("Burst restante: ").append(burstRestante).append("   Quantum restante: ").append(quantumRestante).append('\n');
        sb.append("Prioridad: ").append(prioridad).append('\n');
        sb.append("Llegada: ").append(proceso.llegada).append("   Inicio: ").append(tiempoInicio)
          .append("   Fin: ").append(tiempoFin).append('\n');
        sb.append("Espera: ").append(espera).append("   Cambios de contexto: ").append(cambiosContexto).append('\n');
        sb.append("Tamaño: ").append(proceso.tamanoKB).append(" KB (").append(numPaginas).append(" páginas)")
          .append("   Fallos de página: ").append(fallosPagina).append('\n');
        sb.append("E/S pendientes: ").append(esPendientes.isEmpty() ? "ninguna" : esPendientes.toString()).append('\n');
        if (estado == EstadoProceso.BLOQUEADO) sb.append("Bloqueado por: ").append(motivoBloqueo)
          .append(" hasta t=").append(bloqueadoHasta).append('\n');
        sb.append("\nTabla de páginas:\n");
        for (int i = 0; i < tablaPaginas.tamano(); i++) {
            Pagina pg = tablaPaginas.get(i);
            sb.append("  pág ").append(i).append(" -> ")
              .append(pg.presente ? "frame " + pg.frame : "no cargada").append('\n');
        }
        return sb.toString();
    }
}
