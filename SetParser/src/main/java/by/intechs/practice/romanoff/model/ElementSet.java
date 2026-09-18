package by.intechs.practice.romanoff.model;

import java.util.ArrayList;
import java.util.List;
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
        StringBuilder sb = new StringBuilder("Set");
        appendChildren(sb, this, "");
        return sb.toString();
    }

    private static void appendChildren(StringBuilder sb, ElementSet set, String prefix) {
        List<Element> children = new ArrayList<>(set.setOfElements);
        for (int i = 0; i < children.size(); i++) {
            Element element = children.get(i);
            boolean last = i == children.size() - 1;
            sb.append('\n')
                    .append(prefix)
                    .append(last ? "└── " : "├── ");
            if (element instanceof ElementSet childSet) {
                sb.append("Set");
                appendChildren(sb, childSet, prefix + (last ? "    " : "│   "));
            } else {
                sb.append(element);
            }
        }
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