package components;

import util.ImageCache;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class BallComponent extends GameComponent {

    public static final int BALL_SIZE = 20;

    private int vx;
    private int vy;
    private ImageIcon image;

    public BallComponent(int x, int y, int diameter) {
        super(x, y, diameter, diameter);
        setOpaque(false);
        initImage();
    }

    public BallComponent(int x, int y) {
        this(x, y, BALL_SIZE);
    }

    private void initImage() {
        try {
            image = ImageCache.getInstance().getImage("ball");
            if (image == null) {
                URL imgUrl = getClass().getResource("/image/ball.png");
                if (imgUrl != null) {
                    image = new ImageIcon(imgUrl);
                }
            }
        } catch (Exception e) {
            System.err.println("Aviso al cargar ball.png: " + e.getMessage());
        }
    }

    public int getVx() { return vx; }
    public void setVx(int vx) { this.vx = vx; }
    public int getVy() { return vy; }
    public void setVy(int vy) { this.vy = vy; }
    public void setY(int y) { setLocation(getX(), y); }

    @Override
    public ImageIcon getImage() {
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        if (image != null && image.getImage() != null) {
            g2.drawImage(image.getImage(), 0, 0, getWidth(), getHeight(), this);
        } else {
            // Respaldo visual por si llegara a fallar
            g2.setColor(new Color(0xE63946));
            g2.fillOval(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
    }
}