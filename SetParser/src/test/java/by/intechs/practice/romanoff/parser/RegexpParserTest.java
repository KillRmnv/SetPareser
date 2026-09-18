package by.intechs.practice.romanoff.parser;

public class RegexpParserTest extends ParserContractTest {
    @Override
    protected IParser createParser() {
        return new RegexpParser();
    }
}