package procesos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.Interrupcion;
import modelo.TipoInterrupcion;

public class GestorInterrupciones {
    private final List<Interrupcion> registro = new ArrayList<>();

    public void registrar(int tiempo, int pid, TipoInterrupcion tipo, String detalle) {
        registro.add(new Interrupcion(tiempo, pid, tipo, detalle));
    }

    public List<Interrupcion> getRegistro() { return Collections.unmodifiableList(registro); }
}
