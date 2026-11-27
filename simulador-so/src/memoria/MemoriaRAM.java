package memoria;

import modelo.Frame;

public class MemoriaRAM {
    public final Frame[] frames;

    public MemoriaRAM(int n) {
        frames = new Frame[n];
        for (int i = 0; i < n; i++) frames[i] = new Frame(i);
    }

    public int total() { return frames.length; }

    public int libres() {
        int c = 0;
        for (Frame f : frames) if (f.libre()) c++;
        return c;
    }
}
