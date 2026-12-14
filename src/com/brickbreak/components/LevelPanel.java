package com.brickbreak.components;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class LevelPanel extends JPanel {

    private int level = 1;
    private final JLabel lblTitle;
    private final JLabel lblNumber;

    public LevelPanel() {
        this(1.0);
    }

    public LevelPanel(double scale) {
        int w = (int) Math.round(130 * scale);
        int h = (int) Math.round(56 * scale);
        Dimension size = new Dimension(Math.max(85, w), Math.max(40, h));

        setPreferredSize(size);
        setMinimumSize(size);
        setLayout(new BorderLayout());
        setBackground(new Color(0x1B2030));
        setBorder(BorderFactory.createLineBorder(new Color(0x4E6E9E), 1));

        lblTitle = new JLabel("NIVEL", SwingConstants.CENTER);
        lblTitle.setForeground(new Color(0x9FB3D1));
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, Math.max(9, (int) (11 * scale))));

        lblNumber = new JLabel("01", SwingConstants.CENTER);
        lblNumber.setForeground(new Color(0xFFD166));
        lblNumber.setFont(new Font("SansSerif", Font.BOLD, Math.max(14, (int) (20 * scale))));

        add(lblTitle, BorderLayout.NORTH);
        add(lblNumber, BorderLayout.CENTER);
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
        lblNumber.setText(String.format("%02d", this.level));
    }

    public int getLevel() {
        return level;
    }
}