package memoria;

import modelo.Frame;

/** Desaloja el frame usado hace más tiempo. */
public class LRU implements ReemplazoPaginas {
    @Override
    public Frame elegirVictima(Frame[] frames) {
        Frame v = null;
        for (Frame f : frames) if (v == null || f.ultimoUso < v.ultimoUso) v = f;
        return v;
    }
}
