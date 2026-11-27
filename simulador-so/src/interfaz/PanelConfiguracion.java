package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import modelo.Configuracion;
import modelo.Configuracion.Algoritmo;
import modelo.Configuracion.Reemplazo;

/** Pantalla "Configuración": planificación, memoria y sistema. */
public class PanelConfiguracion extends JPanel {
    private final VentanaPrincipal ventana;

    private final JRadioButton rbFCFS = new JRadioButton("FCFS");
    private final JRadioButton rbSJF = new JRadioButton("SJF");
    private final JRadioButton rbRR = new JRadioButton("Round Robin (con prioridades)");
    private final JSpinner spQuantum = new JSpinner(new SpinnerNumberModel(4, 1, 999, 1));

    private final JSpinner spRam = new JSpinner(new SpinnerNumberModel(256, 16, 65536, 16));
    private final JSpinner spPagina = new JSpinner(new SpinnerNumberModel(16, 1, 1024, 1));
    private final JRadioButton rbFIFO = new JRadioButton("FIFO");
    private final JRadioButton rbLRU = new JRadioButton("LRU");
    private final JLabel lblFrames = new JLabel();

    private final JSpinner spGrado = new JSpinner(new SpinnerNumberModel(4, 1, 99, 1));
    private final JSpinner spPenal = new JSpinner(new SpinnerNumberModel(2, 0, 20, 1));

    public PanelConfiguracion(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Configuración");
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1; c.insets = new Insets(4, 0, 4, 0);
        c.gridy = 0; centro.add(bloquePlanificacion(), c);
        c.gridy = 1; centro.add(bloqueMemoria(), c);
        c.gridy = 2; centro.add(bloqueSistema(), c);
        c.gridy = 3; c.weighty = 1; centro.add(new JPanel(), c);
        add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnRestaurar = new JButton("Restaurar valores");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnVolver = new JButton("← Volver sin guardar");
        btnRestaurar.addActionListener(e -> cargar(new Configuracion()));
        btnGuardar.addActionListener(e -> guardar());
        btnVolver.addActionListener(e -> ventana.mostrar("MENU"));
        botones.add(btnVolver); botones.add(btnRestaurar); botones.add(btnGuardar);
        add(botones, BorderLayout.SOUTH);

        // El quantum solo se habilita con Round Robin; los frames se recalculan al editar RAM o página
        java.awt.event.ActionListener alAlgoritmo = e -> spQuantum.setEnabled(rbRR.isSelected());
        rbFCFS.addActionListener(alAlgoritmo); rbSJF.addActionListener(alAlgoritmo); rbRR.addActionListener(alAlgoritmo);
        spRam.addChangeListener(e -> actualizarFrames());
        spPagina.addChangeListener(e -> actualizarFrames());

        cargar(ventana.getConfig());
    }

    private JPanel bloquePlanificacion() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Planificación"));
        ButtonGroup g = new ButtonGroup();
        g.add(rbFCFS); g.add(rbSJF); g.add(rbRR);
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radios.add(rbFCFS); radios.add(rbSJF); radios.add(rbRR);
        fila(p, 0, "Algoritmo:", radios);
        fila(p, 1, "Quantum (solo RR):", spQuantum);
        return p;
    }

    private JPanel bloqueMemoria() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Memoria"));
        ButtonGroup g = new ButtonGroup();
        g.add(rbFIFO); g.add(rbLRU);
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radios.add(rbFIFO); radios.add(rbLRU);
        fila(p, 0, "Tamaño de RAM (KB):", spRam);
        fila(p, 1, "Tamaño de página (KB):", spPagina);
        fila(p, 2, "Frames totales:", lblFrames);
        fila(p, 3, "Reemplazo de páginas:", radios);
        return p;
    }

    private JPanel bloqueSistema() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Sistema"));
        fila(p, 0, "Grado de multiprogramación:", spGrado);
        fila(p, 1, "Penalización por fallo de página (ticks):", spPenal);
        return p;
    }

    private void fila(JPanel p, int y, String texto, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y; c.insets = new Insets(3, 6, 3, 6); c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; p.add(new JLabel(texto), c);
        c.gridx = 1; c.weightx = 1; p.add(comp, c);
    }

    private void actualizarFrames() {
        int ram = (Integer) spRam.getValue(), pag = (Integer) spPagina.getValue();
        lblFrames.setText(ram % pag == 0 ? String.valueOf(ram / pag) : "— (la RAM debe ser múltiplo de la página)");
    }

    /** Pone en los controles los valores de una configuración. */
    public void cargar() { cargar(ventana.getConfig()); }

    private void cargar(Configuracion c) {
        rbFCFS.setSelected(c.algoritmo == Algoritmo.FCFS);
        rbSJF.setSelected(c.algoritmo == Algoritmo.SJF);
        rbRR.setSelected(c.algoritmo == Algoritmo.RR);
        spQuantum.setValue(c.quantum);
        spQuantum.setEnabled(c.algoritmo == Algoritmo.RR);
        spRam.setValue(c.ramKB);
        spPagina.setValue(c.paginaKB);
        rbFIFO.setSelected(c.reemplazo == Reemplazo.FIFO);
        rbLRU.setSelected(c.reemplazo == Reemplazo.LRU);
        spGrado.setValue(c.gradoMultiprogramacion);
        spPenal.setValue(c.penalizacionFallo);
        actualizarFrames();
    }

    private void guardar() {
        Configuracion nueva = new Configuracion();
        nueva.algoritmo = rbSJF.isSelected() ? Algoritmo.SJF : rbRR.isSelected() ? Algoritmo.RR : Algoritmo.FCFS;
        nueva.quantum = (Integer) spQuantum.getValue();
        nueva.ramKB = (Integer) spRam.getValue();
        nueva.paginaKB = (Integer) spPagina.getValue();
        nueva.reemplazo = rbLRU.isSelected() ? Reemplazo.LRU : Reemplazo.FIFO;
        nueva.gradoMultiprogramacion = (Integer) spGrado.getValue();
        nueva.penalizacionFallo = (Integer) spPenal.getValue();

        String error = nueva.validar();
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Configuración inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        ventana.getConfig().copiarDe(nueva);
        ventana.mostrar("MENU");
    }
}
