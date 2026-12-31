import java.util.List;

public class ResultCalculator {
    public double calculateAverage(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0;
        }

        double total = 0;
        for (Student student : students) {
            total += student.getMark();
        }

        return total / students.size();
    }

    public String getResult(double average) {
        return average >= 50 ? "Pass" : "Fail";
    }
}
