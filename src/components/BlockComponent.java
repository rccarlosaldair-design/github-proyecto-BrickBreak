package components;

import util.ImageCache;
import util.SoundPlayer;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class BlockComponent extends GameComponent {

    private boolean destroyed = false;
    private final String imageName;
    private Image image;
    private final int points = 100;

    public BlockComponent(int x, int y, int width, int height, String imageName, String imagePath) {
        super(x, y, width, height);
        this.imageName = imageName;
        setOpaque(false);
        initImage(imagePath);
    }

    private void initImage(String path) {
        try {
            ImageIcon icon = null;
            if (imageName != null) {
                icon = ImageCache.getInstance().getImage(imageName);
            }
            if (icon == null && path != null) {
                URL url = getClass().getResource(path);
                if (url != null) {
                    icon = new ImageIcon(url);
                    if (imageName != null) {
                        ImageCache.getInstance().addImage(imageName, icon);
                    }
                }
            }
            if (icon != null) {
                this.image = icon.getImage();
            }
        } catch (Exception e) {
            System.err.println("Error cargando textura de bloque (" + imageName + "): " + e.getMessage());
        }
    }

    public void destroy() {
        if (!destroyed) {
            destroyed = true;
            setVisible(false);
            SoundPlayer.getInstance().playBlock();
        }
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    // <-- MÉTODO NUEVO: Restaura el bloque para los siguientes niveles -->
    public void reset() {
        this.destroyed = false;
        setVisible(true);
    }

    public int getPoints() {
        return points;
    }

    @Override
    public ImageIcon getImage() {
        if (imageName != null) {
            ImageIcon icon = ImageCache.getInstance().getImage(imageName);
            if (icon == null && image != null) {
                return new ImageIcon(icon.getImage());
            }
            return icon;
        }
        return image != null ? new ImageIcon(image) : null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (!destroyed) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (image != null) {
                g2.drawImage(image, 0, 0, getWidth(), getHeight(), this);
            } else {
                g2.setColor(new Color(0xF4D35E));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }
            g2.dispose();
        }
    }
}