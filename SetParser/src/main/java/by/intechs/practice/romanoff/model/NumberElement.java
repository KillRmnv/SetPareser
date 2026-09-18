package by.intechs.practice.romanoff.model;

public class NumberElement implements Element {
    private double value;

    public NumberElement(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}