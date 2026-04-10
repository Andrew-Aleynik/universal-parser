package com.andrewaleynik.universalparser;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public abstract class AbstractAnalyzer implements Analyzer {
    protected final String name;
    protected final Pattern prefixPattern;
    protected final Pattern postfixPattern;
    protected final boolean balance;
    protected Pattern balancePatternLeft;
    protected Pattern balancePatternRight;
    protected List<Analyzer> childAnalyzers = new ArrayList<>();

    protected AbstractAnalyzer(String name, String prefixRegex, String postfixRegex) throws PatternSyntaxException {
        this.name = name;
        prefixPattern = Pattern.compile(prefixRegex);
        postfixPattern = Pattern.compile(postfixRegex);
        balance = false;
    }

    protected AbstractAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern) {
        this.name = name;
        this.prefixPattern = prefixPattern;
        this.postfixPattern = postfixPattern;
        balance = false;
    }

    protected AbstractAnalyzer(String name, String prefixRegex, String postfixRegex, String balanceRegexLeft,
                               String balanceRegexRight) throws PatternSyntaxException {
        this.name = name;
        prefixPattern = Pattern.compile(prefixRegex);
        postfixPattern = Pattern.compile(postfixRegex);
        balance = true;
        balancePatternLeft = Pattern.compile(balanceRegexLeft);
        balancePatternRight = Pattern.compile(balanceRegexRight);
    }

    protected AbstractAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern, Pattern balancePatternLeft,
                               Pattern balancePatternRight) {
        this.name = name;
        this.prefixPattern = prefixPattern;
        this.postfixPattern = postfixPattern;
        balance = true;
        this.balancePatternLeft = balancePatternLeft;
        this.balancePatternRight = balancePatternRight;
    }

    public void addChildAnalyzer(Analyzer analyzer) {
        childAnalyzers.add(analyzer);
    }

    @Override
    public String getName() {
        return name;
    }

    protected Structure findStructure(String content, int contentOffset) {
        Structure structure = findStructureStart(content, contentOffset);
        if (structure == null) {
            return null;
        }
        structure = findStructureEnd(structure, content, contentOffset);
        return structure;
    }

    private Structure findStructureStart(String content, int contentOffset) {
        Matcher matcher = prefixPattern.matcher(content);
        if (matcher.find()) {
            Structure structure = Structure.of(name, null);
            structure.startIndex = matcher.start() + contentOffset;
            structure.endPrefixIndex = matcher.end() + contentOffset;
            return structure;
        }
        return null;
    }

    private Structure findStructureEnd(Structure structure, String content, int contentOffset) {
        int start = structure.startIndex - contentOffset;
        int searchFrom = structure.endPrefixIndex - contentOffset;
        int contentLength = content.length();

        while (searchFrom < contentLength) {
            Matcher matcher = postfixPattern.matcher(content);
            matcher.region(searchFrom, contentLength);

            if (!matcher.find()) break;

            int candidateEnd = matcher.end();

            if (balance) {
                String body = content.substring(start, candidateEnd);
                int leftCount = countMatches(balancePatternLeft, body);
                int rightCount = countMatches(balancePatternRight, body);

                if (leftCount == rightCount) {
                    structure.endBodyIndex = matcher.start() + contentOffset;
                    structure.endIndex = candidateEnd + contentOffset;
                    return structure;
                }
                searchFrom = matcher.start() + 1;
            } else {
                structure.endBodyIndex = matcher.start() + contentOffset;
                structure.endIndex = candidateEnd + contentOffset;
                return structure;
            }
        }
        return null;
    }

    private int countMatches(Pattern pattern, String text) {
        Matcher m = pattern.matcher(text);
        int count = 0;
        while (m.find()) count++;
        return count;
    }
}
