package com.andrewaleynik.universalparser;

import java.util.*;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RecursiveAnalyzer extends AbstractAnalyzer {


    protected RecursiveAnalyzer(String name, String prefixRegex, String postfixRegex) throws PatternSyntaxException {
        super(name, prefixRegex, postfixRegex);
    }

    protected RecursiveAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern) {
        super(name, prefixPattern, postfixPattern);
    }

    protected RecursiveAnalyzer(String name, String prefixRegex, String postfixRegex, String balanceRegexLeft, String balanceRegexRight) throws PatternSyntaxException {
        super(name, prefixRegex, postfixRegex, balanceRegexLeft, balanceRegexRight);
    }

    protected RecursiveAnalyzer(String name, Pattern prefixPattern, Pattern postfixPattern, Pattern balancePatternLeft, Pattern balancePatternRight) {
        super(name, prefixPattern, postfixPattern, balancePatternLeft, balancePatternRight);
    }

    @Override
    public List<Structure> analyze(String content, int contentOffset) {
        Structure root = findStructure(content, contentOffset);
        if (root == null) {
            return Collections.emptyList();
        }

        Deque<Structure> processingStack = new ArrayDeque<>();
        List<Structure> roots = new ArrayList<>();
        while (root != null) {
            roots.add(root);
            processingStack.push(root);
            root = findStructure(content.substring(root.endIndex - contentOffset), root.endIndex);
        }

        while (!processingStack.isEmpty()) {
            Structure current = processingStack.pop();
            String innerContent = content.substring(current.endPrefixIndex - contentOffset, current.endBodyIndex - contentOffset);

            Structure child = findStructure(innerContent, current.endPrefixIndex);
            while (child != null) {
                current.addChild(child);
                processingStack.push(child);
                child = findStructure(innerContent.substring(child.endIndex - current.endPrefixIndex), child.endIndex);
            }
            List<Structure> recursiveSubstructures = List.copyOf(current.children);

            for (Analyzer analyzer : childAnalyzers) {
                List<Structure> childStructures = analyzer.analyze(innerContent, current.endPrefixIndex).stream()
                        .filter(structure -> disjoint(structure, recursiveSubstructures))
                        .toList();
                current.addChildren(childStructures);
            }
        }

        return roots;
    }

    private boolean disjoint(Structure candidate, List<Structure> existing) {
        return existing.stream()
                .noneMatch(struct ->
                        candidate.startIndex < struct.endIndex &&
                                candidate.endIndex > struct.startIndex
                );
    }
}