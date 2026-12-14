package com.brickbreak.enums;

import java.awt.Color;

public enum BlockType {
    CYAN(100, 1, "block-cyan", "/image/block-cyan.png", new Color(0x00BCD4)),
    BLUE(100, 1, "block-blue", "/image/block-blue.png", new Color(0x2196F3)),
    MAGENTA(150, 1, "block-magenta", "/image/block-magenta.png", new Color(0xE91E63)),
    GREEN(120, 1, "block-green", "/image/block-green.png", new Color(0x4CAF50)),
    ORANGE(150, 1, "block-orange", "/image/block-orange.png", new Color(0xFF9800)),
    YELLOW(100, 1, "block-yellow", "/image/block-yellow.png", new Color(0xFFEB3B));

    private final int points;
    private final int durability;
    private final String imageName;
    private final String imagePath;
    private final Color color;

    BlockType(int points, int durability, String imageName, String imagePath, Color color) {
        this.points = points;
        this.durability = durability;
        this.imageName = imageName;
        this.imagePath = imagePath;
        this.color = color;
    }

    public int getPoints() {
        return points;
    }

    public int getDurability() {
        return durability;
    }

    public String getImageName() {
        return imageName;
    }

    public String getImagePath() {
        return imagePath;
    }

    public Color getColor() {
        return color;
    }
}