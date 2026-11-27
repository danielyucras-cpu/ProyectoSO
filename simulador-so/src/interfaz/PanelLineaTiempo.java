package interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.List;
import javax.swing.JPanel;
import modelo.EstadoProceso;
import modelo.PCB;
import simulacion.MotorSimulacion;
import util.Colores;

/** Panel 5: diagrama de Gantt. Una fila CPU + una fila por proceso; una celda por tick. */
public class PanelLineaTiempo extends JPanel {
    private static final int CELDA = 20, FILA = 24, MARGEN = 80, TOP = 8;
    private MotorSimulacion motor;

    public void actualizar(MotorSimulacion m) {
        motor = m;
        int filas = m.getGestorProcesos().todos.size() + 1;
        int w = MARGEN + (m.getReloj() + 3) * CELDA;
        int h = TOP + (filas + 1) * FILA + 10;
        setPreferredSize(new Dimension(w, h));
        revalidate();
        repaint();
        scrollRectToVisible(new Rectangle(w - 1, 0, 1, 1));   // sigue al último tick
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (motor == null) return;
        List<PCB> pcbs = motor.getGestorProcesos().todos;
        int t = motor.getReloj();
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));

        // Fila 0: CPU (color por proceso)
        g.setColor(Color.BLACK);
        g.drawString("CPU", 8, TOP + 16);
        for (int i = 0; i < t; i++) {
            int pid = motor.getLineaCPU().get(i);
            if (pid == -1) continue;
            celda(g, i, 0, Colores.proceso(pid));
            g.setColor(Color.BLACK);
            g.drawString(String.valueOf(pid), MARGEN + i * CELDA + 7, TOP + 16);
        }

        // Filas 1..n: una por proceso (color por estado)
        for (int f = 0; f < pcbs.size(); f++) {
            PCB p = pcbs.get(f);
            int y = TOP + (f + 1) * FILA;
            g.setColor(Color.BLACK);
            g.drawString(p.proceso.nombre, 8, y + 16);
            List<EstadoProceso> h = motor.getHistorial().get(p.pid);
            for (int i = 0; i < t; i++) {
                EstadoProceso e = h.get(i);
                if (e == EstadoProceso.EJECUTANDO || e == EstadoProceso.LISTO || e == EstadoProceso.BLOQUEADO) {
                    celda(g, i, f + 1, Colores.estado(e));
                }
            }
        }

        // Eje de tiempo
        int yEje = TOP + (pcbs.size() + 1) * FILA + 14;
        g.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= t; i += 5) g.drawString(String.valueOf(i), MARGEN + i * CELDA, yEje);
    }

    private void celda(Graphics g, int tick, int fila, Color c) {
        int x = MARGEN + tick * CELDA, y = TOP + fila * FILA;
        g.setColor(c);
        g.fillRect(x, y + 2, CELDA, FILA - 4);
        g.setColor(new Color(0, 0, 0, 60));
        g.drawRect(x, y + 2, CELDA, FILA - 4);
    }
}
