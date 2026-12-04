package Dailytask.Day13;

import java.util.*;

import java.util.function.*;

record Product(String name, String category, double price, boolean inStock) {

}

public class ProductFilterEngine {

    public static void main(String[] args) {

        List<Product> products = List.of(new Product("Keyboard", "Electronics", 1200, true), new Product("Notebook",
        "Stationery", 80, true), new Product("Mouse", "Electronics", 650, false), new Product("Pen Set", "Stationery",
        150, true));

        Predicate<Product> affordable = p -> p.price() <= 1000;

        Predicate<Product> available = Product::inStock;

        Predicate<Product> electronics = p -> p.category().equalsIgnoreCase("Electronics");

        Function<Product, String> display = p -> p.name() + " - Rs." + p.price();

        Consumer<String> printer = System.out::println;

        Supplier<Product> defaultProduct = () -> new Product("Sample", "General", 0, true);

        products.stream().filter(affordable.and(available).and(electronics)).map(display).forEach(printer);

        System.out.println("Default: " + defaultProduct.get());

    }

}
