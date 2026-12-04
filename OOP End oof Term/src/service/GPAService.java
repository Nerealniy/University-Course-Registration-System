package service;

import java.util.List;
import java.util.OptionalDouble;
import model.Student;

public class GPAService {
    public void addGrade(Student student, double grade) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        student.addGrade(grade);
    }

    public double calculateGpa(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        return student.calculateGpa();
    }

    public OptionalDouble findAverageGpa(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return OptionalDouble.empty();
        }
        List<Student> gradedStudents = students.stream()
                .filter(s -> s != null && !s.getGrades().isEmpty())
                .toList();
        if (gradedStudents.isEmpty()) {
            return OptionalDouble.empty();
        }
        double sum = gradedStudents.stream()
                .mapToDouble(Student::calculateGpa)
                .reduce(0.0, Double::sum);
        return OptionalDouble.of(sum / gradedStudents.size());
    }
}