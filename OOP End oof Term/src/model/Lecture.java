package model;

public class Lecture extends Course {
    private final String hallName;

    public Lecture(String id, String name, int capacity, Teacher teacher, Schedule schedule, String hallName) {
        super(id, name, capacity, teacher, schedule);
        if (hallName == null || hallName.isBlank()) {
            throw new IllegalArgumentException("Lecture hall name cannot be null or blank.");
        }
        this.hallName = hallName.trim();
    }

    public String getHallName() {
        return hallName;
    }

    @Override
    public String getCourseType() {
        return "Lecture";
    }
}