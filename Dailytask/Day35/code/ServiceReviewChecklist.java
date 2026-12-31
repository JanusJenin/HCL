package com.janus.day35;

import java.util.Map;

public class ServiceReviewChecklist {
    public static void main(String[] args) {
        Map<String, String> layers = Map.of(
                "Controller", "HTTP mapping and response codes",
                "DTO", "Request and response contract",
                "Service", "Business rules and transactions",
                "Repository", "Database queries",
                "Entity", "Table and relationship mapping");

        layers.forEach((layer, responsibility) ->
                System.out.println(layer + " -> " + responsibility));
    }
}
