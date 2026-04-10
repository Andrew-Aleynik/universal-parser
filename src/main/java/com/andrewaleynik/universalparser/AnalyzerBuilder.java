package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AnalyzerBuilder {
    private final List<Analyzer> analyzers = new ArrayList<>();

    public AnalyzerBuilder addLinear(
            String name,
            String prefixRegex,
            String postfixRegex,
            String balanceLeftRegex,
            String balanceRightRegex,
            Consumer<AnalyzerBuilder> childrenBuilder) {
        LinearAnalyzer analyzer = new LinearAnalyzer(
                name, prefixRegex, postfixRegex, balanceLeftRegex, balanceRightRegex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public AnalyzerBuilder addLinear(
            String name,
            String prefixRegex,
            String postfixRegex,
            Consumer<AnalyzerBuilder> childrenBuilder) {
        LinearAnalyzer analyzer = new LinearAnalyzer(name, prefixRegex, postfixRegex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public AnalyzerBuilder addRepeatable(
            String name,
            String prefixRegex,
            String postfixRegex,
            String balanceLeftRegex,
            String balanceRightRegex,
            Consumer<AnalyzerBuilder> childrenBuilder) {
        RepeatableAnalyzer analyzer = new RepeatableAnalyzer(
                name, prefixRegex, postfixRegex, balanceLeftRegex, balanceRightRegex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public AnalyzerBuilder addRepeatable(
            String name,
            String prefixRegex,
            String postfixRegex,
            Consumer<AnalyzerBuilder> childrenBuilder) {
        RepeatableAnalyzer analyzer = new RepeatableAnalyzer(name, prefixRegex, postfixRegex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public AnalyzerBuilder addRecursive(
            String name,
            String prefixRegex,
            String postfixRegex,
            String balanceLeftRegex,
            String balanceRightRegex,
            Consumer<AnalyzerBuilder> childrenBuilder) {
        RecursiveAnalyzer analyzer = new RecursiveAnalyzer(
                name, prefixRegex, postfixRegex, balanceLeftRegex, balanceRightRegex);
        AnalyzerBuilder childBuilder = new AnalyzerBuilder();
        childrenBuilder.accept(childBuilder);
        childBuilder.build().forEach(analyzer::addChildAnalyzer);
        analyzers.add(analyzer);
        return this;
    }

    public AnalyzerBuilder addRecursive(
            String name,
            String prefixRegex,
            String postfixRegex,
            Consumer<AnalyzerBuilder> childrenBuilder) {
        RecursiveAnalyzer analyzer = new RecursiveAnalyzer(name, prefixRegex, postfixRegex);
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