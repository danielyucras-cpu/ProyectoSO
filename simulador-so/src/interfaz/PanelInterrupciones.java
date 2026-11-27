package interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import simulacion.MotorSimulacion;

/** Panel 4: registro cronológico de eventos e interrupciones (el más reciente arriba). */
public class PanelInterrupciones extends JPanel {
    private final JTextArea area = new JTextArea();
    private int mostrados = 0;

    public PanelInterrupciones() {
        setLayout(new BorderLayout());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        add(new JScrollPane(area), BorderLayout.CENTER);
    }

    public void limpiar() {
        area.setText("");
        mostrados = 0;
    }

    public void actualizar(MotorSimulacion m) {
        List<String> ev = m.getEventos();
        if (ev.size() < mostrados) limpiar();
        while (mostrados < ev.size()) area.insert(ev.get(mostrados++) + "\n", 0);
        area.setCaretPosition(0);
    }
}
