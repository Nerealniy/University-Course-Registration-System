package model;

import exceptions.CourseFullException;
import exceptions.TimetableClashException;
import interfaces.Enrollable;
import interfaces.Identifiable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Course implements Identifiable, Enrollable, Comparable<Course> {
    private final String id;
    private final String name;
    private final int capacity;
    private final Teacher teacher;
    private final Schedule schedule;
    private final List<Student> enrolledStudents;

    protected Course(String id, String name, int capacity, Teacher teacher, Schedule schedule) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Course ID cannot be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Course name cannot be null or blank.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Course capacity must be greater than 0.");
        }
        if (teacher == null) {
            throw new IllegalArgumentException("Teacher cannot be null.");
        }
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule cannot be null.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.capacity = capacity;
        this.teacher = teacher;
        this.schedule = schedule;
        this.enrolledStudents = new ArrayList<>();
    }

    public boolean hasAvailableSeats() {
        return enrolledStudents.size() < capacity;
    }

    public boolean hasScheduleClash(Course otherCourse) {
        if (otherCourse == null) {
            return false;
        }
        return this.schedule.overlapsWith(otherCourse.schedule);
    }

    @Override
    public void enrollStudent(Student student) throws CourseFullException, TimetableClashException {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }
        if (enrolledStudents.contains(student)) {
            return;
        }
        if (!hasAvailableSeats()) {
            throw new CourseFullException("Course '" + name + "' (" + id + ") has reached full capacity.");
        }
        enrolledStudents.add(student);
    }

    @Override
    public void unenrollStudent(Student student) {
        if (student != null) {
            enrolledStudents.remove(student);
        }
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return capacity;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public List<Student> getEnrolledStudents() {
        return Collections.unmodifiableList(enrolledStudents);
    }

    public abstract String getCourseType();

    @Override
    public int compareTo(Course other) {
        if (other == null) {
            return 1;
        }
        int byName = this.name.compareToIgnoreCase(other.name);
        if (byName != 0) {
            return byName;
        }
        return this.id.compareToIgnoreCase(other.id);
    }

    @Override
    public String toString() {
        return getCourseType() + "{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                ", enrolled=" + enrolledStudents.size() +
                ", schedule=" + schedule +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Course course)) {
            return false;
        }
        return id.equals(course.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}