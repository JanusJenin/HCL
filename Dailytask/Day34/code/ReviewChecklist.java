package com.janus.day34;

import java.util.List;

public class ReviewChecklist {
    public static void main(String[] args) {
        List<String> checks = List.of(
                "DTOs are used instead of exposing entities",
                "HTTP status codes match the operation",
                "URLs use resource names",
                "Request DTOs use @Valid",
                "Constructor injection is used",
                "Collection endpoints support pagination",
                "Multi-step operations are transactional");

        checks.forEach(check -> System.out.println("[ ] " + check));
    }
}
