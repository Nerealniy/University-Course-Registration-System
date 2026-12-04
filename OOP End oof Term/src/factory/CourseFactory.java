package factory;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Locale;
import model.Course;
import model.Lab;
import model.Lecture;
import model.Schedule;
import model.Teacher;

public class CourseFactory {
    public Course createCourse(
            String type,
            String id,
            String name,
            int capacity,
            Teacher teacher,
            DayOfWeek dayOfWeek,
            LocalTime startTime,
            LocalTime endTime,
            String locationOrRoom
    ) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Course type cannot be null or blank.");
        }
        Schedule schedule = new Schedule(dayOfWeek, startTime, endTime);
        String normalizedType = type.trim().toUpperCase(Locale.ROOT);

        return switch (normalizedType) {
            case "LECTURE" -> new Lecture(id, name, capacity, teacher, schedule, locationOrRoom);
            case "LAB" -> new Lab(id, name, capacity, teacher, schedule, locationOrRoom);
            default -> throw new IllegalArgumentException("Unsupported course type: " + type);
        };
    }

    public Lecture createLecture(
            String id,
            String name,
            int capacity,
            Teacher teacher,
            DayOfWeek dayOfWeek,
            LocalTime startTime,
            LocalTime endTime,
            String hallName
    ) {
        Schedule schedule = new Schedule(dayOfWeek, startTime, endTime);
        return new Lecture(id, name, capacity, teacher, schedule, hallName);
    }

    public Lab createLab(
            String id,
            String name,
            int capacity,
            Teacher teacher,
            DayOfWeek dayOfWeek,
            LocalTime startTime,
            LocalTime endTime,
            String labRoom
    ) {
        Schedule schedule = new Schedule(dayOfWeek, startTime, endTime);
        return new Lab(id, name, capacity, teacher, schedule, labRoom);
    }
}