package com.brickbreak.components;

import com.brickbreak.enums.BlockType;
import com.example.theme.components.MaterialLabel;
import com.example.theme.components.MaterialPanel;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;

/**
 * Panel de edición de niveles de BrickBreak.
 * El editor reutiliza los componentes visuales del HUD y del juego:
 * {@link GameLabel} dibuja el título con el motivo de un botón en reposo,
 * {@link LevelPanel} muestra el número del nivel, {@link LevelEditorBoard} es
 * una réplica del área de juego real (fondo, borde y bloques),
 * {@link BlockPalette} muestra las texturas de los {@link BlockType}, y los
 * botones de acción son {@link GameButton}.
 */
public class LevelManager extends MaterialPanel {

    public static final int MAX_COLS = LevelEditorBoard.COLUMNS;
    public static final int MAX_ROWS = LevelEditorBoard.ROWS;

    private static final int PREFERRED_WIDTH = 1080;
    private static final int MINIMUM_WIDTH = 1000;

    // Colores de alto contraste para fondo claro
    private static final Color TEXT_PRIMARY_DARK = new Color(0x0F172A);
    private static final Color TEXT_SECONDARY_DARK = new Color(0x1E293B);
    private static final Color TEXT_STATUS_DARK = new Color(0x111827);

    private static final String[] AUDIO_LABELS = {
            "Sin música",
            "Pista 1 · game-1",
            "Pista 2 · game-2",
            "Pista 3 · game-3",
            "Pista 4 · game-4",
            "Pista 5 · game-5"
    };

    private static final String[] AUDIO_PATHS = {
            null,
            "/sounds/game-1.mp3",
            "/sounds/game-2.mp3",
            "/sounds/game-3.mp3",
            "/sounds/game-4.mp3",
            "/sounds/game-5.mp3"
    };

    private static final String DEFAULT_IMAGE_NAME = "panel-test.jpg";
    private static final double LEVEL_PANEL_SCALE = 0.75;

    private final int level;
    private final LevelEditorBoard board;
    private final BlockPalette palette;

    private MaterialPanel topPanel;
    private LevelPanel levelPanel;
    private ScoreZoneLabel lblImageName;
    private GameButton btnSelectImage;
    private GameButton btnSave;
    private GameButton btnCancel;
    private GameComboBox<String> comboAudio;
    private MaterialLabel lblStatus;

    private String backgroundImage;
    private String backgroundAudio;

    private int hoverColumn = -1;
    private int hoverRow = -1;

    private Runnable onSave;

    public void setOnSave(Runnable onSave) {
        this.onSave = onSave;
    }

    public LevelManager() {
        this(1);
    }

    public LevelManager(int level) {
        this.level = Math.max(1, level);

        setLayout(new BorderLayout(12, 8));
        setOpaque(false);

        board = new LevelEditorBoard();
        palette = new BlockPalette();
        applyPaletteContrast();

        initUI();
        setupListeners();

        board.setSelectedType(palette.getSelectedType());
        updateStatus();
        applyPreferredSize();
    }

    /**
     * Ajusta el encabezado "Bloques" de la paleta para que tenga alto contraste
     * sobre el fondo claro de la ventana.
     */
    private void applyPaletteContrast() {
        for (Component comp : palette.getComponents()) {
            if (comp instanceof JLabel label) {
                label.setForeground(TEXT_PRIMARY_DARK);
            }
        }
    }

    public int getLevel() {
        return level;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;

        if (backgroundImage == null || backgroundImage.isBlank() || "null".equalsIgnoreCase(backgroundImage)) {
            this.backgroundImage = null;
            board.resetBackgroundImage();
            if (lblImageName != null) {
                lblImageName.setText(DEFAULT_IMAGE_NAME);
                lblImageName.setForeground(TEXT_SECONDARY_DARK);
                lblImageName.setToolTipText(null);
            }
            return;
        }

        ImageIcon icon = null;
        if (backgroundImage.startsWith("/")) {
            URL url = getClass().getResource(backgroundImage);
            if (url != null) {
                icon = new ImageIcon(url);
            }
        } else {
            try {
                icon = loadImage(new File(backgroundImage));
            } catch (IOException ignored) {
                icon = null;
            }
        }

        if (icon != null) {
            board.setBackgroundImage(icon);
        }

        if (lblImageName != null) {
            lblImageName.setText(new File(backgroundImage).getName());
            lblImageName.setForeground(TEXT_SECONDARY_DARK);
            lblImageName.setToolTipText(backgroundImage);
        }
    }

    public String getBackgroundAudio() {
        return backgroundAudio;
    }

    public void setBackgroundAudio(String backgroundAudio) {
        if ("null".equalsIgnoreCase(backgroundAudio) || "Sin música".equalsIgnoreCase(backgroundAudio)) {
            this.backgroundAudio = null;
        } else {
            this.backgroundAudio = backgroundAudio;
        }

        if (comboAudio == null) {
            return;
        }

        int index = 0;
        for (int i = 1; i < AUDIO_PATHS.length; i++) {
            if (AUDIO_PATHS[i].equals(this.backgroundAudio)) {
                index = i;
                break;
            }
        }

        if (comboAudio.getSelectedIndex() != index) {
            comboAudio.setSelectedIndex(index);
        }
    }

    public String getBlockSchema() {
        return buildJson();
    }

    public BlockType[][] getBlocks() {
        return board.getBlocks();
    }

    public void loadBlockSchema(String json) {
        if (json == null || json.isBlank()) {
            board.clear();
            return;
        }

        BlockType[][] grid = parseGrid(json);
        board.setBlocks(grid);

        String image = extractString(json, "backgroundImage");
        setBackgroundImage(image);

        String audio = extractString(json, "backgroundAudio");
        setBackgroundAudio(audio);
    }

    private static String extractString(String json, String key) {
        String pattern = "\"" + key + "\"";
        int index = json.indexOf(pattern);
        if (index < 0) {
            return null;
        }
        int colon = json.indexOf(':', index);
        if (colon < 0) {
            return null;
        }
        String afterColon = json.substring(colon + 1).trim();
        if (afterColon.startsWith("null")) {
            return null;
        }
        int start = json.indexOf('"', colon + 1);
        if (start < 0) {
            return null;
        }
        int end = json.indexOf('"', start + 1);
        if (end < 0) {
            return null;
        }
        return json.substring(start + 1, end);
    }

    private static BlockType[][] parseGrid(String json) {
        BlockType[][] grid = new BlockType[MAX_COLS][MAX_ROWS];

        int gridStart = json.indexOf("\"grid\"");
        if (gridStart < 0) {
            return grid;
        }
        int arrayStart = json.indexOf('[', gridStart);
        if (arrayStart < 0) {
            return grid;
        }

        int row = 0;
        int searchFrom = arrayStart + 1;
        while (row < MAX_ROWS) {
            int rowStart = json.indexOf('[', searchFrom);
            if (rowStart < 0) {
                break;
            }
            int rowEnd = json.indexOf(']', rowStart);
            if (rowEnd < 0) {
                break;
            }
            String rowContent = json.substring(rowStart + 1, rowEnd);

            String[] cells = rowContent.split(",", -1);
            for (int column = 0; column < Math.min(cells.length, MAX_COLS); column++) {
                String cell = cells[column].trim();
                if (cell.isEmpty() || cell.equals("null")) {
                    grid[column][row] = null;
                    continue;
                }

                int typeStart = cell.indexOf("\"type\"");
                if (typeStart < 0) {
                    grid[column][row] = null;
                    continue;
                }
                int valueStart = cell.indexOf('"', typeStart + 7);
                if (valueStart < 0) {
                    grid[column][row] = null;
                    continue;
                }
                int valueEnd = cell.indexOf('"', valueStart + 1);
                if (valueEnd < 0) {
                    grid[column][row] = null;
                    continue;
                }
                String typeName = cell.substring(valueStart + 1, valueEnd).toUpperCase();
                try {
                    grid[column][row] = BlockType.valueOf(typeName);
                } catch (IllegalArgumentException ignored) {
                    grid[column][row] = null;
                }
            }

            searchFrom = rowEnd + 1;
            row++;
        }

        return grid;
    }

    private void initUI() {
        topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        MaterialPanel boardHolder = new MaterialPanel();
        boardHolder.setLayout(new GridBagLayout());
        boardHolder.setOpaque(false);
        boardHolder.setBorder(BorderFactory.createEmptyBorder());
        boardHolder.add(board);

        MaterialPanel centerPanel = new MaterialPanel();
        centerPanel.setLayout(new BorderLayout(12, 0));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        centerPanel.add(boardHolder, BorderLayout.CENTER);
        centerPanel.add(palette, BorderLayout.EAST);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void applyPreferredSize() {
        Dimension natural = super.getPreferredSize();
        int height = Math.max(1, natural.height);

        setPreferredSize(new Dimension(
                Math.max(PREFERRED_WIDTH, natural.width),
                height
        ));
        setMinimumSize(new Dimension(MINIMUM_WIDTH, height));
    }

    private MaterialPanel createTopPanel() {
        MaterialPanel topPanel = new MaterialPanel();
        topPanel.setLayout(new GridBagLayout());
        topPanel.setOpaque(false);

        GameLabel title = new GameLabel("Editor de Niveles");

        levelPanel = new LevelPanel(LEVEL_PANEL_SCALE);
        levelPanel.setLevel(level);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(0, 0, 0, 16);
        topPanel.add(title, constraints);

        constraints.gridx = 1;
        constraints.insets = new Insets(0, 0, 0, 0);
        topPanel.add(levelPanel, constraints);

        constraints.gridx = 2;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        topPanel.add(Box.createHorizontalGlue(), constraints);

        btnSave = new GameButton("Guardar", 0, 40);
        btnSave.fitToText();

        btnCancel = new GameButton("Cancelar", 0, 40);
        btnCancel.fitToText();

        constraints = new GridBagConstraints();
        constraints.gridx = 3;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(0, 12, 0, 8);
        topPanel.add(btnSave, constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 4;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(0, 12, 0, 0);
        topPanel.add(btnCancel, constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.gridwidth = 5;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(12, 0, 0, 0);
        topPanel.add(createResourcesPanel(), constraints);

        return topPanel;
    }

    private MaterialPanel createResourcesPanel() {
        MaterialPanel resourcesPanel = new MaterialPanel();
        resourcesPanel.setLayout(new GridBagLayout());
        resourcesPanel.setOpaque(false);
        resourcesPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        ScoreZoneLabel lblImage = new ScoreZoneLabel("Imagen");
        lblImage.setForeground(TEXT_PRIMARY_DARK);
        lblImage.setFont(lblImage.getFont().deriveFont(Font.BOLD));

        ScoreZoneLabel lblAudio = new ScoreZoneLabel("Música");
        lblAudio.setForeground(TEXT_PRIMARY_DARK);
        lblAudio.setFont(lblAudio.getFont().deriveFont(Font.BOLD));

        btnSelectImage = new GameButton("Elegir imagen", 0, 40);
        btnSelectImage.fitToText();
        btnSelectImage.setToolTipText("Selecciona la imagen de fondo del nivel");

        lblImageName = new ScoreZoneLabel(DEFAULT_IMAGE_NAME);
        lblImageName.setForeground(TEXT_SECONDARY_DARK);
        lblImageName.setFont(lblImageName.getFont().deriveFont(Font.BOLD));
        lblImageName.setToolTipText("Imagen original del área de juego");

        comboAudio = new GameComboBox<>(AUDIO_LABELS);
        comboAudio.setFieldSize(260, GameComboBox.DEFAULT_HEIGHT);
        comboAudio.setToolTipText("Música de fondo del nivel");

        lblStatus = new MaterialLabel("");
        lblStatus.setForeground(TEXT_STATUS_DARK);
        lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD, 12f));
        lblStatus.setHorizontalAlignment(SwingConstants.RIGHT);
        lblStatus.setToolTipText("");

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 8, 14);
        resourcesPanel.add(lblImage, constraints);

        constraints.gridx = 1;
        constraints.insets = new Insets(0, 0, 8, 14);
        resourcesPanel.add(btnSelectImage, constraints);

        constraints.gridx = 2;
        constraints.insets = new Insets(0, 0, 8, 0);
        resourcesPanel.add(lblImageName, constraints);

        constraints.gridx = 3;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        resourcesPanel.add(Box.createHorizontalGlue(), constraints);

        constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 1;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(0, 0, 0, 14);
        resourcesPanel.add(lblAudio, constraints);

        constraints.gridx = 1;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(0, 0, 0, 0);
        resourcesPanel.add(comboAudio, constraints);

        constraints.gridx = 3;
        constraints.gridwidth = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(0, 14, 0, 0);
        resourcesPanel.add(lblStatus, constraints);

        return resourcesPanel;
    }

    private void setupListeners() {
        btnSave.addActionListener(event -> {
            if (onSave != null) {
                onSave.run();
            } else {
                saveJSON();
            }
        });
        btnCancel.addActionListener(event -> closeWindow());
        btnSelectImage.addActionListener(event -> chooseBackgroundImage());

        comboAudio.addActionListener(event -> setBackgroundAudio(
                comboAudio.getSelectedIndex() > 0
                        ? AUDIO_PATHS[comboAudio.getSelectedIndex()]
                        : null
        ));

        palette.addSelectionListener(type -> {
            board.setSelectedType(type);
            updateStatus();
        });

        board.addChangeListener(this::updateStatus);

        board.setHoverListener((column, row) -> {
            hoverColumn = column;
            hoverRow = row;
            updateStatus();
        });
    }

    private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
    }

    private void chooseBackgroundImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar imagen de fondo");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Imágenes (*.png, *.jpg, *.jpeg, *.gif, *.bmp)",
                "png", "jpg", "jpeg", "gif", "bmp"
        ));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {
            ImageIcon icon = loadImage(file);

            backgroundImage = file.getAbsolutePath();
            board.setBackgroundImage(icon);
            lblImageName.setText(file.getName());
            lblImageName.setForeground(TEXT_SECONDARY_DARK);
            lblImageName.setToolTipText(backgroundImage);
            lblStatus.setText("Imagen de fondo: " + file.getName());
            lblStatus.setForeground(TEXT_STATUS_DARK);
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo cargar la imagen:\n" + exception.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static ImageIcon loadImage(File file) throws IOException {
        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            throw new IOException("Formato de imagen no compatible");
        }
        return new ImageIcon(image);
    }

    private void updateStatus() {
        String tool = palette.getSelectedType() == null
                ? "Borrador"
                : prettyName(palette.getSelectedType());

        StringBuilder status = new StringBuilder()
                .append("15 × 10 · ")
                .append(board.getBlockCount())
                .append(" bloques · ")
                .append(tool);

        if (hoverColumn >= 0 && hoverRow >= 0) {
            status.append(" · (")
                    .append(hoverColumn)
                    .append(", ")
                    .append(hoverRow)
                    .append(") ");

            BlockType hoverType = board.getBlock(hoverColumn, hoverRow);
            if (hoverType == null) {
                status.append("vacía");
            } else {
                status.append(prettyName(hoverType))
                        .append(" ")
                        .append(hoverType.getPoints())
                        .append(" pts · dur. ")
                        .append(hoverType.getDurability());
            }
        }

        if (lblStatus != null) {
            lblStatus.setText(status.toString());
            lblStatus.setForeground(TEXT_STATUS_DARK);
            lblStatus.setToolTipText(status.toString());
        }
    }

    private String buildJson() {
        BlockType[][] blocks = board.getBlocks();

        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"level\": ").append(level).append(",\n");
        json.append("  \"cols\": ").append(MAX_COLS).append(",\n");
        json.append("  \"rows\": ").append(MAX_ROWS).append(",\n");
        json.append("  \"backgroundImage\": ")
                .append(jsonString(backgroundImage)).append(",\n");
        json.append("  \"backgroundAudio\": ")
                .append(jsonString(backgroundAudio)).append(",\n");
        json.append("  \"grid\": [\n");

        for (int row = 0; row < MAX_ROWS; row++) {
            json.append("    [");
            for (int column = 0; column < MAX_COLS; column++) {
                BlockType type = blocks[column][row];
                if (type == null) {
                    json.append("null");
                } else {
                    json.append("{\"type\": \"")
                            .append(type.name().toLowerCase())
                            .append("\"}");
                }
                if (column < MAX_COLS - 1) {
                    json.append(", ");
                }
            }
            json.append("]");
            if (row < MAX_ROWS - 1) {
                json.append(",");
            }
            json.append("\n");
        }

        json.append("  ]\n");
        json.append("}\n");
        return json.toString();
    }

    private void saveJSON() {
        String json = buildJson();

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("nivel_" + level + ".json"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            Files.writeString(chooser.getSelectedFile().toPath(), json);
            lblStatus.setText(
                    "Nivel " + level + " guardado: "
                            + chooser.getSelectedFile().getName()
            );
            lblStatus.setForeground(TEXT_STATUS_DARK);
            lblStatus.setToolTipText(
                    chooser.getSelectedFile().getAbsolutePath()
            );
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al guardar archivo: " + exception.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static String prettyName(BlockType type) {
        String name = type.name().toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    private static String jsonString(String value) {
        if (value == null) {
            return "null";
        }
        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                + "\"";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("BrickBreak — Editor de Niveles");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new LevelManager());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}