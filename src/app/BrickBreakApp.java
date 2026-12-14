package app;

import com.brickbreak.components.LevelEditorBoard;
import com.brickbreak.config.HibernateUtil;
import com.brickbreak.dao.LevelDAO;
import com.brickbreak.dao.ScoreDAO;
import com.brickbreak.entity.Level;
import com.brickbreak.entity.Score;
import com.brickbreak.enums.BlockType;
import com.brickbreak.service.LevelService;
import com.brickbreak.service.ScoreService;
import components.*;
import enums.State;
import events.CollisionObserver;
import events.CollisionSystem;
import events.GameLoop;
import jakarta.persistence.EntityManagerFactory;
import util.ImageCache;
import util.MusicPlayer;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BrickBreakApp extends JFrame {

    private static final int BOARD_WIDTH = 800;
    private static final int BOARD_HEIGHT = 600;
    private static final int BORDER_OFFSET = 25;
    private static final int CELL_GAP = 2;

    private final LevelService levelService;
    private final ScoreService scoreService;

    private List<Level> levels = new ArrayList<>();
    private int currentLevelIndex = 0;
    private int levelsCompleted = 0;
    private boolean scoreSaved = false;
    private boolean lastGameWon = false;

    private JPanel mainPanel;
    private PanelComponent gamePanel;
    private BallComponent ball;
    private PaddleComponent paddle;
    private JButton startButton;
    private JButton resetButton;
    private BorderComponent border;
    private BlockComponent[][] blocks;
    private GameLoop gameLoop;
    private CollisionSystem collisionSystem;

    private LevelPanel levelPanel;
    private ScorePanel scorePanel;
    private RecordPanel recordPanel;
    private LivePanel livePanel;
    private NameEntryPanel nameEntryPanel;

    public BrickBreakApp() {
        super("BreakBreak — Niveles y Puntuaciones desde Base de Datos");
        setResizable(false);

        EntityManagerFactory factory = HibernateUtil.getEntityManagerFactory();
        this.levelService = new LevelService(new LevelDAO(factory));
        this.scoreService = new ScoreService(new ScoreDAO(factory));

        preloadAssets();
        init();
        initializeLevelsFromDatabase();
    }

    private void preloadAssets() {
        try {
            ImageIcon ballIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/image/ball.png")));
            ImageCache.getInstance().addImage("ball", ballIcon);

            ImageIcon paddleIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/image/paddle.png")));
            ImageCache.getInstance().addImage("paddle", paddleIcon);

            for (BlockType type : BlockType.values()) {
                ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource(type.getImagePath())));
                ImageCache.getInstance().addImage(type.getImageName(), icon);
            }
        } catch (Exception e) {
            System.err.println("Aviso: No se pudieron precargar algunos recursos: " + e.getMessage());
        }
    }

    private void init() {
        mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setPreferredSize(new Dimension(1072, 600));
        mainPanel.setBackground(new Color(0x111318));

        gamePanel = new PanelComponent("gameBackground", "/image/panel-test.jpg", new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
        gamePanel.setBounds(0, 0, BOARD_WIDTH, BOARD_HEIGHT);
        gamePanel.setLayout(null);

        ball = new BallComponent(390, 500, 20);
        gamePanel.add(ball);

        paddle = new PaddleComponent(340, 530, 120, 20);
        gamePanel.add(paddle);

        border = new BorderComponent(new Rectangle(0, 0, BOARD_WIDTH, BOARD_HEIGHT));
        gamePanel.add(border);

        nameEntryPanel = new NameEntryPanel();
        nameEntryPanel.setBounds(
                (gamePanel.getWidth() - NameEntryPanel.PANEL_WIDTH) / 2,
                (gamePanel.getHeight() - NameEntryPanel.PANEL_HEIGHT) / 2,
                NameEntryPanel.PANEL_WIDTH,
                NameEntryPanel.PANEL_HEIGHT
        );
        gamePanel.add(nameEntryPanel);
        gamePanel.setComponentZOrder(nameEntryPanel, 0);

        nameEntryPanel.getConfirmButton().addActionListener(e -> confirmAndPersistScore());

        mainPanel.add(gamePanel);

        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setBounds(800, 0, 272, 600);
        sidePanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 5));
        sidePanel.setBackground(new Color(0x1a1a2e));

        recordPanel = new RecordPanel();
        scorePanel = new ScorePanel();
        livePanel = new LivePanel();
        levelPanel = new LevelPanel();

        Dimension dRecord = new Dimension(268, 47);
        recordPanel.setPreferredSize(dRecord);
        recordPanel.setMinimumSize(dRecord);
        recordPanel.setMaximumSize(dRecord);
        recordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        Dimension dScore = new Dimension(268, 135);
        scorePanel.setPreferredSize(dScore);
        scorePanel.setMinimumSize(dScore);
        scorePanel.setMaximumSize(dScore);
        scorePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        Dimension dLive = new Dimension(201, 133);
        livePanel.setPreferredSize(dLive);
        livePanel.setMinimumSize(dLive);
        livePanel.setMaximumSize(dLive);
        livePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        Dimension dLevel = new Dimension(145, 132);
        levelPanel.setPreferredSize(dLevel);
        levelPanel.setMinimumSize(dLevel);
        levelPanel.setMaximumSize(dLevel);
        levelPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        levelPanel.setLevel(1);

        startButton = new JButton("Start");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setMaximumSize(new Dimension(150, 35));
        startButton.setFocusable(false);
        startButton.addActionListener(e -> {
            if (levels == null || levels.isEmpty()) {
                return;
            }
            if (gameLoop.getState() == State.RUNNING) {
                gameLoop.pause();
                startButton.setText("Start");
            } else {
                gameLoop.start();
                startButton.setText("Pause");
            }
        });

        resetButton = new JButton("Reset");
        resetButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetButton.setMaximumSize(new Dimension(150, 35));
        resetButton.setFocusable(false);
        resetButton.addActionListener(e -> startNewGame());

        sidePanel.add(Box.createVerticalGlue());
        sidePanel.add(recordPanel);
        sidePanel.add(scorePanel);
        sidePanel.add(livePanel);
        sidePanel.add(levelPanel);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 10)));
        sidePanel.add(startButton);
        sidePanel.add(Box.createRigidArea(new Dimension(0, 5)));
        sidePanel.add(resetButton);
        sidePanel.add(Box.createVerticalGlue());

        mainPanel.add(sidePanel);

        collisionSystem = new CollisionSystem();
        blocks = new BlockComponent[LevelEditorBoard.COLUMNS][LevelEditorBoard.ROWS];
        gameLoop = new GameLoop(gamePanel, ball, paddle, border, blocks, collisionSystem, scorePanel, recordPanel, livePanel, levelPanel);

        // Cargar récord histórico desde SQLite si existen registros
        try {
            List<Score> topScores = scoreService.getTop5Scores();
            if (!topScores.isEmpty()) {
                gameLoop.setRecord(topScores.get(0).getScore());
            }
        } catch (Exception e) {
            System.err.println("Aviso: No se pudo consultar el récord inicial: " + e.getMessage());
        }

        gameLoop.setStateListener(this::onStateChanged);

        gamePanel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int newX = e.getX() - paddle.getWidth() / 2;
                Rectangle area = border.getInnerBounds();
                if (newX < area.x) newX = area.x;
                if (newX + paddle.getWidth() > area.x + area.width) {
                    newX = area.x + area.width - paddle.getWidth();
                }
                paddle.setLocation(newX, paddle.getY());
                if (gameLoop.getState() == State.READY) {
                    ball.setLocation(
                            paddle.getX() + paddle.getWidth() / 2 - ball.getWidth() / 2,
                            paddle.getY() - ball.getHeight() - 5
                    );
                }
                gamePanel.repaint();
            }
        });

        setContentPane(mainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void initializeLevelsFromDatabase() {
        try {
            this.levels = levelService.getAllLevels();
        } catch (Exception e) {
            this.levels = new ArrayList<>();
            JOptionPane.showMessageDialog(
                    this,
                    "Error al consultar los niveles desde la base de datos:\n" + e.getMessage(),
                    "Error de Base de Datos",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        this.currentLevelIndex = 0;
        this.levelsCompleted = 0;
        this.scoreSaved = false;

        if (levels == null || levels.isEmpty()) {
            startButton.setEnabled(false);
            resetButton.setEnabled(false);
            JOptionPane.showMessageDialog(
                    this,
                    "No hay niveles registrados en la base de datos.\nCrea al menos un nivel en el panel de administración antes de jugar.",
                    "Sin Niveles Disponibles",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        loadLevel(levels.get(currentLevelIndex));
    }

    private void startNewGame() {
        if (levels == null || levels.isEmpty()) {
            return;
        }
        this.scoreSaved = false;
        this.lastGameWon = false;
        this.levelsCompleted = 0;
        this.currentLevelIndex = 0;

        hideEndPanel();
        gameLoop.reset();
        loadLevel(levels.get(currentLevelIndex));
        startButton.setText("Start");
        startButton.setEnabled(true);
    }

    private void loadLevel(Level level) {
        if (level == null) {
            throw new IllegalArgumentException("El nivel a cargar no puede ser nulo.");
        }

        // 1. Detener ronda y retirar bloques actuales y observadores
        gameLoop.stop();
        removeBlocks();

        // 2. Convertir JSON a matriz [columna][fila] y validar que tenga bloques
        BlockType[][] matrix = levelService.toBlockMatrix(level.getBlockSchema());

        int innerW = BOARD_WIDTH - BORDER_OFFSET * 2;
        int editableH = (int) ((BOARD_HEIGHT - BORDER_OFFSET * 2) * 0.55);
        double cellW = (double) innerW / LevelEditorBoard.COLUMNS;
        double cellH = (double) editableH / LevelEditorBoard.ROWS;

        BlockComponent[][] newBlocks = new BlockComponent[LevelEditorBoard.COLUMNS][LevelEditorBoard.ROWS];
        int blockCount = 0;

        // 3. Crear BlockComponent únicamente para celdas no nulas
        for (int col = 0; col < LevelEditorBoard.COLUMNS; col++) {
            for (int row = 0; row < LevelEditorBoard.ROWS; row++) {
                BlockType type = matrix[col][row];
                if (type == null) {
                    continue;
                }

                int x = BORDER_OFFSET + (int) Math.round(col * cellW) + 1;
                int y = BORDER_OFFSET + (int) Math.round(row * cellH) + 1;
                int w = (int) Math.round((col + 1) * cellW) - (int) Math.round(col * cellW) - CELL_GAP;
                int h = (int) Math.round((row + 1) * cellH) - (int) Math.round(row * cellH) - CELL_GAP;

                BlockComponent block = new BlockComponent(x, y, w, h, type.getImageName(), type.getImagePath());
                newBlocks[col][row] = block;
                gamePanel.add(block);
                blockCount++;
            }
        }

        if (blockCount == 0) {
            throw new IllegalStateException("El nivel ID " + level.getId() + " no contiene bloques jugables.");
        }

        this.blocks = newBlocks;

        // 4. Reemplazar matriz en GameLoop, actualizar LevelPanel y preparar nueva ronda
        gameLoop.setBlocks(this.blocks);
        levelPanel.setLevel((int) level.getId());
        gameLoop.nextRound();

        // 5. Cargar recursos de imagen y audio del nivel y repintar
        gamePanel.loadBackgroundImage(level.getBackgroundImage());
        MusicPlayer.getInstance().playLevelMusic(level.getBackgroundAudio());

        gamePanel.setComponentZOrder(nameEntryPanel, 0);
        startButton.setText("Start");
        startButton.setEnabled(true);
        gamePanel.repaint();
    }

    private void removeBlocks() {
        if (blocks == null) {
            return;
        }
        for (int col = 0; col < blocks.length; col++) {
            if (blocks[col] == null) continue;
            for (int row = 0; row < blocks[col].length; row++) {
                BlockComponent block = blocks[col][row];
                if (block != null) {
                    if (block instanceof CollisionObserver observer) {
                        collisionSystem.removeObserver(observer);
                    }
                    gamePanel.remove(block);
                    blocks[col][row] = null;
                }
            }
        }
    }

    private void onStateChanged(State state) {
        switch (state) {
            case WIN -> {
                levelsCompleted++;
                if (levelsCompleted < levels.size()) {
                    currentLevelIndex = levelsCompleted;
                    try {
                        loadLevel(levels.get(currentLevelIndex));
                    } catch (Exception ex) {
                        startButton.setEnabled(false);
                        JOptionPane.showMessageDialog(
                                this,
                                "Error al cargar el siguiente nivel (ID " + levels.get(currentLevelIndex).getId() + "):\n" + ex.getMessage(),
                                "Error de Nivel",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } else {
                    MusicPlayer.getInstance().playWinMusic();
                    finishGameAndSaveScore(true);
                }
            }
            case GAME_OVER -> finishGameAndSaveScore(false);
            case READY -> {
                hideEndPanel();
                startButton.setText("Start");
            }
            default -> {
            }
        }
    }

    private void finishGameAndSaveScore(boolean won) {
        if (scoreSaved) {
            return;
        }
        this.lastGameWon = won;
        startButton.setEnabled(false);
        startButton.setText("Start");

        nameEntryPanel.showWithScore(gameLoop.getScore());
        gamePanel.setComponentZOrder(nameEntryPanel, 0);
        gamePanel.repaint();
    }

    private void confirmAndPersistScore() {
        if (scoreSaved) {
            return;
        }

        String playerName = nameEntryPanel.getPlayerName();
        if (playerName.isBlank()) {
            playerName = "Jugador";
        }

        int finalScore = gameLoop.getScore();
        String today = LocalDate.now().toString();
        Score newScore = new Score(playerName, finalScore, today);

        try {
            scoreService.saveScore(newScore);
            scoreSaved = true;
            nameEntryPanel.setVisible(false);

            List<Score> topScores = scoreService.getTop5Scores();
            if (!topScores.isEmpty()) {
                gameLoop.setRecord(topScores.get(0).getScore());
            }

            if (lastGameWon) {
                JOptionPane.showMessageDialog(
                        this,
                        "¡Felicidades! Has completado todos los niveles.\nPuntuación guardada: " + finalScore,
                        "¡Victoria Total!",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "¡Game Over! Has perdido todas tus vidas.\nPuntuación guardada: " + finalScore,
                        "Derrota",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            startButton.setEnabled(true);
            gamePanel.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al guardar la puntuación en la base de datos:\n" + ex.getMessage()
                            + "\nPuedes intentarlo nuevamente.",
                    "Error al Guardar",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void hideEndPanel() {
        if (nameEntryPanel != null) {
            nameEntryPanel.setVisible(false);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BrickBreakApp app = new BrickBreakApp();
            app.setVisible(true);
        });
    }
}