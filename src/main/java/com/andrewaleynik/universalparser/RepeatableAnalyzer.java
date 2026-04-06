package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RepeatableAnalyzer extends AbstractAnalyzer {
    protected RepeatableAnalyzer(String regex) throws PatternSyntaxException {
        super(regex);
    }

    protected RepeatableAnalyzer(Pattern pattern) {
        super(pattern);
    }

    @Override
    public List<Structure> analyze(String content, int contentOffset) {
        List<Structure> structures = new ArrayList<>();
        Matcher matcher = pattern.matcher(content);
        while (matcher.find()) {
            int startIndex = matcher.start();
            int endIndex = matcher.end();
            Structure structure = Structure.of(startIndex + contentOffset, endIndex + contentOffset);
            structures.add(structure);
            for (Analyzer analyzer : childAnalyzers) {
                structure.children.addAll(
                        analyzer.analyze(content.substring(startIndex, endIndex), startIndex + contentOffset)
                );
            }
        }
        return structures;
    }
}
