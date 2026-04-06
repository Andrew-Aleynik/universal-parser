package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;

public class Structure {
    public final int startIndex; // inclusive
    public final int endIndex; // exclusive
    public final List<Structure> children = new ArrayList<>();

    private Structure(int startIndex, int endIndex) {
        this.startIndex = startIndex;
        this.endIndex = endIndex;
    }

    public static Structure of(int startIndex, int endIndex) {
        if (startIndex < 0 || endIndex < 0) {
            throw new IllegalArgumentException("Indexes must be not negative");
        } else if (endIndex < startIndex) {
            throw new IllegalArgumentException("endIndex=" + endIndex + " is less than startIndex=" + startIndex);
        }
        return new Structure(startIndex, endIndex);
    }
}
