package by.intechs.practice.romanoff.model;

import java.util.Objects;
import java.util.Set;

public class ElementSet implements Element {
    private Set<Element> setOfElements;

    public ElementSet(Set<Element> setOfElements) {
        this.setOfElements = setOfElements;
    }

    public Set<Element> getSetOfElements() {
        return setOfElements;
    }

    @Override
    public String toString() {
        return "Set";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ElementSet that = (ElementSet) o;
        return Objects.equals(that.setOfElements, setOfElements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(setOfElements);
    }
}