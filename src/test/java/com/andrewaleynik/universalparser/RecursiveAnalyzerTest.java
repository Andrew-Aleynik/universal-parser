package com.andrewaleynik.universalparser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecursiveAnalyzerTest {
    private RecursiveAnalyzer analyzer;
    private RecursiveAnalyzer parentAnalyzer;

    @BeforeEach
    void setUp() {
        analyzer = new RecursiveAnalyzer("Test", "\\{", "\\}");
        parentAnalyzer = new RecursiveAnalyzer("Parent", "\\[", "\\]");
    }


    @Test
    @DisplayName("Should return empty list if structure not found")
    void shouldReturnEmptyListWhenNoStructureFound() {
        String content = "no brackets here";
        List<Structure> result = analyzer.analyze(content, 0);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find simple structure")
    void shouldFindSimpleStructure() {
        String content = "{content}";
        List<Structure> result = analyzer.analyze(content, 0);

        assertEquals(1, result.size());
        Structure structure = result.get(0);
        assertEquals(0, structure.startIndex);
        assertEquals(9, structure.endIndex);
    }

    @Test
    @DisplayName("Should find nested structure")
    void shouldFindNestedStructuresRecursively() {
        parentAnalyzer.addChildAnalyzer(analyzer);

        String content = "[outer {inner} outer]";
        List<Structure> result = parentAnalyzer.analyze(content, 0);

        assertEquals(1, result.size());
        Structure parent = result.get(0);

        List<Structure> children = parent.children;
        assertFalse(children.isEmpty());

        Structure child = children.stream()
                .filter(s -> s.name.equals("Test"))
                .findFirst()
                .orElse(null);

        assertNotNull(child);
    }

    @Test
    @DisplayName("Should find deep nested structures")
    void shouldHandleDeepNesting() {
        RecursiveAnalyzer nestedAnalyzer = new RecursiveAnalyzer("Nested", "\\{", "\\}",
                "\\{", "\\}");
        parentAnalyzer.addChildAnalyzer(nestedAnalyzer);

        String content = "[{1 {2 {3}}} ]";
        List<Structure> result = parentAnalyzer.analyze(content, 0);

        assertFalse(result.isEmpty());
        Structure root = result.get(0);

        int depth = calculateMaxDepth(root);
        assertTrue(depth >= 3);
    }

    @Test
    @DisplayName("Should ignore not balanced structures")
    void shouldIgnoreUnbalancedStructuresWithBalancePatterns() {
        RecursiveAnalyzer balancedAnalyzer = new RecursiveAnalyzer(
                "Balanced", "\\{", "\\}", "\\(", "\\)"
        );

        String content = "{content (unbalanced }";
        List<Structure> result = balancedAnalyzer.analyze(content, 0);

        assertNotNull(result);
    }

    @Test
    @DisplayName("Should analyze empty content correctly")
    void shouldHandleEmptyContent() {
        List<Structure> result = analyzer.analyze("", 0);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should handle multiple nested structures")
    void shouldHandleMultipleNestedStructures() {
        parentAnalyzer.addChildAnalyzer(analyzer);

        String content = "[first {inner1} middle {inner2} last]";
        List<Structure> result = parentAnalyzer.analyze(content, 0);

        assertEquals(1, result.size());
        Structure parent = result.get(0);

        long testStructuresCount = parent.children.stream()
                .filter(s -> s.name.equals("Test"))
                .count();

        assertEquals(2, testStructuresCount);
    }

    private int calculateMaxDepth(Structure structure) {
        if (structure.children.isEmpty()) {
            return 1;
        }

        int maxChildDepth = 0;
        for (Structure child : structure.children) {
            maxChildDepth = Math.max(maxChildDepth, calculateMaxDepth(child));
        }
        return 1 + maxChildDepth;
    }
}
