package service;

import exceptions.CourseFullException;
import exceptions.TimetableClashException;
import java.time.LocalDate;
import java.util.List;
import model.Course;
import model.Enrollment;
import model.Student;
import repository.CourseRepository;
import repository.EnrollmentRepository;
import repository.StudentRepository;

public class RegistrationService {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TimetableService timetableService;

    public RegistrationService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            TimetableService timetableService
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
        if (timetableService == null) {
            throw new IllegalArgumentException("TimetableService cannot be null.");
        }
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.timetableService = timetableService;
    }

    public Enrollment enrollStudent(String studentId, String courseId)
            throws CourseFullException, TimetableClashException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + courseId));

        if (enrollmentRepository.exists(student.getId(), course.getId())) {
            throw new IllegalStateException(
                    "Student '" + student.getId() + "' is already enrolled in course '" + course.getId() + "'."
            );
        }

        if (!course.hasAvailableSeats()) {
            throw new CourseFullException("No available seats in course '" + course.getName() + "' (" + course.getId() + ").");
        }

        timetableService.validateNoClash(student, course);

        course.enrollStudent(student);
        Enrollment enrollment = new Enrollment(student, course, LocalDate.now());
        enrollmentRepository.add(enrollment);
        return enrollment;
    }

    public boolean cancelEnrollment(String studentId, String courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + courseId));

        course.unenrollStudent(student);
        return enrollmentRepository.remove(student.getId(), course.getId());
    }

    public List<Enrollment> getEnrollmentsByStudent(String studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    public List<Enrollment> getEnrollmentsByCourse(String courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }
}