package com.brickbreak.app;

import com.brickbreak.components.GameButton;
import com.brickbreak.components.LevelManager;
import com.brickbreak.config.HibernateUtil;
import com.brickbreak.dao.LevelDAO;
import com.brickbreak.dao.ScoreDAO;
import com.brickbreak.entity.Level;
import com.brickbreak.entity.Score;
import com.brickbreak.service.LevelService;
import com.brickbreak.service.ScoreService;
import jakarta.persistence.EntityManagerFactory;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class LevelAdminPanel extends JFrame {

    private final LevelService levelService;
    private final ScoreService scoreService;

    private LevelTableModel levelTableModel;
    private JTable levelTable;

    private ScoreTableModel scoreTableModel;
    private JTable scoreTable;

    private int hoveredRow = -1;
    private int hoveredCol = -1;

    public LevelAdminPanel() {
        // 1. Inicializar servicios (DAO inyectados por constructor)
        EntityManagerFactory factory = HibernateUtil.getEntityManagerFactory();
        this.levelService = new LevelService(new LevelDAO(factory));
        this.scoreService = new ScoreService(new ScoreDAO(factory));

        // 2. Configurar ventana
        setTitle("BrickBreak — Administración");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        // 3. Crear JTabbedPane y agregar pestañas
        JTabbedPane tabbedPane = new JTabbedPane();

        // 3a. Pestaña "Niveles"
        tabbedPane.addTab("Niveles", createLevelsTab(factory));

        // 3b. Pestaña "Puntuaciones"
        tabbedPane.addTab("Puntuaciones", createScoresTab());

        // 4. Establecer contenido
        setContentPane(tabbedPane);
    }

    // ───────────────────────────── PESTAÑA NIVELES ─────────────────────────

    private JPanel createLevelsTab(EntityManagerFactory factory) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // A. Modelo y tabla
        levelTableModel = new LevelTableModel();
        levelTable = new JTable(levelTableModel);
        levelTable.setRowHeight(44);
        levelTable.setFillsViewportHeight(true);

        // Proporciones de columnas
        levelTable.getColumnModel().getColumn(0).setPreferredWidth(60);   // ID
        levelTable.getColumnModel().getColumn(0).setMaxWidth(80);
        levelTable.getColumnModel().getColumn(1).setPreferredWidth(110);  // Vista Previa
        levelTable.getColumnModel().getColumn(1).setMaxWidth(130);
        levelTable.getColumnModel().getColumn(2).setPreferredWidth(150);  // Esquema
        levelTable.getColumnModel().getColumn(3).setPreferredWidth(260);  // Audio
        levelTable.getColumnModel().getColumn(4).setPreferredWidth(110);  // Editar
        levelTable.getColumnModel().getColumn(4).setMaxWidth(130);
        levelTable.getColumnModel().getColumn(5).setPreferredWidth(110);  // Eliminar
        levelTable.getColumnModel().getColumn(5).setMaxWidth(130);

        // B. Configurar renderizadores
        ActionButtonRenderer actionRenderer = new ActionButtonRenderer();
        levelTable.setDefaultRenderer(ActionButtonRenderer.class, actionRenderer);
        levelTable.setDefaultRenderer(ThumbnailRenderer.class, new ThumbnailRenderer());

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        levelTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        levelTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer paddedTextRenderer = createPaddedLeftRenderer();
        levelTable.getColumnModel().getColumn(3).setCellRenderer(paddedTextRenderer);

        // Eventos de ratón para hover y acciones en columnas Vista Previa (1), Editar (4) y Eliminar (5)
        MouseAdapter tableMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = levelTable.rowAtPoint(e.getPoint());
                int col = levelTable.columnAtPoint(e.getPoint());

                if (row != hoveredRow || col != hoveredCol) {
                    hoveredRow = row;
                    hoveredCol = col;
                    levelTable.repaint();
                }

                if (row >= 0 && (col == 1 || col == 4 || col == 5)) {
                    levelTable.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    levelTable.setCursor(Cursor.getDefaultCursor());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoveredRow = -1;
                hoveredCol = -1;
                levelTable.setCursor(Cursor.getDefaultCursor());
                levelTable.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int row = levelTable.rowAtPoint(e.getPoint());
                int col = levelTable.columnAtPoint(e.getPoint());
                if (row < 0) {
                    return;
                }

                Level selected = levelTableModel.getLevelAt(row);
                if (col == 1) {
                    showImagePreview(row);
                } else if (col == 4) {
                    editLevel(selected.getId());
                } else if (col == 5) {
                    deleteLevel(selected.getId());
                }
            }
        };

        levelTable.addMouseListener(tableMouseAdapter);
        levelTable.addMouseMotionListener(tableMouseAdapter);

        // C. Botón "Agregar Nivel" con listener
        GameButton btnAdd = new GameButton("Agregar Nivel");
        btnAdd.fitToText();
        btnAdd.addActionListener(e -> createLevel());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottomPanel.add(btnAdd);

        // D. Armado del panel
        panel.add(new JScrollPane(levelTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        // E. Refresco inicial
        refreshLevelTable();

        return panel;
    }

    private void createLevel() {
        List<Level> currentLevels = levelService.getAllLevels();
        int nextId = currentLevels.stream()
                .mapToInt(l -> (int) l.getId())
                .max()
                .orElse(0) + 1;

        LevelManager editor = new LevelManager(nextId);
        editor.setOnSave(() -> {
            try {
                String bgImage = editor.getBackgroundImage();
                if (bgImage == null || bgImage.isBlank()) {
                    bgImage = "/image/panel-test.jpg";
                }

                String bgAudio = editor.getBackgroundAudio();
                if (bgAudio == null || bgAudio.isBlank()) {
                    bgAudio = "Sin música";
                }

                Level newLevel = new Level(editor.getBlockSchema(), bgImage, bgAudio);
                levelService.createLevel(newLevel);
                refreshLevelTable();

                JOptionPane.showMessageDialog(
                        editor,
                        "Nivel " + nextId + " guardado correctamente.",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE
                );

                Window win = SwingUtilities.getWindowAncestor(editor);
                if (win != null) {
                    win.dispose();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        editor,
                        "Error al crear el nivel: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        openEditor(editor, "BrickBreak — Crear Nivel " + nextId);
    }

    private void editLevel(long levelId) {
        try {
            Level existing = levelService.getLevelById(levelId);
            LevelManager editor = new LevelManager((int) existing.getId());
            editor.loadBlockSchema(existing.getBlockSchema());

            if (existing.getBackgroundImage() != null && !existing.getBackgroundImage().isBlank()) {
                editor.setBackgroundImage(existing.getBackgroundImage());
            }
            if (existing.getBackgroundAudio() != null && !existing.getBackgroundAudio().isBlank()) {
                editor.setBackgroundAudio(existing.getBackgroundAudio());
            }

            editor.setOnSave(() -> {
                try {
                    String bgImage = editor.getBackgroundImage();
                    if (bgImage == null || bgImage.isBlank()) {
                        bgImage = "/image/panel-test.jpg";
                    }

                    String bgAudio = editor.getBackgroundAudio();
                    if (bgAudio == null || bgAudio.isBlank()) {
                        bgAudio = "Sin música";
                    }

                    existing.setBlockSchema(editor.getBlockSchema());
                    existing.setBackgroundImage(bgImage);
                    existing.setBackgroundAudio(bgAudio);

                    levelService.updateLevel(existing);
                    refreshLevelTable();

                    JOptionPane.showMessageDialog(
                            editor,
                            "Nivel " + existing.getId() + " actualizado correctamente.",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    Window win = SwingUtilities.getWindowAncestor(editor);
                    if (win != null) {
                        win.dispose();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            editor,
                            "Error al actualizar el nivel: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            });

            openEditor(editor, "BrickBreak — Editar Nivel " + existing.getId());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar el nivel: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteLevel(long levelId) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de que desea eliminar el Nivel " + levelId + "?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            levelService.deleteLevel(levelId);
            refreshLevelTable();
            JOptionPane.showMessageDialog(
                    this,
                    "Nivel eliminado correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void refreshLevelTable() {
        try {
            List<Level> levels = levelService.getAllLevels();
            levelTableModel.setLevels(levels);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar niveles: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void showImagePreview(int row) {
        Level level = levelTableModel.getLevelAt(row);
        Image img = loadLevelImage(level.getBackgroundImage());

        if (img == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se encontró una vista previa disponible para este nivel.",
                    "Vista Previa — Nivel " + level.getId(),
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Image scaled = img.getScaledInstance(640, 480, Image.SCALE_SMOOTH);
        JLabel previewLabel = new JLabel(new ImageIcon(scaled));
        JOptionPane.showMessageDialog(
                this,
                previewLabel,
                "Vista Previa — Nivel " + level.getId(),
                JOptionPane.PLAIN_MESSAGE
        );
    }

    private void openEditor(LevelManager editor, String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(editor);
        frame.pack();
        frame.setLocationRelativeTo(this);
        frame.setVisible(true);
    }

    // ───────────────────────────── PESTAÑA PUNTUACIONES ────────────────────

    private JPanel createScoresTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        scoreTableModel = new ScoreTableModel();
        scoreTable = new JTable(scoreTableModel);
        scoreTable.setRowHeight(34);
        scoreTable.setFillsViewportHeight(true);

        // 1. Proporciones de ancho de columnas
        scoreTable.getColumnModel().getColumn(0).setPreferredWidth(70);   // ID
        scoreTable.getColumnModel().getColumn(0).setMaxWidth(90);
        scoreTable.getColumnModel().getColumn(1).setPreferredWidth(380);  // Jugador
        scoreTable.getColumnModel().getColumn(2).setPreferredWidth(180);  // Puntuación
        scoreTable.getColumnModel().getColumn(3).setPreferredWidth(180);  // Fecha

        // 2. Centrar ID, Puntuación y Fecha
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        scoreTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        scoreTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        scoreTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // 3. Margen interior en la columna Jugador
        scoreTable.getColumnModel().getColumn(1).setCellRenderer(createPaddedLeftRenderer());

        // 4. Botones ajustados a su texto
        GameButton btnRefresh = new GameButton("Actualizar");
        btnRefresh.fitToText();
        btnRefresh.addActionListener(e -> refreshScoreTable());

        GameButton btnTruncate = new GameButton("Vaciar Puntuaciones");
        btnTruncate.fitToText();
        btnTruncate.setButtonColors(new Color(0x8B2635), new Color(0xB23346));
        btnTruncate.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro de que desea vaciar la tabla de puntuaciones?\nEsta acción no se puede deshacer.",
                    "Vaciar Puntuaciones",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    scoreService.truncateScores();
                    refreshScoreTable();
                    JOptionPane.showMessageDialog(
                            this,
                            "La tabla de puntuaciones ha sido vaciada.",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Error: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnTruncate);

        panel.add(new JScrollPane(scoreTable), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        refreshScoreTable();

        return panel;
    }

    private void refreshScoreTable() {
        try {
            List<Score> scores = scoreService.getAllScores();
            scoreTableModel.setScores(scores);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al cargar puntuaciones: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static DefaultTableCellRenderer createPaddedLeftRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
    }

    // ───────────────────────────── UTILIDADES DE IMAGEN ────────────────────

    private static Image loadLevelImage(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        try {
            if (path.startsWith("/")) {
                URL url = LevelAdminPanel.class.getResource(path);
                return url != null ? new ImageIcon(url).getImage() : null;
            }
            File file = new File(path);
            if (file.exists()) {
                return ImageIO.read(file);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    // ───────────────────────────── TABLE MODELS ────────────────────────────

    private static class LevelTableModel extends AbstractTableModel {

        private static final String[] COLUMN_NAMES = {
                "ID", "Vista Previa", "Esquema", "Audio", "Editar", "Eliminar"
        };

        private final List<Level> levels = new ArrayList<>();

        public void setLevels(List<Level> newLevels) {
            levels.clear();
            if (newLevels != null) {
                levels.addAll(newLevels);
            }
            fireTableDataChanged();
        }

        public Level getLevelAt(int row) {
            return levels.get(row);
        }

        @Override
        public int getRowCount() {
            return levels.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMN_NAMES.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMN_NAMES[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return switch (columnIndex) {
                case 0 -> Long.class;
                case 1 -> ThumbnailRenderer.class;
                case 2, 3 -> String.class;
                case 4, 5 -> ActionButtonRenderer.class;
                default -> Object.class;
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            Level level = levels.get(row);
            return switch (column) {
                case 0 -> level.getId();
                case 1 -> {
                    Image img = loadLevelImage(level.getBackgroundImage());
                    yield img != null
                            ? new ImageIcon(img.getScaledInstance(64, 36, Image.SCALE_SMOOTH))
                            : null;
                }
                case 2 -> countBlocks(level.getBlockSchema()) + " bloques";
                case 3 -> formatAudioName(level.getBackgroundAudio());
                case 4 -> "Editar";
                case 5 -> "Eliminar";
                default -> null;
            };
        }

        private static int countBlocks(String schema) {
            if (schema == null || schema.isBlank()) {
                return 0;
            }
            int count = 0;
            int idx = 0;
            while ((idx = schema.indexOf("\"type\"", idx)) != -1) {
                count++;
                idx += 6;
            }
            return count;
        }

        private static String formatAudioName(String audio) {
            if (audio == null || audio.isBlank() || "Sin música".equalsIgnoreCase(audio)) {
                return "Sin música";
            }
            return new File(audio).getName();
        }
    }

    private static class ScoreTableModel extends AbstractTableModel {

        private static final String[] COLUMN_NAMES = {"ID", "Jugador", "Puntuación", "Fecha"};
        private final List<Score> scores = new ArrayList<>();

        @Override
        public int getRowCount() {
            return scores.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMN_NAMES.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMN_NAMES[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            return switch (columnIndex) {
                case 0 -> Long.class;
                case 1 -> String.class;
                case 2 -> Integer.class;
                case 3 -> String.class;
                default -> Object.class;
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            Score score = scores.get(row);
            return switch (column) {
                case 0 -> score.getId();
                case 1 -> score.getPlayerName();
                case 2 -> score.getScore();
                case 3 -> score.getFecha();
                default -> null;
            };
        }

        public void setScores(List<Score> newScores) {
            scores.clear();
            if (newScores != null) {
                scores.addAll(newScores);
            }
            fireTableDataChanged();
        }
    }

    // ───────────────────────────── RENDERIZADORES ──────────────────────────

    private class ActionButtonRenderer extends GameButton implements TableCellRenderer {

        public ActionButtonRenderer() {
            super("", 95, 32);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String text = value != null ? value.toString() : "";
            setText(text);

            if ("Eliminar".equals(text)) {
                setButtonColors(new Color(0x8B2635), new Color(0xB23346));
            } else {
                setButtonColors(new Color(0x2B3A67), new Color(0x3D5A99));
            }

            setHovered(row == hoveredRow && column == hoveredCol);
            return this;
        }
    }

    private static class ThumbnailRenderer implements TableCellRenderer {

        private final JLabel label = new JLabel();

        public ThumbnailRenderer() {
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setVerticalAlignment(SwingConstants.CENTER);
            label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            label.setOpaque(true);
            label.setBackground(new Color(245, 245, 245));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            if (value instanceof ImageIcon icon) {
                label.setIcon(icon);
                label.setText(null);
            } else {
                label.setIcon(null);
                label.setText("Sin imagen");
            }

            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
            } else {
                label.setBackground(new Color(245, 245, 245));
            }

            return label;
        }
    }

    // ───────────────────────────── MAIN DE PRUEBA ──────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LevelAdminPanel adminPanel = new LevelAdminPanel();
            adminPanel.setVisible(true);
        });
    }
}