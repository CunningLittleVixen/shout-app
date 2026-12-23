package io.github.cunninglittlevixen.shout;

import java.util.Random;

public class ColorPicker {
    private final Random random = new Random();

    public String nextColor() {
        int color = 16 + random.nextInt(216);
        return "\u001B[38;5;" + color + "m";
    }
}