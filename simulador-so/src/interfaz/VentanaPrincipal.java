package interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import modelo.Configuracion;
import modelo.PCB;
import modelo.Proceso;
import simulacion.MotorSimulacion;

/** Ventana principal: menú inicial y navegación entre pantallas (CardLayout). */
public class VentanaPrincipal extends JFrame {
    // Datos compartidos entre pantallas (la interfaz los edita, el motor los lee)
    private final Configuracion config = new Configuracion();
    private final List<Proceso> procesos = new ArrayList<>();

    private final CardLayout cards = new CardLayout();
    private final JPanel contenedor = new JPanel(cards);
    private final PanelConfiguracion panelConfig;
    private final PanelSimulacion panelSim;

    public VentanaPrincipal() {
        super("Simulador de Sistema Operativo - Procesos y Memoria");
        panelConfig = new PanelConfiguracion(this);
        panelSim = new PanelSimulacion(this);

        contenedor.add(crearMenu(), "MENU");
        contenedor.add(new PanelIngreso(this), "INGRESO");
        contenedor.add(panelConfig, "CONFIG");
        contenedor.add(panelSim, "SIM");
        add(contenedor);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
    }

    public Configuracion getConfig() { return config; }
    public List<Proceso> getProcesos() { return procesos; }
    public void mostrar(String pantalla) { cards.show(contenedor, pantalla); }

    /** Primera pantalla: óvalo UNI a la izquierda; título y 3 botones a la derecha. */
    private JPanel crearMenu() {
        JPanel menu = new JPanel(new GridLayout(1, 2, 20, 0));
        menu.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        menu.add(new Logo());

        JPanel der = new JPanel(new GridLayout(4, 1, 0, 18));
        JLabel titulo = new JLabel("<html><center>Simulador de SO<br><small>Planificación de procesos y memoria</small></center></html>",
                JLabel.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 26f));
        der.add(titulo);

        JButton btnIngreso = new JButton("Ingreso de procesos");
        JButton btnConfig = new JButton("Configuración");
        JButton btnSim = new JButton("Iniciar simulación");
        for (JButton b : new JButton[]{btnIngreso, btnConfig, btnSim}) {
            b.setFont(b.getFont().deriveFont(16f));
            der.add(b);
        }
        btnIngreso.addActionListener(e -> mostrar("INGRESO"));
        btnConfig.addActionListener(e -> { panelConfig.cargar(); mostrar("CONFIG"); });
        btnSim.addActionListener(e -> iniciarSimulacion());
        menu.add(der);
        return menu;
    }

    private void iniciarSimulacion() {
        if (procesos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero ingresa al menos un proceso.");
            return;
        }
        String error = config.validar();
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Configuración inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        for (Proceso p : procesos) {
            int paginas = (int) Math.ceil((double) p.tamanoKB / config.paginaKB);
            if (paginas > config.totalFrames()) {
                JOptionPane.showMessageDialog(this, p.nombre + " necesita " + paginas
                        + " páginas pero la RAM solo tiene " + config.totalFrames() + " frames.\n"
                        + "Sube la RAM o baja el tamaño del proceso.", "Proceso muy grande", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        panelSim.iniciar(new MotorSimulacion(config, procesos));
        mostrar("SIM");
    }

    /** Óvalo con "UNI" (el boceto de tu pantalla). */
    private static class Logo extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth() - 20, h = getHeight() - 20;
            g.setColor(Color.BLACK);
            g.drawOval(10, 10, w, h);
            g.setFont(new Font(Font.SERIF, Font.BOLD, Math.max(24, w / 5)));
            g.drawString("UNI", 10 + w / 2 - g.getFontMetrics().stringWidth("UNI") / 2, 10 + h / 2 + 12);
        }
    }
}
