package by.intechs.practice.romanoff.model;

public class IdentificatorElement implements Element {
    private String value;

    public IdentificatorElement(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}