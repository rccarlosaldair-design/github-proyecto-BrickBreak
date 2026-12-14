package app;

import components.BlockComponent;
import components.BorderComponent;
import components.PaddleComponent;
import components.PowerUpComponent;
import enums.PowerUpType;
import events.CollisionEvent;
import events.CollisionObserver;
import events.CollisionType;
import events.GameLoop;
import util.SoundPlayer;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Gestiona la aparición, caída, colisión y aplicación de efectos de los power-ups
 * usando los sprites ya definidos en {@link PowerUpType}.
 */
public class PowerUpManager implements CollisionObserver {

    private static final double DROP_CHANCE = 0.40;
    private static final int PADDLE_EXPAND_DELTA = 35;
    private static final int PADDLE_SHRINK_DELTA = 25;
    private static final int PADDLE_MIN_WIDTH = 70;
    private static final int PADDLE_MAX_WIDTH = 220;
    private static final int BONUS_POINTS = 250;

    private final JPanel host;
    private final PaddleComponent paddle;
    private final BorderComponent border;
    private final GameLoop gameLoop;
    private final List<PowerUpComponent> activePowerUps;
    private final Random random;
    private final int basePaddleWidth;

    public PowerUpManager(JPanel host, PaddleComponent paddle, BorderComponent border) {
        this(host, paddle, border, null);
    }

    public PowerUpManager(JPanel host, PaddleComponent paddle, BorderComponent border, GameLoop gameLoop) {
        this.host = host;
        this.paddle = paddle;
        this.border = border;
        this.gameLoop = gameLoop;
        this.activePowerUps = new ArrayList<>();
        this.random = new Random();
        this.basePaddleWidth = paddle.getWidth();
    }

    @Override
    public void onCollision(CollisionEvent event) {
        if (event.type() != CollisionType.BALL_BLOCK) {
            return;
        }

        if (!(event.second() instanceof BlockComponent block) || !block.isDestroyed()) {
            return;
        }

        if (random.nextDouble() >= DROP_CHANCE) {
            return;
        }

        PowerUpType[] types = PowerUpType.values();
        if (types.length == 0) {
            return;
        }

        PowerUpType type = types[random.nextInt(types.length)];
        int posX = block.getX() + (block.getWidth() - PowerUpComponent.FRAME_WIDTH) / 2;
        int posY = block.getY();

        PowerUpComponent powerUp = new PowerUpComponent(type, posX, posY);
        activePowerUps.add(powerUp);
        host.add(powerUp);
        host.repaint();
    }

    public void update() {
        for (PowerUpComponent powerUp : List.copyOf(activePowerUps)) {
            powerUp.updatePosition();

            if (powerUp.getBounds().intersects(paddle.getBounds())) {
                applyEffect(powerUp);
                removePowerUp(powerUp);
            } else if (powerUp.getY() > border.getInnerBounds().getMaxY()) {
                removePowerUp(powerUp);
            }
        }
    }

    private void removePowerUp(PowerUpComponent powerUp) {
        activePowerUps.remove(powerUp);
        host.remove(powerUp);
        host.repaint();
    }

    private void applyEffect(PowerUpComponent powerUp) {
        SoundPlayer.getInstance().playBonus();

        switch (powerUp.getType()) {
            case L_RED, W_PINK -> resizePaddle(paddle.getWidth() + PADDLE_EXPAND_DELTA);
            case S_ORANGE -> resizePaddle(paddle.getWidth() - PADDLE_SHRINK_DELTA);
            case E_BLUE, B_GREEN -> {
                if (gameLoop != null) {
                    gameLoop.addBonusScore(BONUS_POINTS);
                }
            }
            case C_GREEN, T_BLUE -> {
                if (gameLoop != null) {
                    gameLoop.boostBallSpeed(1.18);
                }
            }
            default -> {
                if (gameLoop != null) {
                    gameLoop.addBonusScore(100);
                }
            }
        }

        host.repaint();
    }

    private void resizePaddle(int targetWidth) {
        int clampedWidth = Math.max(PADDLE_MIN_WIDTH, Math.min(PADDLE_MAX_WIDTH, targetWidth));
        int centerX = paddle.getX() + paddle.getWidth() / 2;
        int newX = centerX - clampedWidth / 2;

        if (border != null && border.getInnerBounds() != null) {
            var area = border.getInnerBounds();
            if (newX < area.x) {
                newX = area.x;
            }
            if (newX + clampedWidth > area.x + area.width) {
                newX = area.x + area.width - clampedWidth;
            }
        }

        paddle.setBounds(newX, paddle.getY(), clampedWidth, paddle.getHeight());
    }

    public void clear() {
        for (PowerUpComponent powerUp : List.copyOf(activePowerUps)) {
            host.remove(powerUp);
        }
        activePowerUps.clear();
        paddle.setSize(basePaddleWidth, paddle.getHeight());
        host.repaint();
    }
}