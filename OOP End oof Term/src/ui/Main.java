package ui;

import exceptions.CourseFullException;
import exceptions.TimetableClashException;
import factory.CourseFactory;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import model.Course;
import model.Enrollment;
import model.GraduateStudent;
import model.Lab;
import model.Lecture;
import model.Student;
import model.Teacher;
import model.UndergraduateStudent;
import repository.CourseRepository;
import repository.EnrollmentRepository;
import repository.Repository;
import repository.StudentRepository;
import service.GPAService;
import service.RegistrationService;
import service.StatisticsService;
import service.TimetableService;
import storage.DataStorage;

public class Main {
    private final Scanner scanner;
    private final Repository<Teacher> teacherRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseFactory courseFactory;
    private final DataStorage dataStorage;
    private final TimetableService timetableService;
    private final RegistrationService registrationService;
    private final GPAService gpaService;
    private final StatisticsService statisticsService;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.teacherRepository = new Repository<>();
        this.studentRepository = new StudentRepository();
        this.courseRepository = new CourseRepository();
        this.enrollmentRepository = new EnrollmentRepository();
        this.courseFactory = new CourseFactory();
        this.dataStorage = new DataStorage();
        this.timetableService = new TimetableService(enrollmentRepository);
        this.registrationService = new RegistrationService(
                studentRepository, courseRepository, enrollmentRepository, timetableService
        );
        this.gpaService = new GPAService();
        this.statisticsService = new StatisticsService(
                studentRepository, courseRepository, enrollmentRepository, gpaService
        );
    }

    public static void main(String[] args) {
        new Main().run();
    }

    public void run() {
        loadDataOnStartup();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewStudents();
                case 3 -> addTeacher();
                case 4 -> viewTeachers();
                case 5 -> addCourse();
                case 6 -> viewCourses();
                case 7 -> registerStudentToCourse();
                case 8 -> removeStudentFromCourse();
                case 9 -> addStudentGrade();
                case 10 -> calculateStudentGpa();
                case 11 -> viewStudentEnrollments();
                case 12 -> viewCourseStudents();
                case 13 -> searchCourses();
                case 14 -> viewStatistics();
                case 15 -> saveDataManually();
                case 0 -> {
                    saveDataOnExit();
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid option. Please choose from the menu.");
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== UNIVERSITY COURSE REGISTRATION SYSTEM =====");
        System.out.println("1. Add Student");
        System.out.println("2. View Students");
        System.out.println("3. Add Teacher");
        System.out.println("4. View Teachers");
        System.out.println("5. Add Course");
        System.out.println("6. View Courses");
        System.out.println("7. Register Student to Course");
        System.out.println("8. Remove Student from Course");
        System.out.println("9. Add Student Grade");
        System.out.println("10. Calculate Student GPA");
        System.out.println("11. View Student Enrollments");
        System.out.println("12. View Course Students");
        System.out.println("13. Search Courses");
        System.out.println("14. View Statistics");
        System.out.println("15. Save Data");
        System.out.println("0. Exit");
    }

    private void loadDataOnStartup() {
        try {
            dataStorage.loadAll(teacherRepository, studentRepository, courseRepository, enrollmentRepository);
            System.out.println("Data loaded.");
        } catch (IOException e) {
            System.out.println("Failed to load data: " + e.getMessage());
        }
    }

    private void saveDataManually() {
        try {
            dataStorage.saveAll(teacherRepository, studentRepository, courseRepository, enrollmentRepository);
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void saveDataOnExit() {
        try {
            dataStorage.saveAll(teacherRepository, studentRepository, courseRepository, enrollmentRepository);
            System.out.println("Data saved automatically.");
        } catch (IOException e) {
            System.out.println("Warning: could not save data on exit: " + e.getMessage());
        }
    }

    private void addStudent() {
        System.out.println("Select student type: 1 - Undergraduate, 2 - Graduate");
        int type = readInt("Type: ");
        if (type != 1 && type != 2) {
            System.out.println("Invalid student type.");
            return;
        }

        String id = readNonEmpty("Enter student ID: ");
        if (studentRepository.existsById(id)) {
            System.out.println("Student with ID '" + id + "' already exists.");
            return;
        }

        String name = readNonEmpty("Enter full name: ");
        String email = readNonEmpty("Enter email: ");

        try {
            Student student;
            if (type == 1) {
                int year = readInt("Enter year of study (1-4): ");
                student = new UndergraduateStudent(id, name, email, year);
            } else {
                String topic = readNonEmpty("Enter research topic: ");
                student = new GraduateStudent(id, name, email, topic);
            }
            studentRepository.add(student);
            System.out.println("Student added: " + student.getId() + " (" + student.getName() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewStudents() {
        List<Student> students = new ArrayList<>(studentRepository.findAll());
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println("Sort by: 1 - Name (natural), 2 - GPA (high to low), 3 - ID");
        int sortChoice = readInt("Sort option: ");
        switch (sortChoice) {
            case 2 -> students.sort(StatisticsService.BY_GPA_DESC);
            case 3 -> students.sort(Comparator.comparing(Student::getId, String.CASE_INSENSITIVE_ORDER));
            default -> students.sort(Comparator.naturalOrder());
        }

        for (Student s : students) {
            String gpaText = s.getGrades().isEmpty()
                    ? "N/A"
                    : String.format(Locale.ROOT, "%.2f", gpaService.calculateGpa(s));
            System.out.printf(Locale.ROOT, "ID: %s | Name: %s | Email: %s | Type: %s | Level: %s | GPA: %s%n",
                    s.getId(), s.getName(), s.getEmail(), s.getPersonType(), s.getAcademicLevel(), gpaText);
        }
    }

    private void addTeacher() {
        String id = readNonEmpty("Enter teacher ID: ");
        if (teacherRepository.existsById(id)) {
            System.out.println("Teacher with ID '" + id + "' already exists.");
            return;
        }
        String name = readNonEmpty("Enter full name: ");
        String email = readNonEmpty("Enter email: ");
        String department = readNonEmpty("Enter department: ");

        try {
            Teacher teacher = new Teacher(id, name, email, department);
            teacherRepository.add(teacher);
            System.out.println("Teacher added: " + teacher.getId() + " (" + teacher.getName() + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewTeachers() {
        List<Teacher> teachers = teacherRepository.findAll();
        if (teachers.isEmpty()) {
            System.out.println("No teachers found.");
            return;
        }
        for (Teacher t : teachers) {
            System.out.printf("ID: %s | Name: %s | Email: %s | Department: %s%n",
                    t.getId(), t.getName(), t.getEmail(), t.getDepartment());
        }
    }

    private void addCourse() {
        String type = readNonEmpty("Enter course type (Lecture / Lab): ");
        String id = readNonEmpty("Enter course ID: ");
        if (courseRepository.existsById(id)) {
            System.out.println("Course with ID '" + id + "' already exists.");
            return;
        }
        String name = readNonEmpty("Enter course name: ");
        int capacity = readInt("Enter capacity: ");

        String teacherId = readNonEmpty("Enter teacher ID: ");
        Teacher teacher = teacherRepository.findById(teacherId).orElse(null);
        if (teacher == null) {
            System.out.println("Teacher with ID '" + teacherId + "' not found.");
            return;
        }

        DayOfWeek day = readDayOfWeek();
        LocalTime startTime = readTime("Enter start time (HH:mm, e.g. 09:00): ");
        LocalTime endTime = readTime("Enter end time (HH:mm, e.g. 10:30): ");

        String location = type.equalsIgnoreCase("LAB")
                ? readNonEmpty("Enter lab room: ")
                : readNonEmpty("Enter lecture hall: ");

        try {
            Course course = courseFactory.createCourse(
                    type, id, name, capacity, teacher, day, startTime, endTime, location
            );
            courseRepository.add(course);
            System.out.println("Course created: " + course.getId() + " - " + course.getName());
        } catch (IllegalArgumentException e) {
            System.out.println("Error creating course: " + e.getMessage());
        }
    }

    private void viewCourses() {
        List<Course> courses = courseRepository.findAll();
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        for (Course c : courses) {
            String extra = "";
            if (c instanceof Lecture lecture) {
                extra = "Hall: " + lecture.getHallName();
            } else if (c instanceof Lab lab) {
                extra = "Room: " + lab.getLabRoom();
            }
            System.out.printf("ID: %s | Name: %s | Type: %s | Teacher: %s | Enrolled: %d/%d | Schedule: %s | %s%n",
                    c.getId(),
                    c.getName(),
                    c.getCourseType(),
                    c.getTeacher().getName(),
                    c.getEnrolledStudents().size(),
                    c.getCapacity(),
                    c.getSchedule(),
                    extra);
        }
    }

    private void registerStudentToCourse() {
        String studentId = readNonEmpty("Enter student ID: ");
        String courseId = readNonEmpty("Enter course ID: ");
        try {
            Enrollment enrollment = registrationService.enrollStudent(studentId, courseId);
            System.out.println("Registered successfully on " + enrollment.getEnrollmentDate() + ".");
        } catch (CourseFullException | TimetableClashException | IllegalArgumentException | IllegalStateException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private void removeStudentFromCourse() {
        String studentId = readNonEmpty("Enter student ID: ");
        String courseId = readNonEmpty("Enter course ID: ");
        try {
            boolean removed = registrationService.cancelEnrollment(studentId, courseId);
            if (removed) {
                System.out.println("Enrollment cancelled.");
            } else {
                System.out.println("Enrollment record was not found.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void addStudentGrade() {
        String studentId = readNonEmpty("Enter student ID: ");
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) {
            System.out.println("Student with ID '" + studentId + "' not found.");
            return;
        }
        double grade = readDouble("Enter grade (0 - 100): ");
        try {
            gpaService.addGrade(student, grade);
            System.out.println("Grade added for " + student.getName() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void calculateStudentGpa() {
        String studentId = readNonEmpty("Enter student ID: ");
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) {
            System.out.println("Student with ID '" + studentId + "' not found.");
            return;
        }
        if (student.getGrades().isEmpty()) {
            System.out.println("Student has no grades yet. GPA: N/A");
        } else {
            System.out.printf(Locale.ROOT, "Student: %s | Grades: %s | GPA: %.2f%n",
                    student.getName(), student.getGrades(), gpaService.calculateGpa(student));
        }
    }

    private void viewStudentEnrollments() {
        String studentId = readNonEmpty("Enter student ID: ");
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) {
            System.out.println("Student with ID '" + studentId + "' not found.");
            return;
        }
        List<Enrollment> enrollments = registrationService.getEnrollmentsByStudent(studentId);
        if (enrollments.isEmpty()) {
            System.out.println("No enrollments for student " + student.getName() + ".");
            return;
        }
        System.out.println("Enrollments for " + student.getName() + " (" + student.getId() + "):");
        for (Enrollment e : enrollments) {
            Course c = e.getCourse();
            System.out.printf(" - [%s] %s (%s) | Schedule: %s | Date: %s%n",
                    c.getId(), c.getName(), c.getCourseType(), c.getSchedule(), e.getEnrollmentDate());
        }
    }

    private void viewCourseStudents() {
        String courseId = readNonEmpty("Enter course ID: ");
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) {
            System.out.println("Course with ID '" + courseId + "' not found.");
            return;
        }
        List<Enrollment> enrollments = registrationService.getEnrollmentsByCourse(courseId);
        if (enrollments.isEmpty()) {
            System.out.println("No students enrolled in course " + course.getName() + ".");
            return;
        }
        System.out.println("Students in " + course.getName() + " (" + course.getId() + "):");
        for (Enrollment e : enrollments) {
            Student s = e.getStudent();
            System.out.printf(" - [%s] %s (%s) | Enrolled: %s%n",
                    s.getId(), s.getName(), s.getPersonType(), e.getEnrollmentDate());
        }
    }

    private void searchCourses() {
        String query = readNonEmpty("Enter course name substring (or * for all): ");
        String searchTerm = "*".equals(query) ? "" : query;
        System.out.println("Filter by type (ALL / Lecture / Lab): ");
        String typeInput = scanner.nextLine().trim();
        String typeFilter = typeInput.isEmpty() ? "ALL" : typeInput;

        List<Course> matches = statisticsService.filterCourses(searchTerm, typeFilter);
        if (matches.isEmpty()) {
            System.out.println("No matching courses found.");
            return;
        }
        for (Course c : matches) {
            System.out.printf("ID: %s | Name: %s | Type: %s | Teacher: %s | %d/%d | %s%n",
                    c.getId(), c.getName(), c.getCourseType(), c.getTeacher().getName(),
                    c.getEnrolledStudents().size(), c.getCapacity(), c.getSchedule());
        }
    }

    private void viewStatistics() {
        System.out.println("Total students: " + statisticsService.getTotalStudents());
        System.out.println("Total courses: " + statisticsService.getTotalCourses());
        System.out.printf(Locale.ROOT, "Average GPA: %.2f%n", statisticsService.getAverageGpa());

        System.out.println("Most popular courses:");
        var ranking = statisticsService.getPopularCoursesRanking();
        if (ranking.isEmpty()) {
            System.out.println("  No courses available.");
        } else {
            int rank = 1;
            for (var item : ranking) {
                System.out.printf("  %d. %s (%s) - %d enrollments%n",
                        rank++, item.course().getName(), item.course().getId(), item.enrollmentCount());
            }
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (input != null && !input.isBlank()) {
                return input.trim();
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().replace(',', '.');
            try {
                double val = Double.parseDouble(line);
                if (Double.isNaN(val) || Double.isInfinite(val)) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private DayOfWeek readDayOfWeek() {
        while (true) {
            System.out.print("Enter day of week (MONDAY..SUNDAY): ");
            String input = scanner.nextLine().trim().toUpperCase(Locale.ROOT);
            try {
                return DayOfWeek.valueOf(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid day of week. Example: MONDAY, WEDNESDAY, FRIDAY.");
            }
        }
    }

    private LocalTime readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalTime.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid time format. Use HH:mm (e.g. 09:00 or 14:30).");
            }
        }
    }
}