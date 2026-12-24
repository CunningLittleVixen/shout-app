package io.github.cunninglittlevixen.shout;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordShouterTest {
    private final WordShouter shouter = new WordShouter(new ColorPicker(new Random(42)));

    @Test
    void repeatsUppercasedWordThreeTimesWithoutSpaces() {
        List<ColoredLetter> letters = shouter.shout("Hello");
        assertEquals("HELLOHELLOHELLO", WordShouter.plainText(letters));
        assertEquals(15, letters.size());
    }

    @Test
    void everyLetterHasHexColor() {
        shouter.shout("bim").forEach(l -> assertTrue(l.color().matches("#[0-9a-f]{6}")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "привет", "he llo", "abc1"})
    void rejectsInvalidWords(String word) {
        assertThrows(IllegalArgumentException.class, () -> shouter.shout(word));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> shouter.shout(null));
    }
}
