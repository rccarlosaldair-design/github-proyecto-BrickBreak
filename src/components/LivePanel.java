package components;

import javax.swing.*;
import java.awt.*;

public class LivePanel extends PanelComponent {
    private static final String NAME = "live";
    private static final String PATH = "/image/live.png";
    private static final Dimension SIZE = new Dimension(201, 133);
    private static final Rectangle LIVES_BOUNDS = new Rectangle(16, 62, 168, 58);

    private LivesComponent livesDisplay;

    public LivePanel() {
        super(NAME, PATH, SIZE);
        setLayout(null);

        livesDisplay = new LivesComponent(LivesComponent.INITIAL_LIVES);
        livesDisplay.setBounds(LIVES_BOUNDS);
        add(livesDisplay);
    }

    public void setLives(int lives) {
        livesDisplay.setLives(lives);
    }

    public int getLives() {
        return livesDisplay.getLives();
    }

    public void loseLife() {
        livesDisplay.loseLife();
    }

    public void addLife() {
        livesDisplay.addLife();
    }

    public void resetLives() {
        livesDisplay.reset();
    }
}