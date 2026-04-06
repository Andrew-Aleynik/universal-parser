package com.andrewaleynik.universalparser;

import java.util.List;

public class Parser {
    private Analyzer analyzer;

    public Parser(Analyzer analyzer) {
        this.analyzer = analyzer;
    }

    public Structure parse(String content) {
        List<Structure> result = analyzer.analyze(content, 0);
        if (!result.isEmpty()) {
            return result.get(0);
        }
        return null;
    }
}
