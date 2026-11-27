package memoria;

import modelo.Frame;

/** Política de reemplazo: elige qué frame (ocupado) desalojar cuando la RAM está llena. */
public interface ReemplazoPaginas {
    Frame elegirVictima(Frame[] frames);
}
