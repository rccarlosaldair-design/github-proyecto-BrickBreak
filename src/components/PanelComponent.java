package components;

import util.ImageCache;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.Objects;

public class PanelComponent extends MaterialPanel {

    private static final String DEFAULT_BACKGROUND_PATH = "/image/panel-test.jpg";

    private ImageIcon defaultImage;
    private ImageIcon image;

    public PanelComponent(Dimension size) {
        super();
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBounds(0, 0, size.width, size.height);
        this.defaultImage = resolveClasspathIcon(DEFAULT_BACKGROUND_PATH);
        this.image = this.defaultImage;
    }

    public PanelComponent(String name, String path, Dimension size) {
        super();
        setBorder(new EmptyBorder(25, 25, 25, 25));
        setBounds(0, 0, size.width, size.height);
        try {
            ImageIcon cachedImage = ImageCache.getInstance().getImage(name);
            if (cachedImage == null) {
                cachedImage = new ImageIcon(Objects.requireNonNull(getClass().getResource(path)));
                ImageCache.getInstance().addImage(name, cachedImage);
            }
            this.defaultImage = cachedImage;
            this.image = cachedImage;
        } catch (Exception e) {
            System.err.println("Error al cargar la imagen inicial del panel: " + e.getMessage());
            this.defaultImage = resolveClasspathIcon(DEFAULT_BACKGROUND_PATH);
            this.image = this.defaultImage;
        }
    }

    /**
     * Sustituye directamente la imagen de fondo del área de juego y repinta.
     */
    public void setBackgroundImage(ImageIcon newImage) {
        this.image = (newImage != null) ? newImage : defaultImage;
        repaint();
    }

    /**
     * Limpia el fondo anterior y carga la imagen del nivel desde classpath o ruta externa.
     * Si la ruta no existe o falla, informa el error y aplica el fondo predeterminado.
     */
    public void loadBackgroundImage(String path) {
        // 1. Limpiar el fondo anterior primero
        this.image = null;

        if (path == null || path.isBlank() || "null".equalsIgnoreCase(path.trim())) {
            System.err.println("Aviso: Ruta de fondo vacía o nula. Se usará el fondo predeterminado.");
            this.image = defaultImage;
            repaint();
            return;
        }

        ImageIcon loaded = null;
        try {
            if (path.startsWith("/")) {
                loaded = resolveClasspathIcon(path);
            } else {
                File file = new File(path);
                if (file.isFile()) {
                    BufferedImage buffered = ImageIO.read(file);
                    if (buffered != null) {
                        loaded = new ImageIcon(buffered);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al leer la imagen de fondo '" + path + "': " + e.getMessage());
        }

        if (loaded == null || loaded.getImage() == null) {
            System.err.println("Error: No se encontró la imagen de fondo '" + path + "'. Se usará el fondo predeterminado.");
            this.image = defaultImage;
        } else {
            this.image = loaded;
        }

        repaint();
    }

    private ImageIcon resolveClasspathIcon(String resourcePath) {
        URL url = getClass().getResource(resourcePath);
        return url != null ? new ImageIcon(url) : null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image != null && image.getImage() != null) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(image.getImage(), 0, 0, getWidth(), getHeight(), this);
            g2.dispose();
        }
    }
}