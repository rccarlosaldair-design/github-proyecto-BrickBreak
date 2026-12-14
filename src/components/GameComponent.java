package components;

import util.ImageCache;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/**
 * Componente base para todos los componentes del juego.
 */
public abstract class GameComponent extends JComponent {

    /**
     * Constructor base con parámetros individuales.
     *
     * @param x posición x del componente
     * @param y posición y del componente
     * @param width ancho del componente
     * @param height alto del componente
     */
    public GameComponent(int x, int y, int width, int height) {
        setBounds(x, y, width, height);
    }

    /**
     * Constructor sobrecargado para soportar delimitaciones basadas en Rectangle.
     *
     * @param bounds objeto Rectangle con posición y tamaño
     */
    public GameComponent(Rectangle bounds) {
        if (bounds != null) {
            setBounds(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    /**
     * Carga una imagen en memoria.
     *
     * @param name nombre de la imagen
     * @param path ruta de la imagen
     */
    public void setImage(String name, String path) {
        try {
            ImageIcon image = new ImageIcon(Objects.requireNonNull(getClass().getResource(path)));
            ImageCache.getInstance().addImage(name, image);
        } catch (Exception e) {
            System.err.println("Ocurrió un error al cargar la imagen (" + path + "): " + e.getMessage());
        }
    }

    /**
     * Obtiene la imagen del componente.
     *
     * @return la imagen del componente
     */
    public abstract ImageIcon getImage();

    /**
     * Pinta el componente por defecto.
     *
     * @param g el Graphics del componente
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (getImage() != null && getImage().getImage() != null) {
            g2.drawImage(getImage().getImage(), 0, 0, getWidth(), getHeight(), this);
        }

        g2.dispose();
    }
}