package Dailytask.Day9;

import java.util.*;

record Pair<K, V>(K key, V value) {

}

class Box<T extends Number> {

    private final T value;
    Box(T value) {
        this.value = value;
    }

    double asDouble() {
        return value.doubleValue();
    }

}

interface CrudRepository<T, ID> {

    void save(ID id, T value);
    Optional<T> findById(ID id);
    boolean deleteById(ID id);
}

class InMemoryRepository<T, ID> implements CrudRepository<T, ID> {

    private final Map<ID, T> data = new HashMap<>();

    public void save(ID id, T value) {
        data.put(id, value);
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(data.get(id));
    }

    public boolean deleteById(ID id) {
        return data.remove(id) != null;
    }

}

public class GenericToolkit {

    static <T extends Comparable<T>> T max(T a, T b) {
        return a.compareTo(b) >= 0?a:b;
    }

    static double sum(List<? extends Number> values) {
        double total = 0;
        for (Number n:values)total + = n.doubleValue();
        return total;
    }

    static void addDefaults(List<? super Integer> values) {
        values.add(10);
        values.add(20);
    }

    public static void main(String[] args) {

        System.out.println(new Pair<>("Janus", 101));

        System.out.println("Box: " + new Box<>(95).asDouble());

        System.out.println("Max: " + max(42, 75));

        System.out.println("Sum: " + sum(List.of(10.5, 20.0, 5.5)));

        List<Number> values = new ArrayList<>();
        addDefaults(values);
        System.out.println(values);

        CrudRepository<String, Integer> repo = new InMemoryRepository<>();

        repo.save(101, "Janus");
        System.out.println(repo.findById(101).orElse("Not found"));

        System.out.println(repo.findById(999).orElse("Not found"));
        repo.deleteById(101);

    }

}
