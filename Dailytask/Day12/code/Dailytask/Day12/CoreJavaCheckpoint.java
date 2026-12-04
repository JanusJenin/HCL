package Dailytask.Day12;

import java.util.*;

record Candidate(int id, String name, int score) {

    Candidate {
        if (id <= 0||score<0||score>100)throw new IllegalArgumentException("Invalid candidate");
        name = name == null?"":name.strip();
        if (name.isBlank())throw new IllegalArgumentException("Name required");
    }

}

public class CoreJavaCheckpoint {

    public static void main(String[] args) {

        List<Candidate> candidates = new ArrayList<>(List.of(new Candidate(101, "Janus", 88), new Candidate(102, "Arun",
        76), new Candidate(103, "Priya", 94)));

        candidates.stream().max(Comparator.comparingInt(Candidate::score)).ifPresent(c -> System.out.println("Top candidate: " + c));

        double average = candidates.stream().mapToInt(Candidate::score).average().orElse(0);

        System.out.printf("Average score: %.2f%n", average);

        candidates.stream().sorted(Comparator.comparing(Candidate::name)).forEach(System.out::println);

    }

}
