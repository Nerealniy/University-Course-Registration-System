package service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import model.Course;
import model.Enrollment;
import model.Student;
import repository.CourseRepository;
import repository.EnrollmentRepository;
import repository.StudentRepository;

public class StatisticsService {
    public static final Comparator<Student> BY_GPA_DESC = Comparator
            .comparingDouble(Student::calculateGpa)
            .reversed()
            .thenComparing(Student::getName, String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<Course> BY_COURSE_NAME_ASC = Comparator
            .comparing(Course::getName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Course::getId, String.CASE_INSENSITIVE_ORDER);

    public static final Comparator<Course> BY_ENROLLED_COUNT_DESC = Comparator
            .comparingInt((Course c) -> c.getEnrolledStudents().size())
            .reversed()
            .thenComparing(Course::getName, String.CASE_INSENSITIVE_ORDER);

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GPAService gpaService;

    public StatisticsService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            GPAService gpaService
    ) {
        if (studentRepository == null) {
            throw new IllegalArgumentException("StudentRepository cannot be null.");
        }
        if (courseRepository == null) {
            throw new IllegalArgumentException("CourseRepository cannot be null.");
        }
        if (enrollmentRepository == null) {
            throw new IllegalArgumentException("EnrollmentRepository cannot be null.");
        }
        if (gpaService == null) {
            throw new IllegalArgumentException("GPAService cannot be null.");
        }
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.gpaService = gpaService;
    }

    public int getTotalStudents() {
        return studentRepository.count();
    }

    public int getTotalCourses() {
        return courseRepository.count();
    }

    public double getAverageGpa() {
        return gpaService.findAverageGpa(studentRepository.findAll()).orElse(0.0);
    }

    public List<Course> filterCourses(String nameQuery, String courseType) {
        String normalizedQuery = nameQuery == null ? "" : nameQuery.trim().toLowerCase(Locale.ROOT);
        String normalizedType = courseType == null ? "" : courseType.trim();

        return courseRepository.findAll().stream()
                .filter(course -> normalizedQuery.isEmpty()
                        || course.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .filter(course -> normalizedType.isEmpty()
                        || normalizedType.equalsIgnoreCase("ALL")
                        || course.getCourseType().equalsIgnoreCase(normalizedType))
                .sorted(BY_COURSE_NAME_ASC)
                .collect(Collectors.toList());
    }

    public List<Student> getStudentsWithGpaAbove(double minGpa) {
        return studentRepository.findAll().stream()
                .filter(student -> !student.getGrades().isEmpty())
                .filter(student -> student.calculateGpa() > minGpa)
                .sorted(BY_GPA_DESC)
                .collect(Collectors.toList());
    }

    public List<CourseRanking> getPopularCoursesRanking() {
        Map<String, Long> countsByCourseId = enrollmentRepository.findAll().stream()
                .map(Enrollment::getCourse)
                .collect(Collectors.groupingBy(Course::getId, Collectors.counting()));

        return courseRepository.findAll().stream()
                .map(course -> new CourseRanking(
                        course,
                        countsByCourseId.getOrDefault(course.getId(), 0L)
                ))
                .sorted(Comparator
                        .comparingLong(CourseRanking::enrollmentCount)
                        .reversed()
                        .thenComparing(r -> r.course().getName(), String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public record CourseRanking(Course course, long enrollmentCount) {
    }
}