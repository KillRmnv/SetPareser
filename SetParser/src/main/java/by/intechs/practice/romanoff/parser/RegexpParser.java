package by.intechs.practice.romanoff.parser;

import by.intechs.practice.romanoff.exceptions.SetParserException;
import by.intechs.practice.romanoff.model.*;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RegexpParser implements IParser {

    private static final Map<String, Pattern> GRAMMAR = new HashMap<>();
    private static final Pattern ELEMENT;

    static {
        String digit = "[0-9]";
        String letter = "[A-Za-z]";
        String symbol = "(" + letter + "|" + digit + ")";
        String name = "(" + letter + symbol + "*)";
        String number = "\\d+(\\.\\d+)?";
        String str = "\"[^\"]*\"";

        GRAMMAR.put("<цифра>", Pattern.compile(digit));
        GRAMMAR.put("<буква>", Pattern.compile(letter));
        GRAMMAR.put("<символ>", Pattern.compile(symbol));
        GRAMMAR.put("<имя>", Pattern.compile(name));
        GRAMMAR.put("<число>", Pattern.compile(number));
        GRAMMAR.put("<строка>", Pattern.compile(str));

        String token = "\\s*(\\{|\\}|,|" + str + "|" + number + "|" + name + ")";
        ELEMENT = Pattern.compile(token);
    }

    @Override
    public ElementSet parse(String setString) throws SetParserException {
        if (setString == null) {
            throw new SetParserException("Input is null");
        }
        List<String> tokens = tokenize(setString.trim());
        if (tokens.isEmpty()) {
            throw new SetParserException("Empty input");
        }
        int[] pos = {0};
        ElementSet result = parseSet(tokens, pos);
        if (pos[0] != tokens.size()) {
            throw new SetParserException("Unexpected tokens after root set at position " + pos[0]);
        }
        return result;
    }

    private List<String> tokenize(String input) throws SetParserException {
        List<String> tokens = new ArrayList<>();
        Matcher m = ELEMENT.matcher(input);
        int lastEnd = 0;
        while (m.find()) {
            if (m.start() != lastEnd) {
                String gap = input.substring(lastEnd, m.start());
                if (!gap.isBlank()) {
                    throw new SetParserException("Unexpected characters: " + gap);
                }
            }
            tokens.add(m.group());
            lastEnd = m.end();
        }
        if (lastEnd != input.length()) {
            String tail = input.substring(lastEnd);
            if (!tail.isBlank()) {
                throw new SetParserException("Unexpected characters: " + tail);
            }
        }
        return tokens;
    }

    private ElementSet parseSet(List<String> tokens, int[] pos) throws SetParserException {
        if (pos[0] >= tokens.size()) {
            throw new SetParserException("Unexpected end of input, expected '}'");
        }
        String open = tokens.get(pos[0]++).trim();
        if (!"{".equals(open)) {
            throw new SetParserException("Expected '{', got: " + open);
        }
        Set<Element> elements = new LinkedHashSet<>();
        boolean needElement = true;
        while (pos[0] < tokens.size()) {
            String token = tokens.get(pos[0]).trim();
            if ("}".equals(token)) {
                if (needElement && !elements.isEmpty()) {
                    throw new SetParserException("Trailing comma before '}'");
                }
                pos[0]++;
                return new ElementSet(elements);
            }
            if (",".equals(token)) {
                if (needElement) {
                    throw new SetParserException("Empty element after comma");
                }
                pos[0]++;
                needElement = true;
                continue;
            }
            if (!needElement) {
                throw new SetParserException("Expected ',' or '}' before: " + token);
            }
            if ("{".equals(token)) {
                ElementSet child = parseSet(tokens, pos);
                if (!elements.add(child)) {
                    throw new SetParserException("Duplicate element: " + child);
                }
            } else {
                Element leaf = parseLeaf(token);
                if (!elements.add(leaf)) {
                    throw new SetParserException("Duplicate element: " + leaf);
                }
                pos[0]++;
            }
            needElement = false;
        }
        throw new SetParserException("Unexpected end of input, expected '}'");
    }

    private Element parseLeaf(String token) throws SetParserException {
        if (GRAMMAR.get("<число>").matcher(token).matches()) {
            return new NumberElement(Double.parseDouble(token));
        }
        if (GRAMMAR.get("<строка>").matcher(token).matches()) {
            return new StringElement(token.substring(1, token.length() - 1));
        }
        if (GRAMMAR.get("<имя>").matcher(token).matches()) {
            return new IdentificatorElement(token);
        }
        throw new SetParserException("Unrecognized element: " + token);
    }
}