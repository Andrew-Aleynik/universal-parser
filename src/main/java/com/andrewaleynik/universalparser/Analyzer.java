package com.andrewaleynik.universalparser;

import java.util.List;

public interface Analyzer {
    List<Structure> analyze(String content, int contentOffset);
    String getName();
}
