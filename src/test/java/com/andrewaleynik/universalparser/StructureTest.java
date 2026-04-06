package com.andrewaleynik.universalparser;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StructureTest {

    @Test
    void shouldCreateStructureWithCorrectIndices() {
        Structure structure = Structure.of(5, 10);
        assertEquals(5, structure.startIndex);
        assertEquals(10, structure.endIndex);
        assertTrue(structure.children.isEmpty());
    }

    @Test
    void shouldCreateStructureWithZeroIndices() {
        Structure structure = Structure.of(0, 0);
        assertEquals(0, structure.startIndex);
        assertEquals(0, structure.endIndex);
    }

    @Test
    void shouldCreateStructureWithNegativeIndices() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> Structure.of(-5, -2));
    }
}