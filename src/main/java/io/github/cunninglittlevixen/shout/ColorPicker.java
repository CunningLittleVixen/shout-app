package io.github.cunninglittlevixen.shout;

import java.util.Random;

public class ColorPicker {
    private final Random random;

    public ColorPicker() {
        this(new Random());
    }

    public ColorPicker(Random random) {
        this.random = random;
    }

    public String nextColor() {
        int r = 80 + random.nextInt(176);
        int g = 80 + random.nextInt(176);
        int b = 80 + random.nextInt(176);
        return String.format("#%02x%02x%02x", r, g, b);
    }
}