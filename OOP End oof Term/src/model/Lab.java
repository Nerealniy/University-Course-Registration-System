package model;

public class Lab extends Course {
    private final String labRoom;

    public Lab(String id, String name, int capacity, Teacher teacher, Schedule schedule, String labRoom) {
        super(id, name, capacity, teacher, schedule);
        if (labRoom == null || labRoom.isBlank()) {
            throw new IllegalArgumentException("Lab room cannot be null or blank.");
        }
        this.labRoom = labRoom.trim();
    }

    public String getLabRoom() {
        return labRoom;
    }

    @Override
    public String getCourseType() {
        return "Lab";
    }
}