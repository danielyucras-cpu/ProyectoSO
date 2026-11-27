package modelo;

/** Una operación de E/S: ocurre cuando el proceso lleva 'instante' unidades de CPU ejecutadas. */
public class OperacionES {
    public final int instante;
    public final TipoInterrupcion tipo;   // LECTURA o ESCRITURA
    public final int duracion;            // unidades de tiempo bloqueado

    public OperacionES(int instante, TipoInterrupcion tipo, int duracion) {
        this.instante = instante;
        this.tipo = tipo;
        this.duracion = duracion;
    }

    @Override
    public String toString() {
        return tipo + " en " + instante + " (" + duracion + "u)";
    }
}
