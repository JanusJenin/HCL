package com.janus.exam.strategy;

public interface ScoringStrategy {
    double score(boolean correct, int marks, int negativeMarks);
}
