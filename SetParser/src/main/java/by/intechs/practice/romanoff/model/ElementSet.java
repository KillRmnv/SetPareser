package by.intechs.practice.romanoff.model;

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
}