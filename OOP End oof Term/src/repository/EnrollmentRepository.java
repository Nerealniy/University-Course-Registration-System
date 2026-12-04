package repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Course;
import model.Enrollment;
import model.Student;

public class EnrollmentRepository {
    private final List<Enrollment> enrollments;
    private final Set<String> uniqueKeys;
    private final Map<String, List<Enrollment>> byStudentId;
    private final Map<String, List<Enrollment>> byCourseId;

    public EnrollmentRepository() {
        this.enrollments = new ArrayList<>();
        this.uniqueKeys = new HashSet<>();
        this.byStudentId = new HashMap<>();
        this.byCourseId = new HashMap<>();
    }

    private String buildKey(String studentId, String courseId) {
        return studentId + "::" + courseId;
    }

    public boolean exists(String studentId, String courseId) {
        if (studentId == null || courseId == null) {
            return false;
        }
        return uniqueKeys.contains(buildKey(studentId.trim(), courseId.trim()));
    }

    public boolean add(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null.");
        }
        String studentId = enrollment.getStudent().getId();
        String courseId = enrollment.getCourse().getId();
        String key = buildKey(studentId, courseId);

        if (!uniqueKeys.add(key)) {
            return false;
        }

        enrollments.add(enrollment);
        byStudentId.computeIfAbsent(studentId, k -> new ArrayList<>()).add(enrollment);
        byCourseId.computeIfAbsent(courseId, k -> new ArrayList<>()).add(enrollment);
        return true;
    }

    public boolean remove(String studentId, String courseId) {
        if (studentId == null || courseId == null) {
            return false;
        }
        String cleanStudentId = studentId.trim();
        String cleanCourseId = courseId.trim();
        String key = buildKey(cleanStudentId, cleanCourseId);

        if (!uniqueKeys.remove(key)) {
            return false;
        }

        enrollments.removeIf(e -> e.getStudent().getId().equals(cleanStudentId)
                && e.getCourse().getId().equals(cleanCourseId));

        List<Enrollment> studentList = byStudentId.get(cleanStudentId);
        if (studentList != null) {
            studentList.removeIf(e -> e.getCourse().getId().equals(cleanCourseId));
            if (studentList.isEmpty()) {
                byStudentId.remove(cleanStudentId);
            }
        }

        List<Enrollment> courseList = byCourseId.get(cleanCourseId);
        if (courseList != null) {
            courseList.removeIf(e -> e.getStudent().getId().equals(cleanStudentId));
            if (courseList.isEmpty()) {
                byCourseId.remove(cleanCourseId);
            }
        }
        return true;
    }

    public List<Enrollment> findAll() {
        return Collections.unmodifiableList(enrollments);
    }

    public List<Enrollment> findByStudent(Student student) {
        if (student == null) {
            return List.of();
        }
        return findByStudentId(student.getId());
    }

    public List<Enrollment> findByStudentId(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            return List.of();
        }
        List<Enrollment> found = byStudentId.get(studentId.trim());
        return found == null ? List.of() : Collections.unmodifiableList(found);
    }

    public List<Enrollment> findByCourse(Course course) {
        if (course == null) {
            return List.of();
        }
        return findByCourseId(course.getId());
    }

    public List<Enrollment> findByCourseId(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            return List.of();
        }
        List<Enrollment> found = byCourseId.get(courseId.trim());
        return found == null ? List.of() : Collections.unmodifiableList(found);
    }

    public int count() {
        return enrollments.size();
    }
}