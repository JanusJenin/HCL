import java.util.List;
import java.util.stream.Collectors;

public class StreamDemo {

    public static void main(String[] args) {

        List<Integer> marks = List.of(42, 67, 81, 49, 90);

        List<String> passed = marks.stream()
                .filter(mark -> mark >= 50)
                .map(mark -> "PASS: " + mark)
                .collect(Collectors.toList());

        passed.forEach(System.out::println);
    }
}
