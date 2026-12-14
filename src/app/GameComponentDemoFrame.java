package app;

import components.BallComponent;
import components.BlockComponent;
import components.MaterialPanel;
import components.PaddleComponent;
import util.ImageCache;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class GameComponentDemoFrame extends JFrame {

    public GameComponentDemoFrame() {
        super("BreakBreak - Laboratorio de Componentes Visuales y Power-Ups");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        preloadAssets();

        // Contenedor principal
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(new Color(0x1A1A2E));

        // 1. Panel de puntuación (MaterialPanel)
        MaterialPanel scorePanel = new MaterialPanel(new Color(0x16213E), 16);
        scorePanel.setBounds(20, 20, 200, 60);
        scorePanel.setLayout(new GridLayout(2, 1));

        JLabel lblTitle = new JLabel("SCORE", SwingConstants.CENTER);
        lblTitle.setForeground(Color.GRAY);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        scorePanel.add(lblTitle);

        mainPanel.add(scorePanel);

        // 3. Pelota de prueba (BallComponent)
        BallComponent ball = new BallComponent(385, 300, 20);
        mainPanel.add(ball);

        // 4. Barra del jugador (PaddleComponent)
        PaddleComponent paddle = new PaddleComponent(330, 480, 120, 20);
        mainPanel.add(paddle);

        setContentPane(mainPanel);
    }

    private void preloadAssets() {
        try {
            // Precargar imágenes de los bloques en el ImageCache
            String[] blockImages = {
                    "block-cyan", "block-blue", "block-magenta",
                    "block-green", "block-orange", "block-yellow"
            };

            for (String imgName : blockImages) {
                ImageIcon icon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/image/" + imgName + ".png")));
                ImageCache.getInstance().addImage(imgName, icon);
            }

            // Precargar pelota y barra
            ImageIcon ballIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/image/ball.png")));
            ImageCache.getInstance().addImage("ball", ballIcon);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}