package com.andrewaleynik.universalparser;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class RecursiveAnalyzer extends AbstractAnalyzer {

    public RecursiveAnalyzer(String regex) throws PatternSyntaxException {
        super(regex);
    }

    public RecursiveAnalyzer(Pattern pattern) {
        super(pattern);
    }

    @Override
    public List<Structure> analyze(String content, int contentOffset) {
        Matcher matcher = pattern.matcher(content);

        Structure root = null;
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();
            int absStart = start + contentOffset;
            int absEnd = end + contentOffset;

            if (root == null || (absStart <= root.startIndex && absEnd >= root.endIndex)) {
                root = Structure.of(absStart, absEnd);
            }
        }

        if (root == null) {
            return Collections.emptyList();
        }

        Deque<Structure> processingStack = new ArrayDeque<>();
        processingStack.push(root);

        while (!processingStack.isEmpty()) {
            Structure current = processingStack.pop();

            int currentAbsStart = current.startIndex;
            int currentAbsEnd = current.endIndex;
            int relStart = currentAbsStart - contentOffset;
            int relEnd = currentAbsEnd - contentOffset;

            String innerContent = content.substring(relStart + 1, relEnd - 1);

            matcher = pattern.matcher(innerContent);
            while (matcher.find()) {
                int innerRelStart = matcher.start();
                int innerRelEnd = matcher.end();

                int childAbsStart = currentAbsStart + 1 + innerRelStart;
                int childAbsEnd = currentAbsStart + 1 + innerRelEnd;

                Structure child = Structure.of(childAbsStart, childAbsEnd);
                current.children.add(child);
                processingStack.push(child);
            }

            String currentContent = content.substring(relStart, relEnd);
            for (Analyzer childAnalyzer : childAnalyzers) {
                List<Structure> childStructures = childAnalyzer.analyze(
                        currentContent,
                        currentAbsStart
                );
                current.children.addAll(childStructures);
            }
        }

        return List.of(root);
    }
}