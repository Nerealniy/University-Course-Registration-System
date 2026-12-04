package service;

import exceptions.TimetableClashException;
import java.util.List;
import model.Course;
import model.Enrollment;
import model.Schedule;
import model.Student;
import repository.EnrollmentRepository;

public class TimetableService {
    private final EnrollmentRepository enrollmentRepository;

    public TimetableService(EnrollmentRepository enrollmentRepository) {
        if (enrollmentRepository == null) {
            throw new IllegalArgumentException("EnrollmentRepository cannot be null.");
        }
        this.enrollmentRepository = enrollmentRepository;
    }

    public boolean hasClash(Schedule first, Schedule second) {
        if (first == null || second == null) {
            return false;
        }
        return first.overlapsWith(second);
    }

    public boolean hasClashWithExistingCourses(Student student, Course targetCourse) {
        if (student == null || targetCourse == null) {
            return false;
        }
        List<Enrollment> existingEnrollments = enrollmentRepository.findByStudentId(student.getId());
        for (Enrollment enrollment : existingEnrollments) {
            Course enrolledCourse = enrollment.getCourse();
            if (!enrolledCourse.getId().equals(targetCourse.getId())
                    && hasClash(enrolledCourse.getSchedule(), targetCourse.getSchedule())) {
                return true;
            }
        }
        return false;
    }

    public void validateNoClash(Student student, Course targetCourse) throws TimetableClashException {
        if (hasClashWithExistingCourses(student, targetCourse)) {
            throw new TimetableClashException(
                    "Schedule conflict for student '" + student.getId()
                            + "' with course '" + targetCourse.getName() + "' (" + targetCourse.getSchedule() + ")."
            );
        }
    }
}