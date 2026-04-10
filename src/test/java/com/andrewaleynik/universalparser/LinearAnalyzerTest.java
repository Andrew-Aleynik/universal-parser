package com.andrewaleynik.universalparser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LinearAnalyzerTest {

    @Test
    @DisplayName("Should find single match in content")
    void shouldFindSingleMatch() {
        LinearAnalyzer analyzer = new LinearAnalyzer("some", "[A-Za-z]+", "[A-Za-z]+");
        List<Structure> result = analyzer.analyze("abc123def", 0);
        assertEquals(1, result.size());
        Structure structure = result.get(0);
        assertEquals(0, structure.startIndex);
        assertEquals(3, structure.endPrefixIndex);
        assertEquals(6, structure.endBodyIndex);
        assertEquals(9, structure.endIndex);
        assertTrue(structure.children.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list when no match found")
    void shouldReturnEmptyWhenNoMatch() {
        LinearAnalyzer analyzer = new LinearAnalyzer("some", "[A-Za-z]+", "[A-Za-z]+");
        List<Structure> result = analyzer.analyze("abcdef", 0);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find match with children structures")
    void shouldFindMatchWithChildren() {
        LinearAnalyzer parent = new LinearAnalyzer("some", "\\(", "\\)");
        LinearAnalyzer child = new LinearAnalyzer("some_child", "[A-Za-z]+", "[A-Za-z]+");
        parent.addChildAnalyzer(child);

        List<Structure> result = parent.analyze("(abc123def)", 0);

        assertEquals(1, result.size());
        Structure parentStructure = result.get(0);
        assertEquals(0, parentStructure.startIndex);
        assertEquals(1, parentStructure.endPrefixIndex);
        assertEquals(10, parentStructure.endBodyIndex);
        assertEquals(11, parentStructure.endIndex);

        Structure childStructure = parentStructure.children.get(0);
        assertEquals(1, childStructure.startIndex);
        assertEquals(4, childStructure.endPrefixIndex);
        assertEquals(7, childStructure.endBodyIndex);
        assertEquals(10, childStructure.endIndex);
    }

    @Test
    @DisplayName("Should handle regex correctly")
    void shouldHandleRegex() {
        LinearAnalyzer analyzer = new LinearAnalyzer("some", "^", "$");
        List<Structure> result = analyzer.analyze("name:123", 0);

        assertEquals(1, result.size());
        Structure structure = result.get(0);
        assertEquals(0, structure.startIndex);
        assertEquals(0, structure.endPrefixIndex);
        assertEquals(8, structure.endBodyIndex);
        assertEquals(8, structure.endIndex);
    }

    @Test
    @DisplayName("Should work with complex regex patterns")
    void shouldWorkWithComplexRegex() {
        LinearAnalyzer analyzer = new LinearAnalyzer("some", "<[^>]+>", "<[^>]+>");
        List<Structure> result = analyzer.analyze("<tag>content</tag>", 0);

        assertEquals(1, result.size());
        Structure structure = result.get(0);
        assertEquals(0, structure.startIndex);
        assertEquals(5, structure.endPrefixIndex);
        assertEquals(12, structure.endBodyIndex);
        assertEquals(18, structure.endIndex);
    }
}