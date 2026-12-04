package interfaces;

import exceptions.CourseFullException;
import exceptions.TimetableClashException;
import model.Student;

public interface Enrollable {
    void enrollStudent(Student student) throws CourseFullException, TimetableClashException;

    void unenrollStudent(Student student);
}