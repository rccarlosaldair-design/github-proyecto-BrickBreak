package components;

import util.ImageCache;

import javax.swing.*;
import java.awt.*;
/**
 * Contenedor visual estilizado con bordes redondeados y fondo personalizado
 */
public class MaterialPanel extends JPanel {

    private Color backgroundColor;
    private int cornerRadius;

    public MaterialPanel() {
        // Actualizado al mismo tono azul oscuro del fondo del juego (0x1a1a2e)
        this(new Color(0x1a1a2e), 16);
    }

    public MaterialPanel(Color backgroundColor, int cornerRadius) {
        this.backgroundColor = backgroundColor;
        this.cornerRadius = cornerRadius;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        g2.dispose();
    }
}