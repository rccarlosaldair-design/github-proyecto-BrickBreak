package util;

import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;

public final class MusicPlayer {
    private static MusicPlayer instance;

    public static final String GAME_OVER_MUSIC = "/sounds/game-over.mp3";
    public static final String WIN_MUSIC = "/sounds/win.mp3";
    public static final String NO_MUSIC_VALUE = "Sin música";

    private final String[] LEVEL_MUSIC = {
            "/sounds/game-1.mp3",
            "/sounds/game-2.mp3",
            "/sounds/game-3.mp3",
            "/sounds/game-4.mp3",
            "/sounds/game-5.mp3"
    };

    private MediaPlayer mediaPlayer;
    private String currentLevelTrack;
    private static final double MUSIC_VOLUME = 0.35;

    private MusicPlayer() {
        try {
            Platform.startup(() -> {});
        } catch (Exception e) {
            // Toolkit ya iniciado
        }
    }

    public static synchronized MusicPlayer getInstance() {
        if (instance == null) {
            instance = new MusicPlayer();
        }
        return instance;
    }

    public void preload() {
        for (String track : LEVEL_MUSIC) {
            MusicCache.getInstance().getMedia(track);
        }
        MusicCache.getInstance().getMedia(GAME_OVER_MUSIC);
        MusicCache.getInstance().getMedia(WIN_MUSIC);
    }

    public void play(String path, boolean loop) {
        Platform.runLater(() -> {
            stopAndDisposeCurrent();

            if (isSilentTrack(path)) {
                return;
            }

            Media media = resolveMedia(path);
            if (media == null) {
                System.err.println("Error: No se pudo cargar el recurso de audio '" + path + "'.");
                return;
            }

            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(MUSIC_VOLUME);
            if (loop) {
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            }
            mediaPlayer.play();
        });
    }

    /**
     * Reproduce la pista configurada para el nivel actual o detiene la música si el nivel no tiene audio.
     */
    public void playLevelMusic(String resourcePath) {
        if (isSilentTrack(resourcePath)) {
            this.currentLevelTrack = null;
            stop();
            return;
        }
        this.currentLevelTrack = resourcePath;
        play(resourcePath, true);
    }

    /**
     * Reanuda o reproduce la pista asignada al nivel activo (si existe).
     */
    public void playLevelMusic() {
        if (isSilentTrack(currentLevelTrack)) {
            stop();
            return;
        }
        play(currentLevelTrack, true);
    }

    public void playWinMusic() {
        play(WIN_MUSIC, false);
    }

    public void playGameOverMusic() {
        play(GAME_OVER_MUSIC, false);
    }

    public void stop() {
        Platform.runLater(this::stopAndDisposeCurrent);
    }

    private void stopAndDisposeCurrent() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
                mediaPlayer.dispose();
            } catch (Exception ignored) {
            }
            mediaPlayer = null;
        }
    }

    private static boolean isSilentTrack(String path) {
        return path == null
                || path.isBlank()
                || "null".equalsIgnoreCase(path.trim())
                || NO_MUSIC_VALUE.equalsIgnoreCase(path.trim());
    }

    private Media resolveMedia(String path) {
        if (path.startsWith("/")) {
            return MusicCache.getInstance().getMedia(path);
        }
        File file = new File(path);
        if (file.isFile()) {
            try {
                return new Media(file.toURI().toString());
            } catch (Exception e) {
                System.err.println("Error al abrir archivo de audio externo '" + path + "': " + e.getMessage());
            }
        }
        return null;
    }
}