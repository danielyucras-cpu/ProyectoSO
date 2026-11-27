package estadisticas;

import java.util.List;
import modelo.EstadoProceso;
import modelo.PCB;

public class Estadisticas {
    public static double esperaPromedio(List<PCB> todos) {
        return todos.stream().mapToInt(p -> p.espera).average().orElse(0);
    }

    public static double retornoPromedio(List<PCB> todos) {
        return todos.stream().filter(p -> p.estado == EstadoProceso.TERMINADO)
                .mapToInt(PCB::retorno).average().orElse(0);
    }

    public static double respuestaPromedio(List<PCB> todos) {
        return todos.stream().filter(p -> p.tiempoInicio >= 0)
                .mapToInt(PCB::respuesta).average().orElse(0);
    }

    public static int cambiosContexto(List<PCB> todos) {
        return todos.stream().mapToInt(p -> p.cambiosContexto).sum();
    }

    public static int fallosPagina(List<PCB> todos) {
        return todos.stream().mapToInt(p -> p.fallosPagina).sum();
    }
}
