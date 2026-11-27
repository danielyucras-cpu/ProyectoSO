package interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import modelo.OperacionES;
import modelo.Proceso;
import modelo.TipoInterrupcion;

/** Pantalla "Ingreso de procesos": formulario + tabla de procesos + rellenado automático. */
public class PanelIngreso extends JPanel {
    private final VentanaPrincipal ventana;
    private final Random rnd = new Random();

    // Campos del formulario
    private final JTextField txtNombre = new JTextField(10);
    private final JSpinner spLlegada = new JSpinner(new SpinnerNumberModel(0, 0, 999, 1));
    private final JSpinner spBurst = new JSpinner(new SpinnerNumberModel(5, 1, 999, 1));
    private final JSpinner spPrioridad = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
    private final JSpinner spTamano = new JSpinner(new SpinnerNumberModel(16, 1, 4096, 1));

    // Operaciones de E/S del proceso que se está armando
    private final JSpinner spInstante = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JComboBox<TipoInterrupcion> cmbTipo =
            new JComboBox<>(new TipoInterrupcion[]{TipoInterrupcion.LECTURA, TipoInterrupcion.ESCRITURA});
    private final JSpinner spDuracion = new JSpinner(new SpinnerNumberModel(2, 1, 99, 1));
    private final DefaultListModel<String> modeloES = new DefaultListModel<>();
    private final List<OperacionES> esActuales = new ArrayList<>();

    // Tabla de procesos ya ingresados
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"PID", "Nombre", "Llegada", "Burst", "Prior.", "Tamaño KB", "E/S"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modeloTabla);

    public PanelIngreso(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titulo = new JLabel("Ingreso de procesos");
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        add(titulo, BorderLayout.NORTH);

        add(crearFormulario(), BorderLayout.WEST);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(crearBotones(), BorderLayout.SOUTH);
        refrescarTabla();
    }

    private JPanel crearFormulario() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Nuevo proceso"));
        int y = 0;
        fila(p, y++, "Nombre (opcional):", txtNombre);
        fila(p, y++, "Tiempo de llegada:", spLlegada);
        fila(p, y++, "Burst (CPU):", spBurst);
        fila(p, y++, "Prioridad (1 = mayor):", spPrioridad);
        fila(p, y++, "Tamaño (KB):", spTamano);

        JPanel es = new JPanel(new GridBagLayout());
        es.setBorder(BorderFactory.createTitledBorder("Operaciones de E/S (opcional)"));
        fila(es, 0, "Al ejecutar (unidades):", spInstante);
        fila(es, 1, "Tipo:", cmbTipo);
        fila(es, 2, "Duración:", spDuracion);
        JButton btnES = new JButton("+ Agregar E/S");
        btnES.addActionListener(e -> agregarES());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.insets = new Insets(4, 4, 4, 4);
        es.add(btnES, c);
        c.gridy = 4; c.fill = GridBagConstraints.BOTH;
        JScrollPane sp = new JScrollPane(new JList<>(modeloES));
        sp.setPreferredSize(new java.awt.Dimension(220, 60));
        es.add(sp, c);

        GridBagConstraints c2 = new GridBagConstraints();
        c2.gridx = 0; c2.gridy = y++; c2.gridwidth = 2; c2.fill = GridBagConstraints.HORIZONTAL;
        c2.insets = new Insets(8, 4, 4, 4);
        p.add(es, c2);

        JButton btnAgregar = new JButton("Agregar proceso");
        btnAgregar.addActionListener(e -> agregarProceso());
        c2.gridy = y;
        p.add(btnAgregar, c2);

        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(p, BorderLayout.NORTH);
        return envoltorio;
    }

    private void fila(JPanel p, int y, String texto, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = y; c.insets = new Insets(3, 4, 3, 4); c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        p.add(new JLabel(texto), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        p.add(comp, c);
    }

    private JPanel crearBotones() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnAleatorio = new JButton("Generar aleatorios (5)");
        JButton btnEjemplo = new JButton("Cargar ejemplo");
        JButton btnEliminar = new JButton("Eliminar seleccionado");
        JButton btnLimpiar = new JButton("Limpiar todo");
        JButton btnVolver = new JButton("← Volver al menú");
        btnAleatorio.addActionListener(e -> generarAleatorios());
        btnEjemplo.addActionListener(e -> cargarEjemplo());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnLimpiar.addActionListener(e -> { ventana.getProcesos().clear(); Proceso.reiniciarContador(); refrescarTabla(); });
        btnVolver.addActionListener(e -> ventana.mostrar("MENU"));
        p.add(btnAleatorio); p.add(btnEjemplo); p.add(btnEliminar); p.add(btnLimpiar); p.add(btnVolver);
        return p;
    }

    // ---------- acciones ----------

    private void agregarES() {
        int instante = (Integer) spInstante.getValue();
        int burst = (Integer) spBurst.getValue();
        if (instante >= burst) {
            JOptionPane.showMessageDialog(this, "La E/S debe ocurrir antes de que termine el burst (" + burst + ").");
            return;
        }
        OperacionES op = new OperacionES(instante, (TipoInterrupcion) cmbTipo.getSelectedItem(),
                (Integer) spDuracion.getValue());
        esActuales.add(op);
        modeloES.addElement(op.toString());
    }

    private void agregarProceso() {
        int burst = (Integer) spBurst.getValue();
        for (OperacionES op : esActuales) {
            if (op.instante >= burst) {
                JOptionPane.showMessageDialog(this, "Hay una E/S que ocurre después del burst. Revisa los datos.");
                return;
            }
        }
        ventana.getProcesos().add(new Proceso(txtNombre.getText(), (Integer) spLlegada.getValue(), burst,
                (Integer) spPrioridad.getValue(), (Integer) spTamano.getValue(), esActuales));
        esActuales.clear();
        modeloES.clear();
        txtNombre.setText("");
        refrescarTabla();
    }

    private void generarAleatorios() {
        for (int i = 0; i < 5; i++) {
            int burst = 2 + rnd.nextInt(9);                    // 2..10
            List<OperacionES> es = new ArrayList<>();
            if (rnd.nextInt(100) < 40) {                       // 40% con una E/S
                es.add(new OperacionES(1 + rnd.nextInt(burst - 1),
                        rnd.nextBoolean() ? TipoInterrupcion.LECTURA : TipoInterrupcion.ESCRITURA,
                        1 + rnd.nextInt(3)));
            }
            ventana.getProcesos().add(new Proceso("", rnd.nextInt(11), burst, 1 + rnd.nextInt(5),
                    4 * (1 + rnd.nextInt(16)), es));           // tamaño 4..64 KB
        }
        refrescarTabla();
    }

    private void cargarEjemplo() {
        ventana.getProcesos().clear();
        Proceso.reiniciarContador();
        ventana.getProcesos().add(new Proceso("P1", 0, 7, 1, 32, null));
        ventana.getProcesos().add(new Proceso("P2", 1, 5, 1, 48, null));
        ventana.getProcesos().add(new Proceso("P3", 2, 3, 1, 16, null));
        ventana.getProcesos().add(new Proceso("P4", 4, 6, 1, 64, null));
        refrescarTabla();
    }

    private void eliminarSeleccionado() {
        int r = tabla.getSelectedRow();
        if (r >= 0) { ventana.getProcesos().remove(r); refrescarTabla(); }
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        for (Proceso p : ventana.getProcesos()) {
            modeloTabla.addRow(new Object[]{p.pid, p.nombre, p.llegada, p.burst, p.prioridad, p.tamanoKB,
                    p.operacionesES.isEmpty() ? "-" : p.operacionesES.toString()});
        }
    }
}
