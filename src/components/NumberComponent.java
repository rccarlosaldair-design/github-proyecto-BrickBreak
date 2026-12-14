package components;

import util.ImageCache;
import javax.swing.*;
import java.awt.*;

public class NumberComponent extends JComponent {
    private static final int DIGITS_IN_SHEET = 10;
    private static final int DIGIT_WIDTH = 82;
    private static final int DIGIT_HEIGHT = 94;
    private static final String SHEET_NAME = "numbers";
    private static final String SHEET_PATH = "/image/numbers.png";

    private ImageIcon sheet;
    private int digits;
    private int value;

    public NumberComponent(int digits) {
        this(digits, 0);
    }

    public NumberComponent(int digits, int value) {
        setDigits(digits);
        setValue(value);
        loadSheet();
    }

    public NumberComponent(int digits, int x, int y, int width, int height) {
        this(digits);
        setBounds(x, y, width, height);
    }

    private void loadSheet() {
        try {
            sheet = ImageCache.getInstance().getImage(SHEET_NAME);
            if (sheet == null) {
                sheet = new ImageIcon(getClass().getResource(SHEET_PATH));
                ImageCache.getInstance().addImage(SHEET_NAME, sheet);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ocurrió un error al cargar la imagen!");
        }
    }

    public void setValue(int value) {
        this.value = Math.max(0, value);
        repaint();
    }

    public int getValue() {
        return value;
    }

    public void setDigits(int digits) {
        if (digits < 1) throw new IllegalArgumentException("Los dígitos deben ser al menos 1");
        this.digits = digits;
        repaint();
    }

    public int getDigits() {
        return digits;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (sheet == null || sheet.getImage() == null) return;

        String format = "%0" + digits + "d";
        String text = String.format(format, value);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = getWidth() / text.length();
        int h = getHeight();

        Image img = sheet.getImage();
        for (int i = 0; i < text.length(); i++) {
            int digit = Character.getNumericValue(text.charAt(i));
            int sx1 = digit * DIGIT_WIDTH;
            g2.drawImage(img, i * w, 0, (i + 1) * w, h, sx1, 0, sx1 + DIGIT_WIDTH, DIGIT_HEIGHT, this);
        }
        g2.dispose();
    }
}