package interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import estadisticas.Estadisticas;
import modelo.Configuracion;
import modelo.PCB;
import simulacion.MotorSimulacion;

/** Pantalla "Iniciar simulación": controles + los 5 paneles + estadísticas. */
public class PanelSimulacion extends JPanel {
    private final VentanaPrincipal ventana;
    private MotorSimulacion motor;
    private final javax.swing.Timer timer;

    private final JLabel lblReloj = new JLabel("Reloj: 0");
    private final JLabel lblAlgoritmo = new JLabel();
    private final JSlider velocidad = new JSlider(1, 10, 5);
    private final JSpinner spQuantum = new JSpinner(new SpinnerNumberModel(4, 1, 999, 1));
    private final JLabel lblEstadisticas = new JLabel(" ");

    private final PanelProcesos pnlColas = new PanelProcesos();
    private final PanelPCB pnlPCB = new PanelPCB();
    private final PanelMemoria pnlMemoria = new PanelMemoria();
    private final PanelInterrupciones pnlEventos = new PanelInterrupciones();
    private final PanelLineaTiempo pnlGantt = new PanelLineaTiempo();

    public PanelSimulacion(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(6, 6));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        timer = new javax.swing.Timer(500, e -> avanzar());

        // --- Barra de controles (norte) ---
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnEjecutar = new JButton("▶ Ejecutar");
        JButton btnPausa = new JButton("⏸ Pausa");
        JButton btnPaso = new JButton("⏭ Paso");
        JButton btnReiniciar = new JButton("↺ Reiniciar");
        JButton btnVolver = new JButton("← Menú");
        btnEjecutar.addActionListener(e -> { if (!motor.terminado()) timer.start(); });
        btnPausa.addActionListener(e -> timer.stop());
        btnPaso.addActionListener(e -> { timer.stop(); avanzar(); });
        btnReiniciar.addActionListener(e -> iniciar(new MotorSimulacion(ventana.getConfig(), ventana.getProcesos())));
        btnVolver.addActionListener(e -> { timer.stop(); ventana.mostrar("MENU"); });
        velocidad.addChangeListener(e -> timer.setDelay(1100 - velocidad.getValue() * 100));
        // Quantum en vivo: se aplica desde el siguiente turno que despache el dispatcher
        spQuantum.addChangeListener(e -> ventana.getConfig().quantum = (Integer) spQuantum.getValue());

        lblReloj.setFont(lblReloj.getFont().deriveFont(Font.BOLD, 15f));
        controles.add(btnEjecutar); controles.add(btnPausa); controles.add(btnPaso);
        controles.add(btnReiniciar); controles.add(btnVolver);
        controles.add(lblReloj);
        controles.add(new JLabel("Velocidad:")); controles.add(velocidad);
        controles.add(new JLabel("Quantum:")); controles.add(spQuantum);
        controles.add(lblAlgoritmo);
        add(controles, BorderLayout.NORTH);

        // --- Cuadrícula 2x2 (centro) + Gantt (abajo) ---
        JPanel grid = new JPanel(new GridLayout(2, 2, 6, 6));
        grid.add(titulado("1. Colas", pnlColas));
        grid.add(titulado("3. Mapa de memoria", pnlMemoria));
        grid.add(titulado("2. Tabla de procesos / PCB (doble clic = detalle)", pnlPCB));
        grid.add(titulado("4. Interrupciones y eventos", pnlEventos));

        JScrollPane gantt = new JScrollPane(pnlGantt);
        gantt.setPreferredSize(new Dimension(100, 190));
        gantt.setBorder(BorderFactory.createTitledBorder(
                "5. Línea de tiempo  (verde = ejecutando · amarillo = listo · naranja = bloqueado)"));

        JPanel centro = new JPanel(new BorderLayout(6, 6));
        centro.add(grid, BorderLayout.CENTER);
        centro.add(gantt, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        // --- Estadísticas (sur) ---
        lblEstadisticas.setFont(lblEstadisticas.getFont().deriveFont(Font.BOLD));
        add(lblEstadisticas, BorderLayout.SOUTH);
    }

    private JPanel titulado(String titulo, JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(titulo));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    /** Arranca (o reinicia) con un motor nuevo. */
    public void iniciar(MotorSimulacion nuevo) {
        timer.stop();
        motor = nuevo;
        Configuracion cfg = motor.getConfig();
        pnlEventos.limpiar();
        spQuantum.setValue(cfg.quantum);
        spQuantum.setEnabled(cfg.algoritmo == Configuracion.Algoritmo.RR);   // solo RR usa quantum
        lblAlgoritmo.setText("Algoritmo: " + cfg.algoritmo + " | Reemplazo: " + cfg.reemplazo);
        timer.setDelay(1100 - velocidad.getValue() * 100);
        refrescar();
    }

    private void avanzar() {
        motor.tick();
        refrescar();
        if (motor.terminado()) timer.stop();
    }

    private void refrescar() {
        lblReloj.setText("Reloj: " + motor.getReloj());
        pnlColas.actualizar(motor);
        pnlPCB.actualizar(motor);
        pnlMemoria.actualizar(motor);
        pnlEventos.actualizar(motor);
        pnlGantt.actualizar(motor);

        List<PCB> t = motor.getGestorProcesos().todos;
        // El retorno solo tiene sentido cuando al menos un proceso terminó
        String retorno = motor.getGestorProcesos().terminados.isEmpty()
                ? "-" : String.format("%.2f", Estadisticas.retornoPromedio(t));
        lblEstadisticas.setText(String.format(
                "Espera prom.: %.2f   Retorno prom.: %s   Respuesta prom.: %.2f   Cambios de contexto: %d   "
                + "Fallos de página: %d   Interrupciones: %d%s",
                Estadisticas.esperaPromedio(t), retorno, Estadisticas.respuestaPromedio(t),
                Estadisticas.cambiosContexto(t), Estadisticas.fallosPagina(t),
                motor.getInterrupciones().getRegistro().size(),
                motor.terminado() ? "     ✔ Simulación terminada" : ""));
    }
}
