package com.brickbreak.components;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameButton extends JButton {

    private boolean hovered = false;
    private int fixedWidth;
    private int fixedHeight;

    private Color baseColor = new Color(0x2B3A67);
    private Color hoverColor = new Color(0x3D5A99);
    private Color disabledColor = new Color(0x4A4E59);

    public GameButton(String text) {
        this(text, 140, 38);
    }

    public GameButton(String text, int width, int height) {
        super(text);
        this.fixedWidth = width;
        this.fixedHeight = height;

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("SansSerif", Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (width > 0 && height > 0) {
            Dimension dim = new Dimension(width, height);
            setPreferredSize(dim);
            setMinimumSize(dim);
        }

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void fitToText() {
        FontMetrics fm = getFontMetrics(getFont());
        int textWidth = fm.stringWidth(getText() != null ? getText() : "");
        int w = Math.max(90, textWidth + 32);
        int h = fixedHeight > 0 ? fixedHeight : 38;
        Dimension dim = new Dimension(w, h);
        setPreferredSize(dim);
        setMinimumSize(dim);
        revalidate();
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }

    public void setButtonColors(Color base, Color hover) {
        this.baseColor = base;
        this.hoverColor = hover;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color fill = !isEnabled()
                ? disabledColor
                : (hovered ? hoverColor : baseColor);

        g2.setColor(fill);
        g2.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);

        g2.setColor(new Color(255, 255, 255, 70));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);

        g2.dispose();
        super.paintComponent(g);
    }
}