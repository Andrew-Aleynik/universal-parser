package com.andrewaleynik.universalparser;

import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class LinearAnalyzer extends AbstractAnalyzer {
    public LinearAnalyzer(String regex) throws PatternSyntaxException {
        super(regex);
    }

    public LinearAnalyzer(Pattern pattern) {
        super(pattern);
    }

    @Override
    public List<Structure> analyze(String content, int contentOffset) {
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            int startIndex = matcher.start();
            int endIndex = matcher.end();
            Structure structure = Structure.of(startIndex + contentOffset, endIndex + contentOffset);
            for (Analyzer analyzer : childAnalyzers) {
                List<Structure> childStructures =
                        analyzer.analyze(content.substring(startIndex, endIndex), startIndex + contentOffset);
                structure.children.addAll(childStructures);
            }
            return List.of(structure);
        }
        return Collections.emptyList();
    }
}
