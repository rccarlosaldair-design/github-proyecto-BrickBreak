package com.example.theme.components;

import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Font;

public class MaterialLabel extends JLabel {

    public MaterialLabel(String text) {
        super(text);
        setForeground(new Color(0xE6E9F0));
        setFont(new Font("SansSerif", Font.PLAIN, 13));
    }
}