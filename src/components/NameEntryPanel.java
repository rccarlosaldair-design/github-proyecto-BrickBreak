package components;

import javax.swing.*;
import java.awt.*;

public class NameEntryPanel extends MaterialPanel {

    public static final int PANEL_WIDTH = 600;
    public static final int PANEL_HEIGHT = 400;

    private JLabel scoreLabel;
    private JLabel nameLabel;
    private JTextField nameField;
    private JButton confirmButton;
    private int finalScore;

    public NameEntryPanel() {
        super(new Color(0x16213E), 16); // Fondo sólido oscuro con esquinas redondeadas
        setBounds(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        setLayout(null);

        scoreLabel = new JLabel("Puntaje obtenido: 0", SwingConstants.CENTER);
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        scoreLabel.setBounds(100, 100, 400, 30);
        add(scoreLabel);

        nameLabel = new JLabel("Ingresa tu nombre:", SwingConstants.CENTER);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        nameLabel.setBounds(100, 160, 400, 25);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(150, 200, 300, 35);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        add(nameField);

        confirmButton = new JButton("Guardar");
        confirmButton.setBounds(225, 275, 150, 40);
        confirmButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        add(confirmButton);

        setVisible(false);
    }

    public void showWithScore(int score) {
        this.finalScore = score;
        scoreLabel.setText("Puntaje obtenido: " + score);
        nameField.setText("");
        setVisible(true);
        nameField.requestFocusInWindow();
    }

    public String getPlayerName() {
        return nameField.getText().trim();
    }

    public JButton getConfirmButton() {
        return confirmButton;
    }

    public int getFinalScore() {
        return finalScore;
    }

    @Override
    public void setVisible(boolean visible) {
        super.setVisible(visible);
        if (!visible) {
            nameField.setText("");
        }
    }
}