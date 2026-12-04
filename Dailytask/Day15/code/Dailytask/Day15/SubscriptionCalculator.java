package Dailytask.Day15;

import java.time.*;

import java.time.format.DateTimeFormatter;

import java.util.Optional;

record Subscription(String customer, LocalDate startDate, int months) {

}

public class SubscriptionCalculator {

    static Optional<Subscription> findSubscription(String customer) {

        if ("Janus".equalsIgnoreCase(customer))return Optional.of(new Subscription("Janus", LocalDate.of(2026, 12,
        1), 12));

        return Optional.empty();

    }

    public static void main(String[] args) {

        Subscription s = findSubscription("Janus").orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        LocalDate expiry = s.startDate().plusMonths(s.months());

        long days = Duration.between(LocalDate.now().atStartOfDay(), expiry.atStartOfDay()).toDays();

        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd MMM uuuu");

        System.out.println("Customer: " + s.customer());

        System.out.println("Start: " + s.startDate().format(format));

        System.out.println("Expiry: " + expiry.format(format));

        System.out.println("Days remaining: " + days);

        ZonedDateTime ist = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));

        System.out.println("IST: " + ist);

        System.out.println("UTC: " + ist.withZoneSameInstant(ZoneId.of("UTC")));

    }

}
