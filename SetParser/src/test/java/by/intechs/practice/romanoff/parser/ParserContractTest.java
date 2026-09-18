package by.intechs.practice.romanoff.parser;

import by.intechs.practice.romanoff.exceptions.SetParserException;
import by.intechs.practice.romanoff.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public abstract class ParserContractTest {

    protected abstract IParser createParser();

    private ElementSet parse(String input) throws SetParserException {
        return createParser().parse(input);
    }

    private static List<Element> elements(ElementSet set) {
        return new ArrayList<>(set.getSetOfElements());
    }

    private static ElementSet setAt(List<Element> els, int i) {
        return (ElementSet) els.get(i);
    }

    private static NumberElement numberAt(List<Element> els, int i) {
        return (NumberElement) els.get(i);
    }

    private static IdentificatorElement idfAt(List<Element> els, int i) {
        return (IdentificatorElement) els.get(i);
    }

    private static StringElement strAt(List<Element> els, int i) {
        return (StringElement) els.get(i);
    }

    @Test
    void emptySet() throws SetParserException {
        ElementSet root = parse("{}");
        assertTrue(root.getSetOfElements().isEmpty());
    }

    @Test
    void nestedEmptySet() throws SetParserException {
        List<Element> els = elements(parse("{{}}"));
        assertAll(
                () -> assertEquals(1, els.size()),
                () -> assertInstanceOf(ElementSet.class, els.get(0)),
                () -> assertTrue(elements(setAt(els, 0)).isEmpty())
        );
    }

    @Test
    void nestedEmptySetMixedWithElements() throws SetParserException {
        List<Element> els = elements(parse("{a, {}, {1}}"));
        assertAll(
                () -> assertEquals(3, els.size()),
                () -> assertEquals("a", idfAt(els, 0).getValue()),
                () -> assertInstanceOf(ElementSet.class, els.get(1)),
                () -> assertTrue(elements(setAt(els, 1)).isEmpty()),
                () -> assertInstanceOf(ElementSet.class, els.get(2)),
                () -> assertEquals(1, elements(setAt(els, 2)).size()),
                () -> assertEquals(1.0, numberAt(elements(setAt(els, 2)), 0).getValue())
        );
    }

    @Test
    void emptySetInsideNested() throws SetParserException {
        List<Element> els = elements(parse("{{}, {{}}}"));
        assertAll(
                () -> assertEquals(2, els.size()),
                () -> assertInstanceOf(ElementSet.class, els.get(0)),
                () -> assertTrue(elements(setAt(els, 0)).isEmpty()),
                () -> assertInstanceOf(ElementSet.class, els.get(1)),
                () -> assertEquals(1, elements(setAt(els, 1)).size()),
                () -> assertTrue(elements(setAt(elements(setAt(els, 1)), 0)).isEmpty())
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{1, 2, 3}",
            "{ 1 , 2 , 3 }",
            "{1,2,3}"
    })
    void flatNumbers(String input) throws SetParserException {
        List<Element> els = elements(parse(input));
        assertAll(
                () -> assertEquals(3, els.size()),
                () -> assertInstanceOf(NumberElement.class, els.get(0)),
                () -> assertEquals(1.0, numberAt(els, 0).getValue()),
                () -> assertEquals(2.0, numberAt(els, 1).getValue()),
                () -> assertEquals(3.0, numberAt(els, 2).getValue())
        );
    }

    @Test
    void floats() throws SetParserException {
        List<Element> els = elements(parse("{1.5, 0.25}"));
        assertAll(
                () -> assertEquals(2, els.size()),
                () -> assertEquals(1.5, numberAt(els, 0).getValue()),
                () -> assertEquals(0.25, numberAt(els, 1).getValue())
        );
    }

    @Test
    void leadingZeros() throws SetParserException {
        List<Element> els = elements(parse("{0000000, 000001, 000.5}"));
        assertAll(
                () -> assertEquals(3, els.size()),
                () -> assertEquals(0.0, numberAt(els, 0).getValue()),
                () -> assertEquals(1.0, numberAt(els, 1).getValue()),
                () -> assertEquals(0.5, numberAt(els, 2).getValue())
        );
    }

    @Test
    void identifiers() throws SetParserException {
        List<Element> els = elements(parse("{a, b, c}"));
        assertAll(
                () -> assertEquals(3, els.size()),
                () -> assertInstanceOf(IdentificatorElement.class, els.get(0)),
                () -> assertEquals("a", idfAt(els, 0).getValue())
        );
    }

    @Test
    void mixedTypes() throws SetParserException {
        List<Element> els = elements(parse("{1, a, \"hello\"}"));
        assertAll(
                () -> assertEquals(3, els.size()),
                () -> assertInstanceOf(NumberElement.class, els.get(0)),
                () -> assertInstanceOf(IdentificatorElement.class, els.get(1)),
                () -> assertInstanceOf(StringElement.class, els.get(2)),
                () -> assertEquals("hello", strAt(els, 2).getValue())
        );
    }

    @Test
    void emptyStringElement() throws SetParserException {
        List<Element> els = elements(parse("{\"\"}"));
        assertAll(
                () -> assertEquals(1, els.size()),
                () -> assertInstanceOf(StringElement.class, els.get(0)),
                () -> assertEquals("", strAt(els, 0).getValue())
        );
    }

    @Test
    void nestedSet() throws SetParserException {
        List<Element> els = elements(parse("{a, {b, c}, d}"));
        assertAll(
                () -> assertEquals(3, els.size()),
                () -> assertInstanceOf(IdentificatorElement.class, els.get(0)),
                () -> assertInstanceOf(ElementSet.class, els.get(1)),
                () -> assertInstanceOf(IdentificatorElement.class, els.get(2)),
                () -> assertEquals(2, elements(setAt(els, 1)).size()),
                () -> assertEquals("b", idfAt(elements(setAt(els, 1)), 0).getValue()),
                () -> assertEquals("c", idfAt(elements(setAt(els, 1)), 1).getValue())
        );
    }

    @Test
    void deepNested() throws SetParserException {
        List<Element> els = elements(parse("{{1, 2}, {3, {4, 5}}, 6}"));
        assertAll(
                () -> assertEquals(3, els.size()),
                () -> assertInstanceOf(ElementSet.class, els.get(0)),
                () -> assertInstanceOf(ElementSet.class, els.get(1)),
                () -> assertEquals(6.0, numberAt(els, 2).getValue()),
                () -> assertEquals(3.0, numberAt(elements(setAt(els, 1)), 0).getValue()),
                () -> assertInstanceOf(ElementSet.class, elements(setAt(els, 1)).get(1)),
                () -> assertEquals(2, elements(setAt(elements(setAt(els, 1)), 1)).size()),
                () -> assertEquals(4.0, numberAt(elements(setAt(elements(setAt(els, 1)), 1)), 0).getValue()),
                () -> assertEquals(5.0, numberAt(elements(setAt(elements(setAt(els, 1)), 1)), 1).getValue())
        );
    }

    @Test
    void deeplyNested() throws SetParserException {
        Statistic stat = Statistic.compute(parse("{a, {b, {c, {d}}}}"));
        assertAll(
                () -> assertEquals(4, stat.getAmountOfElements()),
                () -> assertEquals(3, stat.getAmountOfSubsets()),
                () -> assertEquals(3, stat.getDeepness())
        );
    }

    @Test
    void identifierWithDigits() throws SetParserException {
        List<Element> els = elements(parse("{abc123x}"));
        assertAll(
                () -> assertEquals(1, els.size()),
                () -> assertInstanceOf(IdentificatorElement.class, els.get(0)),
                () -> assertEquals("abc123x", idfAt(els, 0).getValue())
        );
    }

    @Test
    void singleNumber() throws SetParserException {
        List<Element> els = elements(parse("{42}"));
        assertAll(
                () -> assertEquals(1, els.size()),
                () -> assertEquals(42.0, numberAt(els, 0).getValue())
        );
    }

    @Test
    void singleString() throws SetParserException {
        List<Element> els = elements(parse("{\"abc\"}"));
        assertAll(
                () -> assertEquals(1, els.size()),
                () -> assertEquals("abc", strAt(els, 0).getValue())
        );
    }

    @Test
    void nullInput() {
        assertThrows(SetParserException.class, () -> parse(null));
    }

    @Test
    void emptyInput() {
        assertThrows(SetParserException.class, () -> parse(""));
    }

    @Test
    void blankInput() {
        assertThrows(SetParserException.class, () -> parse("   "));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{1, 2, 3",
            "1, 2, 3}",
            "{1, 2,}",
            "{,1}",
            "{1,,2}",
            "{1 2}",
            "{-1}",
            "{1.2.3}",
            "{1a}",
            "{abc.}",
            "{\"unclosed}",
            "{~}",
            "{<>}",
            "{1, {2, 3}",
            "{1, 2,}}",
            "{{}{}}",
            "{{{{}}}",
            "{@}",
            "{#}",
            "{$}",
            "{%}",
            "{^}",
            "{&}",
            "{*}",
            "{(}",
            "{)}",
            "{a_b}",
            "{a+b}",
            "{1+2}",
            "{1-2}",
            "{~}",
            "{`}",
            "{!}",
            "{/}",
            "{\\}",
            "{[]}",
            "{()}",
            "{1, 1, 2}",
            "{a, a}",
            "{\"s\", \"s\"}",
            "{1, 1.0}",
            "{{1}, {1}}",
            "{{a, b}, {a, b}}",
            "{{1, {2}}, {1, {2}}}",
            "{{}, {}}"
    })
    void invalidInput(String input) {
        assertThrows(SetParserException.class, () -> parse(input));
    }
}