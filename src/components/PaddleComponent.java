package components;

import util.ImageCache;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class PaddleComponent extends GameComponent {
    private ImageIcon icon;

    public PaddleComponent(int x, int y, int width, int height) {
        super(x, y, width, height);
        setOpaque(false);
        initImage();
    }

    private void initImage() {
        try {
            // Intenta obtener la imagen desde el ImageCache
            icon = ImageCache.getInstance().getImage("paddle");
            if (icon == null) {
                // Si no está en caché, la carga directamente de los recursos
                URL url = getClass().getResource("/image/paddle.png");
                if (url != null) {
                    icon = new ImageIcon(url);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public ImageIcon getImage() {
        return icon;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (icon != null && icon.getImage() != null) {
            // Dibuja la imagen ajustada al tamaño del componente
            g.drawImage(icon.getImage(), 0, 0, getWidth(), getHeight(), this);
        } else {
            // Fallback visual por seguridad si la imagen no llegara a cargar
            g.setColor(Color.LIGHT_GRAY);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}