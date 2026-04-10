package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class Structure {
    public final String name;
    public int startIndex;
    public int endPrefixIndex;
    public int endBodyIndex;
    public int endIndex;
    public Structure parent;
    public final List<Structure> children = new ArrayList<>();

    private Structure(String name, Structure parent) {
        this.name = name;
        this.parent = parent;
    }

    public static Structure of(String name, Structure parent) {
        return new Structure(name, parent);
    }

    public static Structure of(String name) {
        return new Structure(name, null);
    }

    public void addChild(Structure child) {
        child.parent = this;
        this.children.add(child);
    }

    public void addChildren(List<Structure> children) {
        children.forEach(child -> child.parent = this);
        this.children.addAll(children);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Structure structure = (Structure) o;

        if (startIndex != structure.startIndex) return false;
        if (endPrefixIndex != structure.endPrefixIndex) return false;
        if (endBodyIndex != structure.endBodyIndex) return false;
        if (endIndex != structure.endIndex) return false;
        return name.equals(structure.name);
    }

    @Override
    public int hashCode() {
        int result = name.hashCode();
        result = 31 * result + startIndex;
        result = 31 * result + endPrefixIndex;
        result = 31 * result + endBodyIndex;
        result = 31 * result + endIndex;
        return result;
    }

    @Override
    public String toString() {
        return new StringJoiner(", ", "Structure(", ")")
                .add(name)
                .add(new StringJoiner(":")
                        .add(String.valueOf(startIndex))
                        .add(String.valueOf(endPrefixIndex))
                        .add(String.valueOf(endBodyIndex))
                        .add(String.valueOf(endIndex))
                        .toString()
                )
                .toString();
    }
}
