package com.andrewaleynik.universalparser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LinearAnalyzerTest {

    @Test
    @DisplayName("Should find single match in content")
    void shouldFindSingleMatch() {
        LinearAnalyzer analyzer = new LinearAnalyzer("\\d+");
        List<Structure> result = analyzer.analyze("abc123def", 0);

        assertEquals(1, result.size());
        Structure structure = result.get(0);
        assertEquals(3, structure.startIndex);
        assertEquals(6, structure.endIndex);
        assertTrue(structure.children.isEmpty());
    }

    @Test
    @DisplayName("Should return empty list when no match found")
    void shouldReturnEmptyWhenNoMatch() {
        LinearAnalyzer analyzer = new LinearAnalyzer("\\d+");
        List<Structure> result = analyzer.analyze("abcdef", 0);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find match with children structures")
    void shouldFindMatchWithChildren() {
        LinearAnalyzer parent = new LinearAnalyzer("\\(.*\\)");
        LinearAnalyzer child = new LinearAnalyzer("\\d+");
        parent.addChildAnalyzer(child);

        List<Structure> result = parent.analyze("(abc123def456)", 0);

        assertEquals(1, result.size());
        Structure parentStructure = result.get(0);
        assertEquals(0, parentStructure.startIndex);
        assertEquals(14, parentStructure.endIndex);
        assertEquals(1, parentStructure.children.size());

        Structure childStructure = parentStructure.children.get(0);
        assertEquals(4, childStructure.startIndex);
        assertEquals(7, childStructure.endIndex);
    }

    @Test
    @DisplayName("Should handle regex with groups correctly")
    void shouldHandleRegexWithGroups() {
        LinearAnalyzer analyzer = new LinearAnalyzer("(\\w+):(\\d+)");
        List<Structure> result = analyzer.analyze("name:123", 0);

        assertEquals(1, result.size());
        Structure structure = result.get(0);
        assertEquals(0, structure.startIndex);
        assertEquals(8, structure.endIndex);
    }

    @Test
    @DisplayName("Should work with complex regex patterns")
    void shouldWorkWithComplexRegex() {
        LinearAnalyzer analyzer = new LinearAnalyzer("<[^>]+>");
        List<Structure> result = analyzer.analyze("<tag>content</tag>", 0);

        assertEquals(1, result.size());
        Structure structure = result.get(0);
        assertEquals(0, structure.startIndex);
        assertEquals(5, structure.endIndex);
    }
}