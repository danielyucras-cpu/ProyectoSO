package interfaz;

import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelo.EstadoProceso;
import modelo.PCB;
import simulacion.MotorSimulacion;
import util.Colores;

/** Panel 1: las colas (nuevos, listos, ejecutando, bloqueados), cada una con su color. */
public class PanelProcesos extends JPanel {
    private final JLabel lblNuevos = crear(EstadoProceso.NUEVO);
    private final JLabel lblListos = crear(EstadoProceso.LISTO);
    private final JLabel lblEjecutando = crear(EstadoProceso.EJECUTANDO);
    private final JLabel lblBloqueados = crear(EstadoProceso.BLOQUEADO);

    public PanelProcesos() {
        setLayout(new GridLayout(4, 1, 4, 4));
        add(lblNuevos);
        add(lblListos);
        add(lblEjecutando);
        add(lblBloqueados);
    }

    private JLabel crear(EstadoProceso e) {
        JLabel l = new JLabel();
        l.setOpaque(true);
        l.setBackground(Colores.estado(e));
        l.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
        l.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        return l;
    }

    public void actualizar(MotorSimulacion m) {
        var gp = m.getGestorProcesos();
        lblNuevos.setText("Nuevos:  " + nombres(gp.nuevos));
        lblListos.setText("Listos:  " + nombres(gp.listos.getLista()));
        PCB ej = gp.ejecutando;
        String txt = ej == null ? "(CPU libre)" : ej.proceso.nombre
                + (m.getConfig().algoritmo == modelo.Configuracion.Algoritmo.RR
                   ? "  (quantum restante: " + ej.quantumRestante + ")" : "");
        lblEjecutando.setText("Ejecutando:  " + txt);
        lblBloqueados.setText("Bloqueados:  " + gp.bloqueados.stream()
                .map(p -> p.proceso.nombre + "(" + p.motivoBloqueo.toLowerCase() + ")")
                .collect(Collectors.joining("  ")));
    }

    private String nombres(List<PCB> l) {
        return l.stream().map(p -> p.proceso.nombre).collect(Collectors.joining("  "));
    }
}
