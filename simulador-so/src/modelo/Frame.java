package modelo;

/** Un marco (frame) de la RAM. pid = -1 significa libre. */
public class Frame {
    public final int indice;
    public int pid = -1;
    public int pagina = -1;
    public int tiempoCarga;   // para FIFO
    public int ultimoUso;     // para LRU

    public Frame(int indice) { this.indice = indice; }

    public boolean libre() { return pid == -1; }

    public void liberar() { pid = -1; pagina = -1; }
}
