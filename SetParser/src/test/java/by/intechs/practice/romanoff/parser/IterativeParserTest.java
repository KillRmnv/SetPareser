package by.intechs.practice.romanoff.parser;

public class IterativeParserTest extends ParserContractTest {
    @Override
    protected IParser createParser() {
        return new IterativeParser();
    }
}