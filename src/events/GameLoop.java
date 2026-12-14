package events;

import app.PowerUpManager;
import components.BallComponent;
import components.BlockComponent;
import components.BorderComponent;
import components.LevelPanel;
import components.LivePanel;
import components.LivesComponent;
import components.PaddleComponent;
import components.RecordPanel;
import components.ScorePanel;
import enums.State;
import util.MusicPlayer;
import util.SoundPlayer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Bucle principal del juego con velocidad de pelota acelerada para partidas ágiles
 * e integración con {@link PowerUpManager}.
 */
public class GameLoop implements ActionListener, CollisionObserver {

    private static final int FPS = 60;
    private static final int DELAY_MS = 1000 / FPS;

    // Velocidad más rápida para partidas ágiles en el video
    private static final int INITIAL_VX = 5;
    private static final int INITIAL_VY = -5;
    private static final int MAX_SPEED = 9;

    private final JComponent host;
    private final PaddleComponent paddle;
    private final BallComponent ball;
    private final BorderComponent border;
    private BlockComponent[][] blocks;
    private final CollisionSystem collisionSystem;
    private final Timer timer;

    private final ScorePanel scorePanel;
    private final RecordPanel recordPanel;
    private final LivePanel livePanel;
    private final LevelPanel levelPanel;
    private final PowerUpManager powerUpManager;

    private GameStateListener stateListener;
    private State state = State.READY;
    private int vx = INITIAL_VX;
    private int vy = INITIAL_VY;

    private int score = 0;
    private int record = 0;
    private int lives = LivesComponent.INITIAL_LIVES;

    public GameLoop(JComponent host, BallComponent ball, PaddleComponent paddle,
                    BorderComponent border, BlockComponent[][] blocks,
                    CollisionSystem collisionSystem,
                    ScorePanel scorePanel, RecordPanel recordPanel, LivePanel livePanel, LevelPanel levelPanel) {
        this.host = host;
        this.ball = ball;
        this.border = border;
        this.paddle = paddle;
        this.blocks = blocks;
        this.collisionSystem = collisionSystem;
        this.scorePanel = scorePanel;
        this.recordPanel = recordPanel;
        this.livePanel = livePanel;
        this.levelPanel = levelPanel;
        this.powerUpManager = new PowerUpManager((JPanel) host, paddle, border, this);
        this.timer = new Timer(DELAY_MS, this);
        this.timer.setCoalesce(true);
        this.collisionSystem.addObserver(this);
        this.collisionSystem.addObserver(this.powerUpManager);
    }

    public State getState() {
        return state;
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public void setRecord(int record) {
        this.record = Math.max(0, record);
        if (this.recordPanel != null) {
            this.recordPanel.setRecord(this.record);
        }
    }

    public void setBlocks(BlockComponent[][] blocks) {
        this.blocks = blocks;
    }

    /**
     * Suma puntos adicionales al puntaje actual (usado por power-ups de bonificación).
     */
    public void addBonusScore(int bonus) {
        if (bonus <= 0) {
            return;
        }
        score += bonus;
        if (scorePanel != null) {
            scorePanel.setScore(score);
        }
        if (score > record) {
            record = score;
            if (recordPanel != null) {
                recordPanel.setRecord(record);
            }
        }
    }

    /**
     * Incrementa la velocidad actual de la pelota dentro de un límite seguro.
     */
    public void boostBallSpeed(double factor) {
        int nextVx = (int) Math.round(vx * factor);
        int nextVy = (int) Math.round(vy * factor);

        if (nextVx == 0) {
            nextVx = (vx >= 0) ? 1 : -1;
        }
        if (nextVy == 0) {
            nextVy = (vy >= 0) ? 1 : -1;
        }

        vx = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, nextVx));
        vy = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, nextVy));
    }

    public void start() {
        if (state == State.READY || state == State.PAUSED) {
            setState(State.RUNNING);
            timer.start();
            MusicPlayer.getInstance().playLevelMusic();
        }
    }

    public void pause() {
        if (state == State.RUNNING) {
            setState(State.PAUSED);
            MusicPlayer.getInstance().stop();
            timer.stop();
        }
    }

    public void stop() {
        timer.stop();
        MusicPlayer.getInstance().stop();
    }

    /**
     * Prepara una nueva ronda conservando el puntaje y las vidas actuales.
     */
    public void nextRound() {
        timer.stop();
        powerUpManager.clear();
        vx = INITIAL_VX;
        vy = INITIAL_VY;
        paddle.setLocation(340, 530);
        ball.setLocation(390, 500);
        setState(State.READY);
        host.repaint();
    }

    /**
     * Reinicia completamente la partida (puntaje, vidas y estado). Reservado para partida nueva.
     */
    public void reset() {
        timer.stop();
        MusicPlayer.getInstance().stop();
        setState(State.READY);
        vx = INITIAL_VX;
        vy = INITIAL_VY;
        score = 0;
        lives = LivesComponent.INITIAL_LIVES;
        scorePanel.setScore(score);
        livePanel.setLives(lives);
        powerUpManager.clear();
        paddle.setLocation(340, 530);
        ball.setLocation(390, 500);
        host.repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == State.RUNNING) {
            update();
            powerUpManager.update();
        }
        host.repaint();
    }

    private void update() {
        if (ball == null || border == null) return;

        Rectangle area = border.getInnerBounds();
        int nextX = ball.getX() + vx;
        int nextY = ball.getY() + vy;
        int size = ball.getWidth();

        // Colisión con paredes laterales
        if (nextX <= area.x) {
            nextX = area.x;
            vx = Math.abs(vx);
            SoundPlayer.getInstance().playBounce();
        } else if (nextX + size >= area.x + area.width) {
            nextX = area.x + area.width - size;
            vx = -Math.abs(vx);
            SoundPlayer.getInstance().playBounce();
        }

        // Colisión con el techo
        if (nextY <= area.y) {
            nextY = area.y;
            vy = Math.abs(vy);
            SoundPlayer.getInstance().playBounce();
        }

        // Colisión con el fondo (pierde vida)
        if (nextY + size >= area.y + area.height) {
            lives--;
            livePanel.setLives(lives);
            SoundPlayer.getInstance().playLoseBall();
            loseLife();
            return;
        }

        ball.setLocation(nextX, nextY);

        // Colisión con la raqueta
        if (vy > 0 && ball.getBounds().intersects(paddle.getBounds())) {
            SoundPlayer.getInstance().playBounce();
            int ballCenterX = ball.getX() + size / 2;
            int paddleCenterX = paddle.getX() + paddle.getWidth() / 2;
            int offset = ballCenterX - paddleCenterX;

            int speedMag = Math.max(Math.abs(INITIAL_VX), Math.min(MAX_SPEED, Math.max(Math.abs(vx), Math.abs(vy))));
            vx = offset / 5;
            if (vx == 0) {
                vx = (offset >= 0) ? speedMag : -speedMag;
            }
            vx = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, vx));
            vy = -speedMag;
            ball.setY(paddle.getY() - size);
        }

        // Colisión con bloques
        if (blocks != null) {
            outerLoop:
            for (int i = 0; i < blocks.length; i++) {
                for (int j = 0; j < blocks[i].length; j++) {
                    BlockComponent block = blocks[i][j];
                    if (block != null && !block.isDestroyed()) {
                        if (ball.getBounds().intersects(block.getBounds())) {
                            block.destroy();
                            vy = -vy;

                            score += block.getPoints();
                            scorePanel.setScore(score);

                            if (score > record) {
                                record = score;
                                recordPanel.setRecord(record);
                            }

                            SoundPlayer.getInstance().playBlock();

                            collisionSystem.notifyCollision(
                                    new CollisionEvent(CollisionType.BALL_BLOCK, ball, block)
                            );

                            finishLevelIfCompleted();
                            break outerLoop;
                        }
                    }
                }
            }
        }
    }

    private void loseLife() {
        if (lives <= 0) {
            powerUpManager.clear();
            timer.stop();
            MusicPlayer.getInstance().playGameOverMusic();
            setState(State.GAME_OVER);
        } else {
            state = State.READY;
            timer.stop();

            ball.setLocation(
                    paddle.getX() + paddle.getWidth() / 2 - ball.getWidth() / 2,
                    paddle.getY() - ball.getHeight() - 5
            );
        }
    }

    private void finishLevelIfCompleted() {
        if (blocks == null) return;

        boolean hasBlocks = false;
        boolean allDestroyed = true;

        for (BlockComponent[] column : blocks) {
            if (column == null) continue;
            for (BlockComponent block : column) {
                if (block != null) {
                    hasBlocks = true;
                    if (!block.isDestroyed()) {
                        allDestroyed = false;
                        break;
                    }
                }
            }
            if (!allDestroyed) break;
        }

        if (hasBlocks && allDestroyed) {
            powerUpManager.clear();
            timer.stop();
            setState(State.WIN);
        }
    }

    private void setState(State newState) {
        this.state = newState;
        if (stateListener != null) {
            stateListener.onStateChanged(newState);
        }
    }

    public void setStateListener(GameStateListener listener) {
        this.stateListener = listener;
    }

    @Override
    public void onCollision(CollisionEvent event) {
        // Manejo de eventos de colisión
    }
}