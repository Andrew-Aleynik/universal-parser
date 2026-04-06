package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AnalyzerBuilder {
    private final List<Analyzer> analyzers = new ArrayList<>();

    public AnalyzerBuilder addLinear(String regex, Consumer<AnalyzerBuilder> childrenBuilder) {
        LinearAnalyzer analyzer = new LinearAnalyzer(regex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public AnalyzerBuilder addRepeatable(String regex, Consumer<AnalyzerBuilder> childrenBuilder) {
        RepeatableAnalyzer analyzer = new RepeatableAnalyzer(regex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public AnalyzerBuilder addRecursive(String regex, Consumer<AnalyzerBuilder> childrenBuilder) {
        RecursiveAnalyzer analyzer = new RecursiveAnalyzer(regex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public List<Analyzer> build() {
        return analyzers;
    }
}