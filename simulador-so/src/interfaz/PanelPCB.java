package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.PCB;
import simulacion.MotorSimulacion;
import util.Colores;

/** Panel 2: una fila por proceso. Doble clic = PCB completo (con su tabla de páginas). */
public class PanelPCB extends JPanel {
    private static final String[] COLUMNAS =
        {"PID", "Nombre", "Estado", "Burst rest.", "Prior.", "Espera", "Págs", "Fallos", "CC"};

    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private List<PCB> pcbs = new ArrayList<>();

    public PanelPCB() {
        setLayout(new BorderLayout());
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);   // "EJECUTANDO" no cabe en el ancho por defecto

        // Colorea la columna "Estado" según el estado del proceso
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) comp.setBackground(c == 2 && r < pcbs.size() ? Colores.estado(pcbs.get(r).estado) : Color.WHITE);
                return comp;
            }
        });

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;
                int r = tabla.getSelectedRow();
                if (r < 0 || r >= pcbs.size()) return;
                JTextArea area = new JTextArea(pcbs.get(r).detalle());
                area.setEditable(false);
                area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
                JOptionPane.showMessageDialog(PanelPCB.this, area, "PCB de " + pcbs.get(r).proceso.nombre,
                        JOptionPane.PLAIN_MESSAGE);
            }
        });
    }

    public void actualizar(MotorSimulacion m) {
        pcbs = m.getGestorProcesos().todos;
        int sel = tabla.getSelectedRow();
        modelo.setRowCount(0);
        for (PCB p : pcbs) {
            modelo.addRow(new Object[]{p.pid, p.proceso.nombre, p.estado, p.burstRestante, p.prioridad,
                    p.espera, p.numPaginas, p.fallosPagina, p.cambiosContexto});
        }
        if (sel >= 0 && sel < pcbs.size()) tabla.setRowSelectionInterval(sel, sel);
    }
}
