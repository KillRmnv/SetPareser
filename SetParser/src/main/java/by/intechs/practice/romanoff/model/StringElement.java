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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StringElement that = (StringElement) o;
        return java.util.Objects.equals(that.value, value);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(value);
    }
}