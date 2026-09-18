package by.intechs.practice.romanoff.model;

import by.intechs.practice.romanoff.parser.IParser;
import by.intechs.practice.romanoff.parser.RegexpParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatisticTest {

    private final IParser parser = new RegexpParser();

    private Statistic compute(String input) throws Exception {
        return Statistic.compute(parser.parse(input));
    }

    @Test
    void emptySet() throws Exception {
        Statistic s = compute("{}");
        assertAll(
                () -> assertEquals(0, s.getAmountOfElements()),
                () -> assertEquals(0, s.getAmountOfSubsets()),
                () -> assertEquals(0, s.getDeepness()),
                () -> assertEquals(0, s.getAmountOfNumbers()),
                () -> assertEquals(0, s.getAmountOfIdentificators()),
                () -> assertEquals(0, s.getAmountOfSets()),
                () -> assertEquals(0, s.getAmountOfStrings())
        );
    }

    @Test
    void nestedEmptySet() throws Exception {
        Statistic s = compute("{{}}");
        assertAll(
                () -> assertEquals(0, s.getAmountOfElements()),
                () -> assertEquals(1, s.getAmountOfSubsets()),
                () -> assertEquals(1, s.getDeepness()),
                () -> assertEquals(0, s.getAmountOfNumbers()),
                () -> assertEquals(1, s.getAmountOfSets())
        );
    }

    @Test
    void emptySetMixedWithElements() throws Exception {
        Statistic s = compute("{a, {}, {1}}");
        assertAll(
                () -> assertEquals(2, s.getAmountOfElements()),
                () -> assertEquals(2, s.getAmountOfSubsets()),
                () -> assertEquals(1, s.getDeepness()),
                () -> assertEquals(1, s.getAmountOfNumbers()),
                () -> assertEquals(1, s.getAmountOfIdentificators()),
                () -> assertEquals(2, s.getAmountOfSets())
        );
    }

    @Test
    void flatNumbers() throws Exception {
        Statistic s = compute("{1, 2, 3}");
        assertAll(
                () -> assertEquals(3, s.getAmountOfElements()),
                () -> assertEquals(0, s.getAmountOfSubsets()),
                () -> assertEquals(0, s.getDeepness()),
                () -> assertEquals(3, s.getAmountOfNumbers()),
                () -> assertEquals(0, s.getAmountOfIdentificators()),
                () -> assertEquals(0, s.getAmountOfSets())
        );
    }

    @Test
    void nestedSets() throws Exception {
        Statistic s = compute("{a, {b, c}, d}");
        assertAll(
                () -> assertEquals(4, s.getAmountOfElements()),
                () -> assertEquals(1, s.getAmountOfSubsets()),
                () -> assertEquals(1, s.getDeepness()),
                () -> assertEquals(0, s.getAmountOfNumbers()),
                () -> assertEquals(4, s.getAmountOfIdentificators()),
                () -> assertEquals(1, s.getAmountOfSets())
        );
    }

    @Test
    void deepNested() throws Exception {
        Statistic s = compute("{{1, 2}, {3, {4, 5}}, 6}");
        assertAll(
                () -> assertEquals(6, s.getAmountOfElements()),
                () -> assertEquals(3, s.getAmountOfSubsets()),
                () -> assertEquals(2, s.getDeepness()),
                () -> assertEquals(6, s.getAmountOfNumbers()),
                () -> assertEquals(3, s.getAmountOfSets())
        );
    }

    @Test
    void mixedTypes() throws Exception {
        Statistic s = compute("{1, a, \"s\", {2}}");
        assertAll(
                () -> assertEquals(4, s.getAmountOfElements()),
                () -> assertEquals(1, s.getAmountOfSubsets()),
                () -> assertEquals(1, s.getDeepness()),
                () -> assertEquals(2, s.getAmountOfNumbers()),
                () -> assertEquals(1, s.getAmountOfIdentificators()),
                () -> assertEquals(1, s.getAmountOfStrings()),
                () -> assertEquals(1, s.getAmountOfSets())
        );
    }

    @Test
    void stringsCounted() throws Exception {
        Statistic s = compute("{\"hello\", \"world\"}");
        assertAll(
                () -> assertEquals(2, s.getAmountOfElements()),
                () -> assertEquals(2, s.getAmountOfStrings())
        );
    }
}