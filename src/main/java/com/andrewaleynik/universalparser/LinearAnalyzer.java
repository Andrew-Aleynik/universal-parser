package com.andrewaleynik.universalparser;

import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class LinearAnalyzer extends AbstractAnalyzer {

    protected LinearAnalyzer(String name, String prefixRegex, String postfixRegex) throws PatternSyntaxException {
        super(name, prefixRegex, postfixRegex);
    }

    protected LinearAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern) {
        super(name, prefixPattern, postfixPattern);
    }

    protected LinearAnalyzer(String name, String prefixRegex, String postfixRegex, String balanceRegexLeft, String balanceRegexRight) throws PatternSyntaxException {
        super(name, prefixRegex, postfixRegex, balanceRegexLeft, balanceRegexRight);
    }

    protected LinearAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern, Pattern balancePatternLeft, Pattern balancePatternRight) {
        super(name, prefixPattern, postfixPattern, balancePatternLeft, balancePatternRight);
    }

    @Override
    public List<Structure> analyze(String content, int contentOffset) {
        Structure structure = findStructure(content, contentOffset);
        if (structure == null) {
            return Collections.emptyList();
        }
        String innerContent = content.substring(structure.endPrefixIndex - contentOffset,
                structure.endBodyIndex - contentOffset);
        for (Analyzer analyzer : childAnalyzers) {
            List<Structure> childStructures =
                    analyzer.analyze(innerContent, structure.endPrefixIndex);
            structure.addChildren(childStructures);
        }
        return List.of(structure);
    }
}
