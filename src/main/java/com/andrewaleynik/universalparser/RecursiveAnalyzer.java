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
            if (root == null || (absStart < root.startIndex && absEnd > root.endIndex)) {
                root = Structure.of(absStart, absEnd);
            }
        }

        if (root == null) {
            return Collections.emptyList();
        }

        Deque<Structure> processingStack = new ArrayDeque<>();
        processingStack.add(root);

        Structure current;
        while (!processingStack.isEmpty()) {
            current = processingStack.pop();
            int currentStart = contentOffset + current.startIndex;
            int currentEnd = contentOffset + current.endIndex;
            matcher = pattern.matcher(content.substring(currentStart + 1, currentEnd - 1));
            while (matcher.find()) {
                int innerStart = matcher.start();
                int innerEnd = matcher.end();

                int absStart = currentStart + 1 + innerStart;
                int absEnd = currentStart + 1 + innerEnd;

                Structure child = Structure.of(absStart, absEnd);
                processingStack.push(child);
                current.children.add(child);
            }
            for (Analyzer childAnalyzer : childAnalyzers) {
                List<Structure> childStructures =
                        childAnalyzer.analyze(content.substring(currentStart, currentEnd), contentOffset + currentStart);
                current.children.addAll(childStructures);
            }
        }

        return List.of(root);
    }
}