package memoria;

import modelo.Frame;

/** Desaloja el frame que lleva más tiempo cargado. */
public class FIFO implements ReemplazoPaginas {
    @Override
    public Frame elegirVictima(Frame[] frames) {
        Frame v = null;
        for (Frame f : frames) if (v == null || f.tiempoCarga < v.tiempoCarga) v = f;
        return v;
    }
}
