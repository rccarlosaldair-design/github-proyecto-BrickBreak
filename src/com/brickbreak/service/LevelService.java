package com.brickbreak.service;

import com.brickbreak.components.LevelEditorBoard;
import com.brickbreak.dao.LevelDAO;
import com.brickbreak.entity.Level;
import com.brickbreak.enums.BlockType;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.util.List;
import java.util.Locale;

public class LevelService {

    private final LevelDAO levelDAO;

    public LevelService(LevelDAO levelDAO) {
        this.levelDAO = levelDAO;
    }

    public void createLevel(Level level) {
        validateLevel(level);
        levelDAO.insert(level);
    }

    public List<Level> getAllLevels() {
        return levelDAO.getAllLevels();
    }

    public Level getLevelById(long id) {
        validateLevelId(id);
        Level level = levelDAO.getById(id);
        if (level == null) {
            throw new IllegalArgumentException(
                    "No se encontró un nivel con el ID proporcionado: " + id
            );
        }
        return level;
    }

    public void updateLevel(Level level) {
        validateLevel(level);
        validateLevelId(level.getId());
        getLevelById(level.getId());
        levelDAO.update(level);
    }

    public void deleteLevel(long id) {
        try {
            getLevelById(id);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("No se encontró el nivel con ID: " + id, e);
        }

        try {
            levelDAO.delete(id);
        } catch (Exception e) {
            throw new RuntimeException(
                    "No se pudo eliminar el nivel. Posible causa: hay registros relacionados.", e
            );
        }
    }

    public void renumberLevels() {
        levelDAO.renumberLevels();
    }

    /**
     * Valida y convierte el JSON del nivel en una matriz [columna][fila] de BlockType.
     */
    public BlockType[][] toBlockMatrix(String blockSchema) {
        if (blockSchema == null || blockSchema.isBlank()) {
            throw new IllegalArgumentException("El esquema JSON del nivel está vacío o es nulo.");
        }

        JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(blockSchema);
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("El esquema del nivel no es un objeto JSON válido.");
            }
            root = parsed.getAsJsonObject();
        } catch (JsonSyntaxException e) {
            throw new IllegalArgumentException("JSON mal formado en el esquema del nivel: " + e.getMessage(), e);
        }

        if (root.has("cols") && root.get("cols").getAsInt() != LevelEditorBoard.COLUMNS) {
            throw new IllegalArgumentException(
                    "Cantidad de columnas incompatible: se esperaban " + LevelEditorBoard.COLUMNS
                            + " y se recibió " + root.get("cols").getAsInt()
            );
        }

        if (root.has("rows") && root.get("rows").getAsInt() != LevelEditorBoard.ROWS) {
            throw new IllegalArgumentException(
                    "Cantidad de filas incompatible: se esperaban " + LevelEditorBoard.ROWS
                            + " y se recibió " + root.get("rows").getAsInt()
            );
        }

        if (!root.has("grid") || !root.get("grid").isJsonArray()) {
            throw new IllegalArgumentException("El JSON del nivel no contiene un arreglo 'grid' válido.");
        }

        JsonArray gridArray = root.getAsJsonArray("grid");
        if (gridArray.size() != LevelEditorBoard.ROWS) {
            throw new IllegalArgumentException(
                    "Dimensiones de 'grid' inválidas: se esperaban " + LevelEditorBoard.ROWS
                            + " filas y se encontraron " + gridArray.size()
            );
        }

        BlockType[][] matrix = new BlockType[LevelEditorBoard.COLUMNS][LevelEditorBoard.ROWS];

        for (int r = 0; r < LevelEditorBoard.ROWS; r++) {
            JsonElement rowElement = gridArray.get(r);
            if (!rowElement.isJsonArray()) {
                throw new IllegalArgumentException("La fila " + r + " de 'grid' no es un arreglo válido.");
            }

            JsonArray rowArray = rowElement.getAsJsonArray();
            if (rowArray.size() != LevelEditorBoard.COLUMNS) {
                throw new IllegalArgumentException(
                        "La fila " + r + " tiene " + rowArray.size() + " columnas; se esperaban "
                                + LevelEditorBoard.COLUMNS
                );
            }

            for (int c = 0; c < LevelEditorBoard.COLUMNS; c++) {
                JsonElement cellElement = rowArray.get(c);
                if (cellElement == null || cellElement.isJsonNull()) {
                    matrix[c][r] = null;
                    continue;
                }

                if (!cellElement.isJsonObject() || !cellElement.getAsJsonObject().has("type")) {
                    throw new IllegalArgumentException(
                            "Celda inválida en fila " + r + ", columna " + c + ": falta la propiedad 'type'."
                    );
                }

                String rawType = cellElement.getAsJsonObject().get("type").getAsString();
                try {
                    matrix[c][r] = BlockType.valueOf(rawType.trim().toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Tipo de bloque desconocido '" + rawType + "' en fila " + r + ", columna " + c, e
                    );
                }
            }
        }

        return matrix;
    }

    private void validateLevel(Level level) {
        if (level == null) {
            throw new IllegalArgumentException("El nivel no puede ser nulo");
        }
        if (level.getBlockSchema() == null || level.getBlockSchema().isEmpty()) {
            throw new IllegalArgumentException("El esquema de bloques no puede ser nulo o vacío");
        }
        if (level.getBackgroundImage() == null || level.getBackgroundImage().isEmpty()) {
            throw new IllegalArgumentException("La imagen de fondo no puede ser nula o vacía");
        }
        if (level.getBackgroundAudio() == null || level.getBackgroundAudio().isEmpty()) {
            throw new IllegalArgumentException("El audio de fondo no puede ser nulo o vacío");
        }
    }

    private void validateLevelId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del nivel debe ser mayor a cero");
        }
    }
}