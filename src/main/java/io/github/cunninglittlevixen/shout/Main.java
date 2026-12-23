package io.github.cunninglittlevixen.shout;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ColoredWordFormatter formatter = new ColoredWordFormatter(new ColorPicker());
        Scanner scanner = new Scanner(System.in);

        System.out.println("Введите слово латиницей (exit - выход):");
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) {
                break;
            }
            if (!line.matches("[A-Za-z]+")) {
                System.out.println("Нужно одно слово из латинских букв.");
                continue;
            }
            System.out.println(formatter.format(line));
        }
    }
}
