package by.intechs.practice.romanoff.model;

public class StringElement implements Element {
    private String value;

    public StringElement(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return "\"" + value + "\"";
    }
}