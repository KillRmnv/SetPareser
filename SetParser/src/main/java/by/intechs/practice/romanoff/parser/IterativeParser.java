package by.intechs.practice.romanoff.parser;

import by.intechs.practice.romanoff.exceptions.SetParserException;
import by.intechs.practice.romanoff.model.*;

import java.util.LinkedHashSet;
import java.util.Set;

public final class IterativeParser implements IParser {

    @Override
    public ElementSet parse(String setString) throws SetParserException {
        if (setString == null || setString.isBlank()) {
            throw new SetParserException("Input is empty");
        }
        setString = setString.trim();
        if (!setString.startsWith("{") || !setString.endsWith("}")) {
            throw new SetParserException("Top level set must be wrapped in {}");
        }
        String s = setString.substring(1, setString.length() - 1).trim();
        if (s.isEmpty()) {
            return new ElementSet(new LinkedHashSet<>());
        }
        Set<Element> elements = new LinkedHashSet<>();
        boolean needElement = true;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case ' ' -> { continue; }
                case ',' -> {
                    if (needElement) {
                        throw new SetParserException("Empty element after comma at " + i);
                    }
                    needElement = true;
                }
                case '{' -> {
                    if (!needElement) {
                        throw new SetParserException("Expected ',' before '{' at " + i);
                    }
                    i = parseSubSet(s, i, elements);
                    needElement = false;
                }
                case '"' -> {
                    if (!needElement) {
                        throw new SetParserException("Expected ',' before '\"' at " + i);
                    }
                    i = parseString(s, i, elements);
                    needElement = false;
                }
                default -> {
                    if (!needElement) {
                        throw new SetParserException("Expected ',' before element at " + i);
                    }
                    if (isDigit(c)) {
                        i = parseNumber(s, i, elements);
                    } else if (isLetter(c)) {
                        i = parseIdf(s, i, elements);
                    } else {
                        throw new SetParserException("Unexpected '" + c + "' at position " + i);
                    }
                    needElement = false;
                }
            }
        }
        if (needElement) {
            throw new SetParserException("Trailing comma at end of set");
        }
        return new ElementSet(elements);
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    private static void addUnique(Set<Element> result, Element element) throws SetParserException {
        if (!result.add(element)) {
            throw new SetParserException("Duplicate element: " + (element instanceof ElementSet ? "Set" : element));
        }
    }

    private int parseNumber(String s, int i, Set<Element> result) throws SetParserException {
        int start = i;
        int dotCount = 0;
        while (i < s.length() && (isDigit(s.charAt(i)) || s.charAt(i) == '.')) {
            if (s.charAt(i) == '.') dotCount++;
            if (dotCount > 1) {
                throw new SetParserException("Multiple decimal points at " + i);
            }
            i++;
        }
        if (i < s.length()) {
            char next = s.charAt(i);
            if (isLetter(next) || next == '"') {
                throw new SetParserException("Invalid symbol '" + next + "' after number at " + i);
            }
        }
        addUnique(result, new NumberElement(Double.parseDouble(s.substring(start, i))));
        return i - 1;
    }

    private int parseIdf(String s, int i, Set<Element> result) throws SetParserException {
        int start = i;
        while (i < s.length() && (isLetter(s.charAt(i)) || isDigit(s.charAt(i)))) {
            i++;
        }
        if (i < s.length()) {
            char next = s.charAt(i);
            if (next != ',' && next != '}' && next != ' ') {
                throw new SetParserException("Invalid symbol '" + next + "' after identifier at " + i);
            }
        }
        addUnique(result, new IdentificatorElement(s.substring(start, i)));
        return i - 1;
    }

    private int parseString(String s, int i, Set<Element> result) throws SetParserException {
        int start = i;
        i++;
        while (i < s.length() && s.charAt(i) != '"') {
            i++;
        }
        if (i >= s.length()) {
            throw new SetParserException("Unclosed string starting at " + start);
        }
        addUnique(result, new StringElement(s.substring(start + 1, i)));
        return i;
    }

    private int parseSubSet(String s, int i, Set<Element> result) throws SetParserException {
        int start = i;
        int depth = 1;
        i++;
        while (i < s.length() && depth > 0) {
            if (s.charAt(i) == '{') depth++;
            else if (s.charAt(i) == '}') depth--;
            i++;
        }
        if (depth != 0) {
            throw new SetParserException("Unmatched braces starting at " + start);
        }
        addUnique(result, parse(s.substring(start, i)));
        return i - 1;
    }
}