package by.intechs.practice.romanoff.io;

import by.intechs.practice.romanoff.exceptions.SetParserException;
import by.intechs.practice.romanoff.model.ElementSet;
import by.intechs.practice.romanoff.model.Statistic;
import by.intechs.practice.romanoff.parser.IParser;
import by.intechs.practice.romanoff.parser.IterativeParser;
import by.intechs.practice.romanoff.parser.RegexpParser;

import java.io.IOException;

public final class CliInterface implements UserInterface {

    private IParser parser = new RegexpParser();

    @Override
    public void run() {
        System.out.println("=== Set Parser ===");
        while (true) {
            printMenu();
            String choice = prompt("Choose: ");
            if (choice == null) {
                System.out.println();
                return;
            }
            switch (choice.trim()) {
                case "1" -> handleKeyboard();
                case "2" -> handleFile();
                case "3" -> chooseParser();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid choice: '" + choice + "'. Enter 0-3.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Parser: " + parser.getClass().getSimpleName());
        System.out.println("1. Input from keyboard");
        System.out.println("2. Input from file");
        System.out.println("3. Choose parser");
        System.out.println("0. Exit");
    }

    private void handleKeyboard() {
        String input = prompt("Enter set: ");
        if (input == null) {
            System.out.println();
            return;
        }
        if (input.isBlank()) {
            System.out.println("Empty input, nothing to parse.");
            return;
        }
        process(input);
    }

    private void handleFile() {
        String path = prompt("Enter file path (relative or absolute): ");
        if (path == null) {
            System.out.println();
            return;
        }
        path = path.trim();
        if (path.isEmpty()) {
            System.out.println("Path is empty.");
            return;
        }
        try {
            String content = SetInputProcessor.readFromFile(path);
            process(content);
        } catch (IOException e) {
            System.out.println("Cannot read file '" + path + "': " + e);
        }
    }

    private void chooseParser() {
        System.out.println("1. RegexpParser");
        System.out.println("2. IterativeParser");
        String choice = prompt("Choose parser: ");
        if (choice == null) {
            System.out.println();
            return;
        }
        switch (choice.trim()) {
            case "1" -> parser = new RegexpParser();
            case "2" -> parser = new IterativeParser();
            default -> System.out.println("Invalid choice: '" + choice + "'.");
        }
    }

    private void process(String input) {
        try {
            ElementSet root = parser.parse(input);
            System.out.println();
            System.out.println(root);
            System.out.println();
            printStatistic(Statistic.compute(root));
        } catch (SetParserException e) {
            System.out.println("Parse error: " + e.getMessage());
        }
    }

    private static void printStatistic(Statistic s) {
        System.out.println("Statistics:");
        System.out.println("  Elements:    " + s.getAmountOfElements());
        System.out.println("  Subsets:     " + s.getAmountOfSubsets());
        System.out.println("  Max depth:   " + s.getDeepness());
        System.out.println("  Numbers:     " + s.getAmountOfNumbers());
        System.out.println("  Identifiers: " + s.getAmountOfIdentificators());
        System.out.println("  Strings:     " + s.getAmountOfStrings());
        System.out.println("  Sets:        " + s.getAmountOfSets());
    }

    private static String prompt(String message) {
        System.out.print(message);
        return SetInputProcessor.readFromKeyboard();
    }
}