package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RepeatableAnalyzer extends AbstractAnalyzer {
    protected RepeatableAnalyzer(String name, String prefixRegex, String postfixRegex) throws PatternSyntaxException {
        super(name, prefixRegex, postfixRegex);
    }

    protected RepeatableAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern) {
        super(name, prefixPattern, postfixPattern);
    }

    protected RepeatableAnalyzer(String name, String prefixRegex, String postfixRegex, String balanceRegexLeft, String balanceRegexRight) throws PatternSyntaxException {
        super(name, prefixRegex, postfixRegex, balanceRegexLeft, balanceRegexRight);
    }

    protected RepeatableAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern, Pattern balancePatternLeft, Pattern balancePatternRight) {
        super(name, prefixPattern, postfixPattern, balancePatternLeft, balancePatternRight);
    }

    @Override
    public List<Structure> analyze(String content, int contentOffset) {
        List<Structure> structures = new ArrayList<>();
        Structure structure = findStructure(content, contentOffset);
        while (structure != null) {
            String innerContent = content.substring(structure.endPrefixIndex - contentOffset,
                    structure.endBodyIndex - contentOffset);
            for (Analyzer analyzer : childAnalyzers) {
                List<Structure> childStructures = analyzer.analyze(innerContent, structure.endPrefixIndex);
                structure.addChildren(childStructures);
            }
            structures.add(structure);
            structure = findStructure(content.substring(structure.endPrefixIndex - contentOffset),
                    structure.endPrefixIndex);
        }
        return structures;
    }
}
