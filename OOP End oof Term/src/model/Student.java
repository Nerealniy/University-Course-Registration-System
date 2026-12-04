package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Student extends Person implements Comparable<Student> {
    private static final double MIN_GRADE = 0.0;
    private static final double MAX_GRADE = 100.0;

    private final List<Double> grades;

    protected Student(String id, String name, String email) {
        super(id, name, email);
        this.grades = new ArrayList<>();
    }

    public void addGrade(double grade) {
        if (Double.isNaN(grade) || Double.isInfinite(grade) || grade < MIN_GRADE || grade > MAX_GRADE) {
            throw new IllegalArgumentException("Grade must be between " + MIN_GRADE + " and " + MAX_GRADE + ".");
        }
        grades.add(grade);
    }

    public double calculateGpa() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.size();
    }

    public List<Double> getGrades() {
        return Collections.unmodifiableList(grades);
    }

    public abstract String getAcademicLevel();

    @Override
    public int compareTo(Student other) {
        if (other == null) {
            return 1;
        }
        int byName = this.getName().compareToIgnoreCase(other.getName());
        if (byName != 0) {
            return byName;
        }
        return this.getId().compareToIgnoreCase(other.getId());
    }
}