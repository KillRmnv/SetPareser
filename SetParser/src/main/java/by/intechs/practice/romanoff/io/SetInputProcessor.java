package by.intechs.practice.romanoff.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public final class SetInputProcessor {

    private static final Scanner SCANNER = new Scanner(System.in);

    private SetInputProcessor() {
    }

    public static String readFromFile(String path) throws IOException {
        return Files.readString(Path.of(path));
    }

    public static String readFromKeyboard() {
        return SCANNER.hasNextLine() ? SCANNER.nextLine() : null;
    }
}