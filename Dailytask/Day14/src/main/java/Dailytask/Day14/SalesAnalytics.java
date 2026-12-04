package Dailytask.Day14;

import java.util.*;
import java.util.stream.Collectors;
record Sale(String customer,String category,String product,String status,double amount){}
public class SalesAnalytics {
    public static void main(String[] args){
        List<Sale> sales=List.of(new Sale("Anu","Books","Java Basics","PAID",500),new Sale("Bala","Electronics","Mouse","PAID",650),new Sale("Anu","Books","SQL Guide","PENDING",350),new Sale("Charan","Electronics","Keyboard","PAID",1200),new Sale("Divya","Home","Lamp","CANCELLED",800),new Sale("Bala","Books","Clean Code","PAID",700));
        Map<String,Double> revenue=sales.stream().filter(s->s.status().equals("PAID")).collect(Collectors.groupingBy(Sale::category,Collectors.summingDouble(Sale::amount)));
        System.out.println("Revenue by category: "+revenue);
        sales.stream().filter(s->s.status().equals("PAID")).collect(Collectors.groupingBy(Sale::customer,Collectors.summingDouble(Sale::amount))).entrySet().stream().sorted(Map.Entry.<String,Double>comparingByValue().reversed()).limit(3).forEach(System.out::println);
        Map<Boolean,List<Sale>> partition=sales.stream().collect(Collectors.partitioningBy(s->s.status().equals("PAID")));
        System.out.println("Paid: "+partition.get(true).size()+", other: "+partition.get(false).size());
        double average=sales.stream().filter(s->s.status().equals("PAID")).mapToDouble(Sale::amount).average().orElse(0);
        System.out.printf("Average paid basket: Rs. %.2f%n",average);
        String products=sales.stream().map(Sale::product).distinct().sorted().collect(Collectors.joining(", "));
        System.out.println("Products: "+products);
    }
}