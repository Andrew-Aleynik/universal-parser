package com.andrewaleynik.universalparser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class IntegrationParserTest {

    private AnalyzerBuilder builder;

    @BeforeEach
    void setUp() {
        builder = new AnalyzerBuilder();
    }

    @Test
    @DisplayName("Should build and parse complex HTML-like structure")
    void shouldParseHtmlLikeStructure() {
        List<Analyzer> analyzers = builder
                .addLinear("<div[^>]*>.*?</div>", childBuilder ->
                        childBuilder
                                .addRepeatable("<p[^>]*>.*?</p>", pBuilder ->
                                        pBuilder.addLinear("\\w+", empty -> {})
                                )
                )
                .build();

        Analyzer mainAnalyzer = analyzers.get(0);
        String html = "<div><p>Hello</p><p>World</p></div>";

        List<Structure> result = mainAnalyzer.analyze(html, 0);

        assertEquals(1, result.size());
        Structure divStructure = result.get(0);
        assertEquals(0, divStructure.startIndex);
        assertEquals(35, divStructure.endIndex);
        assertEquals(2, divStructure.children.size());
    }

    @Test
    @DisplayName("Should parse nested recursive structures")
    void shouldParseNestedRecursiveStructures() {
        List<Analyzer> analyzers = builder
                .addRecursive("\\(.*\\)" , empty -> {})
                .build();

        Analyzer mainAnalyzer = analyzers.get(0);
        String nestedParens = "(a(b(c)d)e)";

        List<Structure> result = mainAnalyzer.analyze(nestedParens, 0);

        assertFalse(result.isEmpty());

        assertTrue(result.get(0).children.get(0).children.size() > 0);
    }

    @Test
    @DisplayName("Should handle mixed analyzer types")
    void shouldHandleMixedAnalyzerTypes() {
        List<Analyzer> analyzers = builder
                .addLinear("<root>.*?</root>", rootBuilder ->
                        rootBuilder
                                .addRepeatable("<item>.*?</item>", itemBuilder ->
                                        itemBuilder.addLinear("\\d+", empty -> {})
                                )
                                .addLinear("<footer>.*?</footer>", footerBuilder ->
                                        footerBuilder.addLinear("\\w+", empty -> {})
                                )
                )
                .build();

        Analyzer mainAnalyzer = analyzers.get(0);
        String xml = "<kl><root><item>123</item><item>456</item><footer>end</footer></root>";

        List<Structure> result = mainAnalyzer.analyze(xml, 0);

        assertEquals(1, result.size());
        Structure root = result.get(0);
        // Should have both repeatable items and linear footer
        assertEquals(3, root.children.size());
    }
}