import javax.swing.*;
import java.awt.*;

public class GradientPanel extends JPanel {
    private Color color1;
    private Color color2;

    public GradientPanel() {
        super();
    }

    public GradientPanel(LayoutManager layout) {
        super(layout);
    }

    public void setGradient(Color c1, Color c2) {
        this.color1 = c1;
        this.color2 = c2;
        setOpaque(true); // A gradient panel must be opaque
        repaint(); // Tell Swing to redraw this component
    }

    public void clearGradient() {
        this.color1 = null;
        this.color2 = null;
        setOpaque(false); // Go back to default (transparent)
        repaint(); // Redraw
    }

    @Override
    protected void paintComponent(Graphics g) {
        // 1. CALL SUPER FIRST to clear the panel
        super.paintComponent(g);

        // 2. NOW paint your gradient on top
        if (color1 != null && color2 != null) {
            Graphics2D g2d = (Graphics2D) g;
            int w = getWidth();
            int h = getHeight();
            GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);

            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }
}