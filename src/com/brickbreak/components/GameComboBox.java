package com.brickbreak.components;

import javax.swing.JComboBox;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class GameComboBox<E> extends JComboBox<E> {

    public static final int DEFAULT_HEIGHT = 36;

    public GameComboBox(E[] items) {
        super(items);
        setFont(new Font("SansSerif", Font.PLAIN, 13));
        setBackground(new Color(0x23293A));
        setForeground(Color.WHITE);
    }

    public void setFieldSize(int width, int height) {
        Dimension dim = new Dimension(width, height);
        setPreferredSize(dim);
        setMinimumSize(dim);
        setMaximumSize(dim);
    }
}