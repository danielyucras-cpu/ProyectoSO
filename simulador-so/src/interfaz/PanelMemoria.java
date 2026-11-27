package interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.JLabel;
import javax.swing.JPanel;
import modelo.Frame;
import modelo.PCB;
import simulacion.MotorSimulacion;
import util.Colores;

/** Panel 3: mapa de memoria. Cada cuadro es un frame, con el color y nombre de su dueño. */
public class PanelMemoria extends JPanel {
    private MotorSimulacion motor;
    private final JLabel lblLibres = new JLabel(" ");
    private final Lienzo lienzo = new Lienzo();

    public PanelMemoria() {
        setLayout(new BorderLayout());
        add(lienzo, BorderLayout.CENTER);
        add(lblLibres, BorderLayout.SOUTH);
    }

    public void actualizar(MotorSimulacion m) {
        motor = m;
        var ram = m.getGestorMemoria().ram;
        lblLibres.setText("Frames libres: " + ram.libres() + " / " + ram.total()
                + "     Fallos de página: " + m.getPaginacion().fallosTotales);
        lienzo.repaint();
    }

    private class Lienzo extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (motor == null) return;
            Frame[] frames = motor.getGestorMemoria().ram.frames;
            int n = frames.length;
            int cols = Math.min(8, n);
            int filas = (n + cols - 1) / cols;
            int w = getWidth() / cols, h = getHeight() / filas;
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            for (int i = 0; i < n; i++) {
                int x = (i % cols) * w, y = (i / cols) * h;
                Frame f = frames[i];
                g.setColor(f.libre() ? Colores.LIBRE : Colores.proceso(f.pid));
                g.fillRect(x + 2, y + 2, w - 4, h - 4);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x + 2, y + 2, w - 4, h - 4);
                g.drawString("f" + i, x + 6, y + 15);
                if (!f.libre()) {
                    PCB dueno = motor.getGestorMemoria().buscar(f.pid);
                    g.setColor(Color.BLACK);
                    g.drawString(dueno.proceso.nombre + ":p" + f.pagina, x + 6, y + h / 2 + 8);
                }
            }
        }
    }
}
