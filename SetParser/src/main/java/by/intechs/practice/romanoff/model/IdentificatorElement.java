package by.intechs.practice.romanoff.model;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        IdentificatorElement that = (IdentificatorElement) o;
        return Objects.equals(that.value, value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}