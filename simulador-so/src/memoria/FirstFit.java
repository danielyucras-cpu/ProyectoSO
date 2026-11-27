package memoria;

import modelo.Frame;

/** First Fit: asigna el PRIMER frame libre que encuentre. */
public class FirstFit {
    public static Frame buscar(MemoriaRAM ram) {
        for (Frame f : ram.frames) if (f.libre()) return f;
        return null;
    }
}
