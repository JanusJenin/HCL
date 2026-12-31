import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ModernJavaReview {

    record Order(int id, String customer, String category, double amount, String status) {
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order(101, "Arun", "Books", 150.00, "COMPLETED"),
                new Order(102, "Meena", "Electronics", 200.00, "COMPLETED"),
                new Order(103, "Arun", "Books", 100.00, "PENDING")
        );

        Map<String, Double> revenue = orders.stream()
                .filter(order -> order.status().equals("COMPLETED"))
                .collect(Collectors.groupingBy(
                        Order::category,
                        Collectors.summingDouble(Order::amount)
                ));

        long completedCount = orders.stream()
                .filter(order -> order.status().equals("COMPLETED"))
                .count();

        double average = orders.stream()
                .filter(order -> order.status().equals("COMPLETED"))
                .mapToDouble(Order::amount)
                .average()
                .orElse(0.0);

        System.out.println("Revenue by category: " + revenue);
        System.out.println("Completed orders: " + completedCount);
        System.out.printf("Average completed order: %.2f%n", average);
    }
}
