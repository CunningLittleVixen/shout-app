package io.github.cunninglittlevixen.shout;

public class ColoredWordFormatter {
    private static final String RESET = "\u001B[0m";
    private static final int REPEATS = 3;

    private final ColorPicker colorPicker;

    public ColoredWordFormatter(ColorPicker colorPicker) {
        this.colorPicker = colorPicker;
    }

    public String format(String word) {
        String upper = word.toUpperCase();
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < REPEATS; i++) {
            for (char letter : upper.toCharArray()) {
                result.append(colorPicker.nextColor()).append(letter);
            }
        }
        result.append(RESET);
        return result.toString();
    }
}
