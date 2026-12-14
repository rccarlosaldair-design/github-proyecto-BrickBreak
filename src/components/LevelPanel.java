package components;

import util.ImageCache;
import javax.swing.*;
import java.awt.*;

public class LevelPanel extends PanelComponent {
    private static final String NAME = "level";
    private static final String PATH = "/image/level.png";
    private static final Dimension SIZE = new Dimension(145, 132);
    private static final Rectangle LEVEL_BOUNDS = new Rectangle(16, 62, 113, 55);

    private NumberComponent levelDisplay;

    public LevelPanel() {
        super(NAME, PATH, SIZE);
        setLayout(null);

        levelDisplay = new NumberComponent(2, 1);
        levelDisplay.setBounds(LEVEL_BOUNDS);
        add(levelDisplay);
    }

    public void setLevel(int level) {
        levelDisplay.setValue(level);
    }

    public int getLevel() {
        return levelDisplay.getValue();
    }
}