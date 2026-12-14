package components;

import javax.swing.*;
import java.awt.*;

public class ScorePanel extends PanelComponent {
    private static final String NAME = "score";
    private static final String PATH = "/image/score.png";
    private static final Dimension SIZE = new Dimension(268, 135);
    private static final Rectangle SCORE_BOUNDS = new Rectangle(18, 62, 232, 60);

    private NumberComponent scoreDisplay;

    public ScorePanel() {
        super(NAME, PATH, SIZE);
        setLayout(null);

        scoreDisplay = new NumberComponent(6, 0);
        scoreDisplay.setBounds(SCORE_BOUNDS);
        add(scoreDisplay);
    }

    public void setScore(int score) {
        scoreDisplay.setValue(score);
    }

    public int getScore() {
        return scoreDisplay.getValue();
    }
}