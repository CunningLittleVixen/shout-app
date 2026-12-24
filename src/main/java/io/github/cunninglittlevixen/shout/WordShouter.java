package io.github.cunninglittlevixen.shout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class WordShouter {
    public static final int REPEATS = 3;
    private static final Pattern VALID_WORD = Pattern.compile("[A-Za-z]{1,50}");

    private final ColorPicker colorPicker;

    public WordShouter(ColorPicker colorPicker) {
        this.colorPicker = colorPicker;
    }

    public static boolean isValid(String word) {
        return word != null && VALID_WORD.matcher(word).matches();
    }

    public List<ColoredLetter> shout(String word) {
        if (!isValid(word)) {
            throw new IllegalArgumentException("Введите одно слово из латинских букв (1-50 символов)");
        }
        String upper = word.toUpperCase(Locale.ROOT);
        List<ColoredLetter> result = new ArrayList<>();
        for (int i = 0; i < REPEATS; i++) {
            for (char letter : upper.toCharArray()) {
                result.add(new ColoredLetter(letter, colorPicker.nextColor()));
            }
        }
        return result;
    }

    public static String plainText(List<ColoredLetter> letters) {
        StringBuilder sb = new StringBuilder();
        for (ColoredLetter l : letters) {
            sb.append(l.letter());
        }
        return sb.toString();
    }
}
