package enums;

public enum PowerUpType {

    L_RED(0, "L"),
    W_PINK(1, "W"),
    E_BLUE(2, "E"),
    B_GREEN(3, "B"),
    C_GREEN(4, "C"),
    V_GRAY(5, "V"),
    S_ORANGE(6, "S"),
    T_BLUE(7, "T"),
    R_GRAY(8, "R"),
    I_GREEN(9, "I"),
    M_MAGENTA(10, "M"),
    N_SILVER(11, "N"),
    D_CYAN(12, "D"),
    G_PURPLE(13, "G"),
    B_PINK(14, "B"),
    F_VIOLET(15, "F"),
    T_GREEN(16, "T"),
    R_PURPLE(17, "R"),
    P_GRAY(18, "P");

    private final int spriteIndex;
    private final String letter;

    PowerUpType(int spriteIndex, String letter) {
        this.spriteIndex = spriteIndex;
        this.letter = letter;
    }

    public int getSpriteIndex() {
        return spriteIndex;
    }

    public String getLetter() {
        return letter;
    }

    public static PowerUpType fromIndex(int index) {
        for (PowerUpType type : values()) {
            if (type.getSpriteIndex() == index) {
                return type;
            }
        }
        throw new IllegalArgumentException("Power-up inválido: " + index);
    }
}