package com.andrewaleynik.universalparser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepeatableAnalyzerTest {

    @Test
    @DisplayName("Should find multiple matches in content")
    void shouldFindMultipleMatches() {
        RepeatableAnalyzer analyzer =
                new RepeatableAnalyzer("some", "[A-Za-z]+", "[A-Za-z]+");
        List<Structure> result = analyzer.analyze("abc123def456ghi789jkl", 0);

        assertEquals(3, result.size());
        assertEquals(0, result.get(0).startIndex);
        assertEquals(3, result.get(0).endPrefixIndex);
        assertEquals(6, result.get(0).endBodyIndex);
        assertEquals(9, result.get(0).endIndex);

        assertEquals(6, result.get(1).startIndex);
        assertEquals(9, result.get(1).endPrefixIndex);
        assertEquals(12, result.get(1).endBodyIndex);
        assertEquals(15, result.get(1).endIndex);

        assertEquals(12, result.get(2).startIndex);
        assertEquals(15, result.get(2).endPrefixIndex);
        assertEquals(18, result.get(2).endBodyIndex);
        assertEquals(21, result.get(2).endIndex);
    }

    @Test
    @DisplayName("Should return empty list when no matches found")
    void shouldReturnEmptyWhenNoMatches() {
        RepeatableAnalyzer analyzer = new RepeatableAnalyzer("some", "[A-Za-z]+", "[A-Za-z]+");
        List<Structure> result = analyzer.analyze("abcdef", 0);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should find matches with children structures")
    void shouldFindMatchesWithChildren() {
        RepeatableAnalyzer parent = new RepeatableAnalyzer("some", "\\[", "\\]",
                "\\[", "\\]");
        LinearAnalyzer child = new LinearAnalyzer("some_child", "^", "$");
        parent.addChildAnalyzer(child);

        List<Structure> result = parent.analyze("[123][456][789]", 0);

        assertEquals(3, result.size());

        Structure first = result.get(0);
        assertEquals(0, first.startIndex);
        assertEquals(5, first.endIndex);
        assertEquals(1, first.children.size());
        assertEquals(1, first.children.get(0).startIndex);
        assertEquals(4, first.children.get(0).endIndex);

        Structure second = result.get(1);
        assertEquals(5, second.startIndex);
        assertEquals(10, second.endIndex);

        Structure third = result.get(2);
        assertEquals(10, third.startIndex);
        assertEquals(15, third.endIndex);
    }

    @Test
    @DisplayName("Should handle overlapping matches correctly")
    void shouldHandleOverlappingMatches() {
        RepeatableAnalyzer analyzer = new RepeatableAnalyzer("some", "\\w{3}", "");
        List<Structure> result = analyzer.analyze("abcdefghij", 0);

        assertEquals(3, result.size());
        assertEquals(0, result.get(0).startIndex);
        assertEquals(3, result.get(0).endIndex);
        assertEquals(3, result.get(1).startIndex);
        assertEquals(6, result.get(1).endIndex);
        assertEquals(6, result.get(2).startIndex);
        assertEquals(9, result.get(2).endIndex);
    }
}