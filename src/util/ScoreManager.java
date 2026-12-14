package util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreManager {
    public static final int MAX_SCORES = 20;
    private static final String FILE_NAME = "scores.score";

    private static ScoreManager instance;
    private List<Score> scores;

    private ScoreManager() {
        scores = new ArrayList<>();
        load();
    }

    public static synchronized ScoreManager getInstance() {
        if (instance == null) {
            instance = new ScoreManager();
        }
        return instance;
    }

    public void load() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                Object obj = ois.readObject();
                if (obj instanceof List) {
                    scores = (List<Score>) obj;
                    // MENSAJE DE EVIDENCIA PARA LA CONSOLA
                    System.out.println("¡Historial cargado exitosamente! Total de registros: " + scores.size());
                    for (Score s : scores) {
                        System.out.println("   -> Jugador: " + s.getPlayerName() + " | Puntaje: " + s.getScore());
                    }
                }
            } catch (Exception e) {
                System.err.println("Error al cargar puntuaciones: " + e.getMessage());
                scores = new ArrayList<>();
            }
        } else {
            scores = new ArrayList<>();
            System.out.println("No se encontró el archivo 'scores.score' previo. Se iniciará un historial nuevo.");
        }
    }

    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(scores);
        } catch (Exception e) {
            System.err.println("Error al guardar puntuaciones: " + e.getMessage());
        }
    }

    public void addScore(String playerName, int score) {
        scores.add(new Score(playerName, score));
        scores.sort((s1, s2) -> Integer.compare(s2.getScore(), s1.getScore()));
        if (scores.size() > MAX_SCORES) {
            scores = new ArrayList<>(scores.subList(0, MAX_SCORES));
        }
        save();
    }

    public List<Score> getTopScores() {
        return new ArrayList<>(scores);
    }

    public boolean isHighScore(int score) {
        if (scores.size() < MAX_SCORES) {
            return true;
        }
        return score > scores.get(scores.size() - 1).getScore();
    }
}