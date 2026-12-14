package components;

import enums.PowerUpType;
import util.ImageCache;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PowerUpComponent extends GameComponent {

    public static final int FRAMES_PER_POWER_UP = 8;
    public static final int POWER_UPS_PER_ROW = 2;
    public static final int FRAME_WIDTH = 44;
    public static final int FRAME_HEIGHT = 24;

    public static final int FALL_SPEED = 2;
    private static final int FRAME_DELAY_MS = 100;

    private final PowerUpType type;
    private final ImageIcon[] frames;
    private int frameIndex = 0;
    private final Timer animationTimer;

    public PowerUpComponent(PowerUpType type, int x, int y) {
        super(x, y, FRAME_WIDTH, FRAME_HEIGHT);
        this.type = type;
        this.frames = new ImageIcon[FRAMES_PER_POWER_UP];

        loadFrames();

        // Configurar el Timer para la animación en bucle de los 8 fotogramas
        animationTimer = new Timer(FRAME_DELAY_MS, e -> {
            frameIndex = (frameIndex + 1) % FRAMES_PER_POWER_UP;
            repaint();
        });

        setOpaque(false);
        setFocusable(false);
    }

    private void loadFrames() {
        // Cargar el spritesheet usando ImageCache una sola vez con la ruta correcta (/image/)
        if (ImageCache.getInstance().getImage("powerups") == null) {
            setImage("powerups", "/image/powerups.png");
        }
        ImageIcon sheet = ImageCache.getInstance().getImage("powerups");

        if (sheet == null || sheet.getImage() == null) {
            return;
        }

        int row = type.getSpriteIndex() / POWER_UPS_PER_ROW;
        int firstColumn = (type.getSpriteIndex() % POWER_UPS_PER_ROW) * FRAMES_PER_POWER_UP;

        for (int frame = 0; frame < FRAMES_PER_POWER_UP; frame++) {
            int sourceX = (firstColumn + frame) * FRAME_WIDTH;
            int sourceY = row * FRAME_HEIGHT;

            BufferedImage frameImage = new BufferedImage(
                    FRAME_WIDTH,
                    FRAME_HEIGHT,
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g2 = frameImage.createGraphics();
            g2.drawImage(
                    sheet.getImage(),
                    0, 0, FRAME_WIDTH, FRAME_HEIGHT,
                    sourceX, sourceY,
                    sourceX + FRAME_WIDTH, sourceY + FRAME_HEIGHT,
                    null
            );
            g2.dispose();

            frames[frame] = new ImageIcon(frameImage);
        }
    }

    public PowerUpType getType() {
        return type;
    }

    public void updatePosition() {
        setLocation(getX(), getY() + FALL_SPEED);
    }

    @Override
    public ImageIcon getImage() {
        if (frames.length == 0 || frames[frameIndex] == null) {
            return null;
        }
        return frames[frameIndex];
    }

    @Override
    public void addNotify() {
        super.addNotify();
        animationTimer.start();
    }

    @Override
    public void removeNotify() {
        animationTimer.stop();
        super.removeNotify();
    }
}