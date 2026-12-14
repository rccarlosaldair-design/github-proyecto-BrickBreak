package components;

import javax.swing.*;
import java.awt.*;

public class RecordPanel extends PanelComponent {
    private static final String NAME = "record";
    private static final String PATH = "/image/record.png";
    private static final Dimension SIZE = new Dimension(268, 47);
    private static final Rectangle RECORD_BOUNDS = new Rectangle(134, 11, 117, 25);

    private NumberComponent recordDisplay;

    public RecordPanel() {
        super(NAME, PATH, SIZE);
        setLayout(null);

        recordDisplay = new NumberComponent(6, 0);
        recordDisplay.setBounds(RECORD_BOUNDS);
        add(recordDisplay);
    }

    public void setRecord(int record) {
        recordDisplay.setValue(record);
    }

    public int getRecord() {
        return recordDisplay.getValue();
    }
}