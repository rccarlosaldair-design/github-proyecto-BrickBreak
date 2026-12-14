package com.brickbreak.components;

import com.brickbreak.enums.BlockType;
import com.example.theme.components.MaterialPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.net.URL;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class BlockPalette extends MaterialPanel {

    private BlockType selectedType = BlockType.CYAN;
    private final List<Consumer<BlockType>> listeners = new ArrayList<>();
    private final Map<BlockType, JButton> typeButtons = new EnumMap<>(BlockType.class);
    private JButton eraserButton;

    public BlockPalette() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(190, 600));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel header = new JLabel("Bloques", SwingConstants.CENTER);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setAlignmentX(CENTER_ALIGNMENT);
        add(header);
        add(Box.createRigidArea(new Dimension(0, 10)));

        for (BlockType type : BlockType.values()) {
            JButton btn = createBlockButton(type);
            typeButtons.put(type, btn);
            add(btn);
            add(Box.createRigidArea(new Dimension(0, 6)));
        }

        add(Box.createRigidArea(new Dimension(0, 8)));
        eraserButton = createEraserButton();
        add(eraserButton);
        add(Box.createVerticalGlue());

        refreshSelectionBorders();
    }

    private JButton createBlockButton(BlockType type) {
        Image texture = loadTexture(type.getImagePath());

        JButton btn = new JButton(prettyName(type) + " (" + type.getPoints() + ")") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x1C2130));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                int swatchW = 36;
                int swatchH = 18;
                int sx = 8;
                int sy = (getHeight() - swatchH) / 2;

                if (texture != null) {
                    g2.drawImage(texture, sx, sy, swatchW, swatchH, this);
                } else {
                    g2.setColor(type.getColor());
                    g2.fillRoundRect(sx, sy, swatchW, swatchH, 4, 4);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 50, 0, 8));
        btn.setMaximumSize(new Dimension(175, 36));
        btn.setPreferredSize(new Dimension(175, 36));
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> selectType(type));
        return btn;
    }

    private JButton createEraserButton() {
        JButton btn = new JButton("Borrador") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0x3A1E24));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setMaximumSize(new Dimension(175, 36));
        btn.setPreferredSize(new Dimension(175, 36));
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setForeground(new Color(0xFF9AA2));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> selectType(null));
        return btn;
    }

    private void selectType(BlockType type) {
        this.selectedType = type;
        refreshSelectionBorders();
        for (Consumer<BlockType> listener : listeners) {
            listener.accept(selectedType);
        }
    }

    private void refreshSelectionBorders() {
        for (Map.Entry<BlockType, JButton> entry : typeButtons.entrySet()) {
            boolean isSelected = entry.getKey() == selectedType;
            entry.getValue().setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(isSelected ? new Color(0xFFD166) : new Color(0x384159), isSelected ? 2 : 1),
                    BorderFactory.createEmptyBorder(0, 48, 0, 6)
            ));
        }
        boolean eraserSelected = selectedType == null;
        eraserButton.setBorder(BorderFactory.createLineBorder(
                eraserSelected ? new Color(0xFFD166) : new Color(0x6E3540),
                eraserSelected ? 2 : 1
        ));
    }

    public BlockType getSelectedType() {
        return selectedType;
    }

    public void addSelectionListener(Consumer<BlockType> listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    private static Image loadTexture(String path) {
        URL url = BlockPalette.class.getResource(path);
        return url != null ? new ImageIcon(url).getImage() : null;
    }

    private static String prettyName(BlockType type) {
        String lower = type.name().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}