package Dailytask.Day14;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

record Sale(
        String customer,
        String category,
        String product,
        String status,
        double amount
) {
}

public class SalesAnalytics {

    public static void main(String[] args) {

        // Sample sales records for the month
        List<Sale> sales = List.of(
                new Sale("Anu", "Books", "Java Basics", "PAID", 500),
                new Sale("Bala", "Electronics", "Mouse", "PAID", 650),
                new Sale("Anu", "Books", "SQL Guide", "PENDING", 350),
                new Sale("Charan", "Electronics", "Keyboard", "PAID", 1200),
                new Sale("Divya", "Home", "Lamp", "CANCELLED", 800),
                new Sale("Bala", "Books", "Clean Code", "PAID", 700)
        );

        // Calculate total paid revenue for each category
        Map<String, Double> revenueByCategory = sales.stream()
                .filter(sale -> sale.status().equals("PAID"))
                .collect(Collectors.groupingBy(
                        Sale::category,
                        Collectors.summingDouble(Sale::amount)
                ));

        System.out.println("Revenue by category: " + revenueByCategory);

        // Find the top three customers based on their paid amount
        Map<String, Double> spendingByCustomer = sales.stream()
                .filter(sale -> sale.status().equals("PAID"))
                .collect(Collectors.groupingBy(
                        Sale::customer,
                        Collectors.summingDouble(Sale::amount)
                ));

        System.out.println("\nTop customers by paid amount:");

        spendingByCustomer.entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(3)
                .forEach(System.out::println);

        // Separate paid sales from pending or cancelled sales
        Map<Boolean, List<Sale>> salesByStatus = sales.stream()
                .collect(Collectors.partitioningBy(
                        sale -> sale.status().equals("PAID")
                ));

        int paidCount = salesByStatus.get(true).size();
        int otherCount = salesByStatus.get(false).size();

        System.out.println(
                "Paid: " + paidCount + ", other: " + otherCount
        );

        // Calculate the average amount of paid sales
        double averagePaidAmount = sales.stream()
                .filter(sale -> sale.status().equals("PAID"))
                .mapToDouble(Sale::amount)
                .average()
                .orElse(0.0);

        System.out.printf(
                "Average paid basket: Rs. %.2f%n",
                averagePaidAmount
        );

        // Display all unique product names in alphabetical order
        String productNames = sales.stream()
                .map(Sale::product)
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.println("Products: " + productNames);
    }
}
