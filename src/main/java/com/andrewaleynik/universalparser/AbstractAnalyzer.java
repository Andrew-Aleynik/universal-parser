package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public abstract class AbstractAnalyzer implements Analyzer {
    protected final Pattern pattern;
    protected List<Analyzer> childAnalyzers = new ArrayList<>();

    protected AbstractAnalyzer(String regex) throws PatternSyntaxException {
        this.pattern = Pattern.compile(regex);
    }

    protected AbstractAnalyzer(Pattern pattern) {
        this.pattern = pattern;
    }

    public void addChildAnalyzer(Analyzer analyzer) {
        childAnalyzers.add(analyzer);
    }
}
