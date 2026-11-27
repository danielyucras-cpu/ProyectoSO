package modelo;

/** Registro de una interrupción ocurrida durante la simulación. */
public class Interrupcion {
    public final int tiempo;
    public final int pid;
    public final TipoInterrupcion tipo;
    public final String detalle;

    public Interrupcion(int tiempo, int pid, TipoInterrupcion tipo, String detalle) {
        this.tiempo = tiempo;
        this.pid = pid;
        this.tipo = tipo;
        this.detalle = detalle;
    }

    @Override
    public String toString() {
        return "t=" + tiempo + " P" + pid + " " + tipo + " " + detalle;
    }
}
