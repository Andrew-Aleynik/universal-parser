package com.andrewaleynik.universalparser;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    @Test
    @DisplayName("Should parse single structure successfully")
    void shouldParseSingleStructure() {
        LinearAnalyzer analyzer = new LinearAnalyzer("\\d+");
        Parser parser = new Parser(analyzer);

        Structure result = parser.parse("abc123def");

        assertNotNull(result);
        assertEquals(3, result.startIndex);
        assertEquals(6, result.endIndex);
        assertTrue(result.children.isEmpty());
    }

    @Test
    @DisplayName("Should return null when no structure found")
    void shouldReturnNullWhenNoStructure() {
        LinearAnalyzer analyzer = new LinearAnalyzer("\\d+");
        Parser parser = new Parser(analyzer);

        Structure result = parser.parse("abcdef");

        assertNull(result);
    }

    @Test
    @DisplayName("Should parse complex nested structures")
    void shouldParseComplexNestedStructures() {
        LinearAnalyzer objectAnalyzer = new LinearAnalyzer("\\{[^\\}]*\\}");
        LinearAnalyzer stringAnalyzer = new LinearAnalyzer("\"[^\"]*\""); // "[^"]
        LinearAnalyzer numberAnalyzer = new LinearAnalyzer("\\d+");

        objectAnalyzer.addChildAnalyzer(stringAnalyzer);
        objectAnalyzer.addChildAnalyzer(numberAnalyzer);

        Parser parser = new Parser(objectAnalyzer);
        Structure result = parser.parse("{\"name\":\"John\",\"age\":30}");

        assertNotNull(result);
        assertEquals(0, result.startIndex);
        assertEquals(24, result.endIndex);
        assertEquals(2, result.children.size());
    }

    @Test
    @DisplayName("Should parse multiple structures but return first")
    void shouldParseMultipleButReturnFirst() {
        RepeatableAnalyzer analyzer = new RepeatableAnalyzer("\\d+");
        Parser parser = new Parser(analyzer);

        Structure result = parser.parse("123 456 789");

        assertNotNull(result);
        assertEquals(0, result.startIndex);
        assertEquals(3, result.endIndex);
    }
}