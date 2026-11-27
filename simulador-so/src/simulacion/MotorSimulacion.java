package simulacion;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import memoria.FIFO;
import memoria.GestorMemoria;
import memoria.GestorPaginacion;
import memoria.LRU;
import modelo.Configuracion;
import modelo.EstadoProceso;
import modelo.OperacionES;
import modelo.PCB;
import modelo.Proceso;
import modelo.TipoInterrupcion;
import procesos.Dispatcher;
import procesos.FCFS;
import procesos.GestorInterrupciones;
import procesos.GestorProcesos;
import procesos.Planificador;
import procesos.RoundRobinPrioridad;
import procesos.SJF;

/**
 * Motor: reloj lógico + orden de cada tick. La interfaz solo llama a tick() y lee los datos.
 * Un tick = 1 unidad de tiempo. El cambio de contexto no consume tiempo.
 */
public class MotorSimulacion {
    private final Configuracion config;
    private final GestorProcesos procesos;
    private final GestorMemoria memoria;
    private final GestorPaginacion paginacion;
    private final Planificador planificador;
    private final Dispatcher dispatcher = new Dispatcher();
    private final GestorInterrupciones interrupciones = new GestorInterrupciones();

    private int reloj = 0;
    private final List<String> eventos = new ArrayList<>();
    private final Map<Integer, List<EstadoProceso>> historial = new LinkedHashMap<>();  // pid -> estado por tick
    private final List<Integer> lineaCPU = new ArrayList<>();                            // pid en CPU por tick (-1 = ociosa)

    public MotorSimulacion(Configuracion config, List<Proceso> lista) {
        this.config = config;
        this.procesos = new GestorProcesos(lista, config.paginaKB);
        this.memoria = new GestorMemoria(config.totalFrames());
        this.paginacion = new GestorPaginacion(memoria,
                config.reemplazo == Configuracion.Reemplazo.LRU ? new LRU() : new FIFO());
        this.planificador = switch (config.algoritmo) {
            case FCFS -> new FCFS();
            case SJF -> new SJF();
            case RR -> new RoundRobinPrioridad();
        };
        for (PCB p : procesos.todos) {
            memoria.registrar(p);
            historial.put(p.pid, new ArrayList<>());
        }
    }

    public boolean terminado() { return procesos.todosTerminaron(); }

    /** Avanza la simulación una unidad de tiempo. */
    public void tick() {
        if (terminado()) return;

        // 1. Procesos cuya E/S o fallo de página terminó -> LISTO
        for (PCB p : procesos.desbloquear(reloj)) {
            if (p.motivoBloqueo.equals("LECTURA") || p.motivoBloqueo.equals("ESCRITURA")) {
                interrumpir(p, TipoInterrupcion.FIN_ES, "terminó " + p.motivoBloqueo);
            } else {
                log(p.proceso.nombre + " termina de atender el fallo de página");
            }
        }

        // 2. Largo plazo: NUEVO -> LISTO
        for (PCB p : procesos.admitir(reloj, config.gradoMultiprogramacion, memoria.ram.total())) {
            log(p.proceso.nombre + " admitido (NUEVO -> LISTO)");
        }

        // 3. Fin de quantum: el proceso vuelve al final de la cola
        PCB ej = procesos.ejecutando;
        if (ej != null && planificador.usaQuantum() && ej.quantumRestante == 0) {
            interrumpir(ej, TipoInterrupcion.FIN_QUANTUM, "se agotó el quantum");
            procesos.listos.agregar(ej);
            procesos.ejecutando = null;
        }

        // 4. Dispatcher: si la CPU está libre, el planificador elige
        if (procesos.ejecutando == null) {
            PCB sig = planificador.seleccionar(procesos.listos);
            if (sig != null) {
                procesos.listos.quitar(sig);
                boolean cambio = dispatcher.despachar(sig, reloj, config.quantum);   // quantum leído en vivo
                procesos.ejecutando = sig;
                log("Dispatcher: " + sig.proceso.nombre + " entra a CPU" + (cambio ? " (cambio de contexto)" : ""));
            }
        }

        // 5. Ejecutar una unidad en CPU
        int enCPU = -1;
        ej = procesos.ejecutando;
        if (ej != null && ejecutarUnidad(ej)) enCPU = ej.pid;

        // 6. Historial para la línea de tiempo
        lineaCPU.add(enCPU);
        for (PCB p : procesos.todos) {
            historial.get(p.pid).add(p.pid == enCPU ? EstadoProceso.EJECUTANDO : p.estado);
        }

        // 7. Los que siguen LISTOS esperaron este tick
        for (PCB p : procesos.listos.getLista()) p.espera++;

        reloj++;
    }

    /** Devuelve true si el proceso realmente avanzó (false si se bloqueó por fallo de página). */
    private boolean ejecutarUnidad(PCB p) {
        // Referencia a memoria (paginación por demanda)
        if (paginacion.referenciar(p, p.paginaActual, reloj)) {
            interrumpir(p, TipoInterrupcion.FALLO_PAGINA, paginacion.ultimoDetalle);
            if (config.penalizacionFallo > 0) {
                bloquear(p, reloj + config.penalizacionFallo, "FALLO_PAGINA");
                return false;
            }
        }

        p.burstRestante--;
        p.pc++;
        p.quantumRestante--;
        p.paginaActual = paginacion.siguienteReferencia(p);

        if (p.burstRestante == 0) {
            procesos.marcarTerminado(p, reloj + 1);
            memoria.liberar(p);
            log(p.proceso.nombre + " TERMINÓ (libera sus frames)");
            return true;
        }

        // ¿Toca una operación de E/S?
        if (!p.esPendientes.isEmpty() && p.esPendientes.get(0).instante <= p.pc) {
            OperacionES op = p.esPendientes.remove(0);
            interrumpir(p, op.tipo, "duración " + op.duracion);
            bloquear(p, reloj + 1 + op.duracion, op.tipo.name());
        }
        return true;
    }

    private void bloquear(PCB p, int hasta, String motivo) {
        p.estado = EstadoProceso.BLOQUEADO;
        p.motivoBloqueo = motivo;
        p.bloqueadoHasta = hasta;
        procesos.bloqueados.add(p);
        procesos.ejecutando = null;
    }

    private void interrumpir(PCB p, TipoInterrupcion tipo, String detalle) {
        interrupciones.registrar(reloj, p.pid, tipo, detalle);
        log("INT " + tipo + ": " + p.proceso.nombre + " - " + detalle);
    }

    private void log(String msg) { eventos.add("t=" + reloj + "  " + msg); }

    // ---- Lectura para la interfaz ----
    public int getReloj() { return reloj; }
    public Configuracion getConfig() { return config; }
    public GestorProcesos getGestorProcesos() { return procesos; }
    public GestorMemoria getGestorMemoria() { return memoria; }
    public GestorPaginacion getPaginacion() { return paginacion; }
    public GestorInterrupciones getInterrupciones() { return interrupciones; }
    public List<String> getEventos() { return eventos; }
    public Map<Integer, List<EstadoProceso>> getHistorial() { return historial; }
    public List<Integer> getLineaCPU() { return lineaCPU; }
}
