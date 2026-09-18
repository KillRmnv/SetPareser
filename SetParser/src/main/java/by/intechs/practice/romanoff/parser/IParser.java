package by.intechs.practice.romanoff.parser;

import by.intechs.practice.romanoff.SetParserException;
import by.intechs.practice.romanoff.model.ElementSet;

public interface IParser {
    ElementSet parse(String setString) throws SetParserException;
}
