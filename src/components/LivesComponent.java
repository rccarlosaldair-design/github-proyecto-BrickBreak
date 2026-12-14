package components;

import util.ImageCache;
import javax.swing.*;
import java.awt.*;

public class LivesComponent extends JComponent {
    public static final int MAX_LIVES = 4;
    public static final int INITIAL_LIVES = 3;
    private static final int ICON_WIDTH = 62;
    private static final int ICON_HEIGHT = 58;
    private static final int ICON_GAP = 4;

    private ImageIcon lifeIcon;
    private ImageIcon noLifeIcon;
    private int lives;

    public LivesComponent() {
        this(INITIAL_LIVES);
    }

    public LivesComponent(int lives) {
        setLives(lives);
        loadIcons();
    }

    public LivesComponent(int lives, int x, int y, int width, int height) {
        this(lives);
        setBounds(x, y, width, height);
    }

    private void loadIcons() {
        try {
            lifeIcon = ImageCache.getInstance().getImage("life");
            if (lifeIcon == null) {
                lifeIcon = new ImageIcon(getClass().getResource("/image/life.png"));
                ImageCache.getInstance().addImage("life", lifeIcon);
            }
            noLifeIcon = ImageCache.getInstance().getImage("no-life");
            if (noLifeIcon == null) {
                noLifeIcon = new ImageIcon(getClass().getResource("/image/no-life.png"));
                ImageCache.getInstance().addImage("no-life", noLifeIcon);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ocurrió un error al cargar la imagen!");
        }
    }

    public void setLives(int lives) {
        this.lives = Math.max(0, Math.min(MAX_LIVES, lives));
        repaint();
    }

    public int getLives() {
        return lives;
    }

    public void loseLife() {
        setLives(lives - 1);
    }

    public void addLife() {
        setLives(lives + 1);
    }

    public void reset() {
        setLives(INITIAL_LIVES);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (lifeIcon == null || noLifeIcon == null) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int totalWidthOriginal = MAX_LIVES * ICON_WIDTH + (MAX_LIVES - 1) * ICON_GAP;
        double scale = (double) getWidth() / totalWidthOriginal;
        int currentWidth = (int) (ICON_WIDTH * scale);
        int currentHeight = (int) (ICON_HEIGHT * scale);
        int gap = (int) (ICON_GAP * scale);

        int y = (getHeight() - currentHeight) / 2;

        for (int i = 0; i < MAX_LIVES; i++) {
            ImageIcon icon = (i < lives) ? lifeIcon : noLifeIcon;
            int x = i * (currentWidth + gap);
            g2.drawImage(icon.getImage(), x, y, currentWidth, currentHeight, this);
        }
        g2.dispose();
    }
}