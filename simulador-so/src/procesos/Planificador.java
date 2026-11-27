package procesos;

import modelo.PCB;

/** Planificador de corto plazo: decide quién usa la CPU. */
public interface Planificador {
    /** Elige el siguiente PCB de la cola (sin sacarlo), o null si no hay. */
    PCB seleccionar(ColaListos cola);

    /** true si el algoritmo expulsa al proceso cuando se acaba el quantum. */
    boolean usaQuantum();
}
