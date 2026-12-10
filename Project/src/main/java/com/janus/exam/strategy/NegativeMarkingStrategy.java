package com.janus.exam.strategy;

public class NegativeMarkingStrategy implements ScoringStrategy {
    @Override
    public double score(boolean correct, int marks, int negativeMarks) {
        return correct ? marks : -negativeMarks;
    }
}
