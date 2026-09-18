package by.intechs.practice.romanoff.model;

import java.util.Set;

public final class Statistic {
    private final int amountOfElements;
    private final int amountOfSubsets;
    private final int deepness;
    private final int amountOfNumbers;
    private final int amountOfIdentificators;
    private final int amountOfSets;
    private final int amountOfStrings;

    public Statistic(int amountOfElements, int amountOfSubsets, int deepness,
                     int amountOfNumbers, int amountOfIdentificators,
                     int amountOfSets, int amountOfStrings) {
        this.amountOfElements = amountOfElements;
        this.amountOfSubsets = amountOfSubsets;
        this.deepness = deepness;
        this.amountOfNumbers = amountOfNumbers;
        this.amountOfIdentificators = amountOfIdentificators;
        this.amountOfSets = amountOfSets;
        this.amountOfStrings = amountOfStrings;
    }

    public int getAmountOfElements() { return amountOfElements; }
    public int getAmountOfSubsets() { return amountOfSubsets; }
    public int getDeepness() { return deepness; }
    public int getAmountOfNumbers() { return amountOfNumbers; }
    public int getAmountOfIdentificators() { return amountOfIdentificators; }
    public int getAmountOfSets() { return amountOfSets; }
    public int getAmountOfStrings() { return amountOfStrings; }

    public static Statistic compute(ElementSet root) {
        int[] counts = new int[7];
        traverse(root, 0, counts, true);
        return new Statistic(counts[0], counts[1], counts[2],
                counts[3], counts[4], counts[5], counts[6]);
    }

    private static void traverse(ElementSet set, int depth, int[] counts, boolean isRoot) {
        int maxDepth = depth;
        for (Element el : set.getSetOfElements()) {
            if (el instanceof ElementSet child) {
                counts[1]++;
                traverse(child, depth + 1, counts, false);
                if (counts[2] > maxDepth) maxDepth = counts[2];
            } else {
                counts[0]++;
                if (el instanceof NumberElement) counts[3]++;
                else if (el instanceof IdentificatorElement) counts[4]++;
                else if (el instanceof StringElement) counts[6]++;
            }
        }
        if (maxDepth > counts[2]) counts[2] = maxDepth;
        if (!isRoot) counts[5]++;
    }
}