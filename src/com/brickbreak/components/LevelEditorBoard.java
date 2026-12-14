package com.brickbreak.components;

import com.brickbreak.enums.BlockType;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class LevelEditorBoard extends JPanel {

    public static final int COLUMNS = 15;
    public static final int ROWS = 10;

    private static final int BOARD_WIDTH = 800;
    private static final int BOARD_HEIGHT = 600;
    private static final int BORDER_OFFSET = 25;
    private static final int CELL_GAP = 2;

    private final BlockType[][] grid = new BlockType[COLUMNS][ROWS];
    private final Map<BlockType, Image> blockTextures = new EnumMap<>(BlockType.class);

    private BlockType selectedType = BlockType.CYAN;
    private Image defaultBackground;
    private Image currentBackground;

    private int hoverCol = -1;
    private int hoverRow = -1;

    private final List<Runnable> changeListeners = new ArrayList<>();
    private BiConsumer<Integer, Integer> hoverListener;

    public LevelEditorBoard() {
        Dimension dim = new Dimension(BOARD_WIDTH, BOARD_HEIGHT);
        setPreferredSize(dim);
        setMinimumSize(dim);
        setMaximumSize(dim);
        setBackground(new Color(0x141824));

        loadDefaultAssets();
        initMouseEvents();
    }

    private void loadDefaultAssets() {
        URL bgUrl = getClass().getResource("/image/panel-test.jpg");
        if (bgUrl != null) {
            defaultBackground = new ImageIcon(bgUrl).getImage();
            currentBackground = defaultBackground;
        }

        for (BlockType type : BlockType.values()) {
            URL blockUrl = getClass().getResource(type.getImagePath());
            if (blockUrl != null) {
                blockTextures.put(type, new ImageIcon(blockUrl).getImage());
            }
        }
    }

    private void initMouseEvents() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                updateHover(e.getX(), e.getY());
                applyToolAtMouse(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                updateHover(e.getX(), e.getY());
                applyToolAtMouse(e);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                updateHover(e.getX(), e.getY());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoverCol != -1 || hoverRow != -1) {
                    hoverCol = -1;
                    hoverRow = -1;
                    if (hoverListener != null) {
                        hoverListener.accept(-1, -1);
                    }
                    repaint();
                }
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    private void updateHover(int x, int y) {
        int innerW = BOARD_WIDTH - BORDER_OFFSET * 2;
        int editableH = (int) ((BOARD_HEIGHT - BORDER_OFFSET * 2) * 0.55);

        int col = -1;
        int row = -1;

        if (x >= BORDER_OFFSET && x < BORDER_OFFSET + innerW
                && y >= BORDER_OFFSET && y < BORDER_OFFSET + editableH) {
            col = (x - BORDER_OFFSET) * COLUMNS / innerW;
            row = (y - BORDER_OFFSET) * ROWS / editableH;
            col = Math.max(0, Math.min(COLUMNS - 1, col));
            row = Math.max(0, Math.min(ROWS - 1, row));
        }

        if (col != hoverCol || row != hoverRow) {
            hoverCol = col;
            hoverRow = row;
            if (hoverListener != null) {
                hoverListener.accept(hoverCol, hoverRow);
            }
            repaint();
        }
    }

    private void applyToolAtMouse(MouseEvent e) {
        if (hoverCol < 0 || hoverRow < 0) {
            return;
        }
        BlockType target = SwingUtilities.isRightMouseButton(e) ? null : selectedType;
        if (grid[hoverCol][hoverRow] != target) {
            grid[hoverCol][hoverRow] = target;
            repaint();
            notifyChangeListeners();
        }
    }

    public void setSelectedType(BlockType selectedType) {
        this.selectedType = selectedType;
    }

    public void setBackgroundImage(ImageIcon icon) {
        if (icon != null && icon.getImage() != null) {
            this.currentBackground = icon.getImage();
            repaint();
        }
    }

    public void resetBackgroundImage() {
        this.currentBackground = defaultBackground;
        repaint();
    }

    public BlockType[][] getBlocks() {
        BlockType[][] copy = new BlockType[COLUMNS][ROWS];
        for (int c = 0; c < COLUMNS; c++) {
            System.arraycopy(grid[c], 0, copy[c], 0, ROWS);
        }
        return copy;
    }

    public void setBlocks(BlockType[][] blocks) {
        clear();
        if (blocks != null) {
            for (int c = 0; c < Math.min(COLUMNS, blocks.length); c++) {
                if (blocks[c] != null) {
                    for (int r = 0; r < Math.min(ROWS, blocks[c].length); r++) {
                        grid[c][r] = blocks[c][r];
                    }
                }
            }
        }
        repaint();
        notifyChangeListeners();
    }

    public void clear() {
        for (int c = 0; c < COLUMNS; c++) {
            for (int r = 0; r < ROWS; r++) {
                grid[c][r] = null;
            }
        }
        repaint();
        notifyChangeListeners();
    }

    public int getBlockCount() {
        int count = 0;
        for (int c = 0; c < COLUMNS; c++) {
            for (int r = 0; r < ROWS; r++) {
                if (grid[c][r] != null) {
                    count++;
                }
            }
        }
        return count;
    }

    public BlockType getBlock(int column, int row) {
        if (column < 0 || column >= COLUMNS || row < 0 || row >= ROWS) {
            return null;
        }
        return grid[column][row];
    }

    public void addChangeListener(Runnable listener) {
        if (listener != null) {
            changeListeners.add(listener);
        }
    }

    public void setHoverListener(BiConsumer<Integer, Integer> hoverListener) {
        this.hoverListener = hoverListener;
    }

    private void notifyChangeListeners() {
        for (Runnable listener : changeListeners) {
            listener.run();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // Fondo del tablero
        if (currentBackground != null) {
            g2.drawImage(currentBackground, 0, 0, getWidth(), getHeight(), this);
        } else {
            g2.setColor(new Color(0x141824));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        // Marco exterior estilo juego (25px)
        g2.setColor(new Color(0x3B4254));
        g2.fillRect(0, 0, getWidth(), BORDER_OFFSET);
        g2.fillRect(0, 0, BORDER_OFFSET, getHeight());
        g2.fillRect(getWidth() - BORDER_OFFSET, 0, BORDER_OFFSET, getHeight());

        int innerW = BOARD_WIDTH - BORDER_OFFSET * 2;
        int editableH = (int) ((BOARD_HEIGHT - BORDER_OFFSET * 2) * 0.55);

        double cellW = (double) innerW / COLUMNS;
        double cellH = (double) editableH / ROWS;

        for (int c = 0; c < COLUMNS; c++) {
            for (int r = 0; r < ROWS; r++) {
                int x = BORDER_OFFSET + (int) Math.round(c * cellW);
                int y = BORDER_OFFSET + (int) Math.round(r * cellH);
                int w = (int) Math.round((c + 1) * cellW) - (int) Math.round(c * cellW);
                int h = (int) Math.round((r + 1) * cellH) - (int) Math.round(r * cellH);

                BlockType type = grid[c][r];
                if (type != null) {
                    Image tex = blockTextures.get(type);
                    if (tex != null) {
                        g2.drawImage(tex, x + 1, y + 1, w - CELL_GAP, h - CELL_GAP, this);
                    } else {
                        g2.setColor(type.getColor());
                        g2.fillRoundRect(x + 1, y + 1, w - CELL_GAP, h - CELL_GAP, 6, 6);
                    }
                } else {
                    g2.setColor(new Color(255, 255, 255, 22));
                    g2.drawRect(x, y, w, h);
                }

                if (c == hoverCol && r == hoverRow) {
                    g2.setColor(new Color(255, 209, 102, 90));
                    g2.fillRect(x, y, w, h);
                    g2.setColor(new Color(0xFFD166));
                    g2.drawRect(x, y, w - 1, h - 1);
                }
            }
        }

        g2.dispose();
    }
}