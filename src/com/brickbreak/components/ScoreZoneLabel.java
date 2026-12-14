package com.brickbreak.components;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;

public class ScoreZoneLabel extends JLabel {

    public ScoreZoneLabel(String text) {
        super(text);
        setForeground(new Color(0xD8E1F0));
        setFont(new Font("SansSerif", Font.BOLD, 13));
    }
}