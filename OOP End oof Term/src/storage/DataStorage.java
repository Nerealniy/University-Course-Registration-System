package storage;

import exceptions.CourseFullException;
import exceptions.TimetableClashException;
import factory.CourseFactory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

public class DataStorage {
    private static final String DELIMITER = "\\|";
    private static final String SEP = "|";

    private final Path dataDir;
    private final Path teachersFile;
    private final Path studentsFile;
    private final Path coursesFile;
    private final Path enrollmentsFile;
    private final CourseFactory courseFactory;

    public DataStorage() {
        this("data", new CourseFactory());
    }

    public DataStorage(String dataDirectory, CourseFactory courseFactory) {
        if (dataDirectory == null || dataDirectory.isBlank()) {
            throw new IllegalArgumentException("Data directory cannot be null or blank.");
        }
        if (courseFactory == null) {
            throw new IllegalArgumentException("CourseFactory cannot be null.");
        }
        this.dataDir = Paths.get(dataDirectory.trim());
        this.teachersFile = dataDir.resolve("teachers.txt");
        this.studentsFile = dataDir.resolve("students.txt");
        this.coursesFile = dataDir.resolve("courses.txt");
        this.enrollmentsFile = dataDir.resolve("enrollments.txt");
        this.courseFactory = courseFactory;
    }

    public void ensureStorageFilesExist() throws IOException {
        Files.createDirectories(dataDir);
        createIfMissing(teachersFile);
        createIfMissing(studentsFile);
        createIfMissing(coursesFile);
        createIfMissing(enrollmentsFile);
    }

    private void createIfMissing(Path file) throws IOException {
        if (Files.notExists(file)) {
            Files.createFile(file);
        }
    }

    public void saveAll(
            Repository<Teacher> teacherRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository
    ) throws IOException {
        if (teacherRepository == null || studentRepository == null
                || courseRepository == null || enrollmentRepository == null) {
            throw new IllegalArgumentException("Repositories cannot be null.");
        }
        ensureStorageFilesExist();
        writeTeachers(teacherRepository.findAll());
        writeStudents(studentRepository.findAll());
        writeCourses(courseRepository.findAll());
        writeEnrollments(enrollmentRepository.findAll());
    }

    private void writeTeachers(List<Teacher> teachers) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(teachersFile, StandardCharsets.UTF_8)) {
            for (Teacher t : teachers) {
                writer.write(String.join(SEP,
                        sanitize(t.getId()),
                        sanitize(t.getName()),
                        sanitize(t.getEmail()),
                        sanitize(t.getDepartment())));
                writer.newLine();
            }
        }
    }

    private void writeStudents(List<Student> students) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(studentsFile, StandardCharsets.UTF_8)) {
            for (Student s : students) {
                String gradesJoined = s.getGrades().stream()
                        .map(String::valueOf)
                        .reduce((a, b) -> a + "," + b)
                        .orElse("");

                if (s instanceof UndergraduateStudent undergrad) {
                    writer.write(String.join(SEP,
                            "UNDERGRAD",
                            sanitize(undergrad.getId()),
                            sanitize(undergrad.getName()),
                            sanitize(undergrad.getEmail()),
                            String.valueOf(undergrad.getYearOfStudy()),
                            gradesJoined));
                } else if (s instanceof GraduateStudent grad) {
                    writer.write(String.join(SEP,
                            "GRAD",
                            sanitize(grad.getId()),
                            sanitize(grad.getName()),
                            sanitize(grad.getEmail()),
                            sanitize(grad.getResearchTopic()),
                            gradesJoined));
                }
                writer.newLine();
            }
        }
    }

    private void writeCourses(List<Course> courses) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(coursesFile, StandardCharsets.UTF_8)) {
            for (Course c : courses) {
                String type = c.getCourseType().toUpperCase();
                String roomOrHall = "";
                if (c instanceof Lecture lecture) {
                    roomOrHall = lecture.getHallName();
                } else if (c instanceof Lab lab) {
                    roomOrHall = lab.getLabRoom();
                }

                writer.write(String.join(SEP,
                        type,
                        sanitize(c.getId()),
                        sanitize(c.getName()),
                        String.valueOf(c.getCapacity()),
                        sanitize(c.getTeacher().getId()),
                        c.getSchedule().getDayOfWeek().name(),
                        c.getSchedule().getStartTime().toString(),
                        c.getSchedule().getEndTime().toString(),
                        sanitize(roomOrHall)));
                writer.newLine();
            }
        }
    }

    private void writeEnrollments(List<Enrollment> enrollments) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(enrollmentsFile, StandardCharsets.UTF_8)) {
            for (Enrollment e : enrollments) {
                writer.write(String.join(SEP,
                        sanitize(e.getStudent().getId()),
                        sanitize(e.getCourse().getId()),
                        e.getEnrollmentDate().toString()));
                writer.newLine();
            }
        }
    }

    public void loadAll(
            Repository<Teacher> teacherRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository
    ) throws IOException {
        if (teacherRepository == null || studentRepository == null
                || courseRepository == null || enrollmentRepository == null) {
            throw new IllegalArgumentException("Repositories cannot be null.");
        }
        ensureStorageFilesExist();

        Map<String, Teacher> teachersById = new HashMap<>();
        for (Teacher existing : teacherRepository.findAll()) {
            teachersById.put(existing.getId(), existing);
        }

        loadTeachers(teachersFile, teacherRepository, teachersById);
        loadStudents(studentsFile, studentRepository);
        loadCourses(coursesFile, courseRepository, teachersById);
        loadEnrollments(enrollmentsFile, studentRepository, courseRepository, enrollmentRepository);
    }

    private void loadTeachers(Path file, Repository<Teacher> repo, Map<String, Teacher> index) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER, -1);
                if (parts.length < 4) {
                    System.err.println("Skipping corrupted teacher record at line " + lineNumber);
                    continue;
                }
                try {
                    Teacher teacher = new Teacher(parts[0], parts[1], parts[2], parts[3]);
                    if (repo.existsById(teacher.getId())) {
                        System.err.println("Duplicate teacher ID skipped at line " + lineNumber + ": " + teacher.getId());
                        continue;
                    }
                    repo.add(teacher);
                    index.put(teacher.getId(), teacher);
                } catch (IllegalArgumentException ex) {
                    System.err.println("Invalid teacher data at line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }
    }

    private void loadStudents(Path file, StudentRepository repo) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER, -1);
                if (parts.length < 5) {
                    System.err.println("Skipping corrupted student record at line " + lineNumber);
                    continue;
                }
                try {
                    String type = parts[0].trim().toUpperCase();
                    Student student;
                    if ("UNDERGRAD".equals(type)) {
                        int year = Integer.parseInt(parts[4].trim());
                        student = new UndergraduateStudent(parts[1], parts[2], parts[3], year);
                    } else if ("GRAD".equals(type)) {
                        student = new GraduateStudent(parts[1], parts[2], parts[3], parts[4]);
                    } else {
                        System.err.println("Unknown student type at line " + lineNumber + ": " + parts[0]);
                        continue;
                    }

                    if (repo.existsById(student.getId())) {
                        System.err.println("Duplicate student ID skipped at line " + lineNumber + ": " + student.getId());
                        continue;
                    }

                    if (parts.length >= 6 && !parts[5].isBlank()) {
                        String[] gradeTokens = parts[5].split(",");
                        for (String token : gradeTokens) {
                            if (!token.isBlank()) {
                                student.addGrade(Double.parseDouble(token.trim()));
                            }
                        }
                    }
                    repo.add(student);
                } catch (IllegalArgumentException ex) {
                    System.err.println("Invalid student data at line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }
    }

    private void loadCourses(Path file, CourseRepository repo, Map<String, Teacher> teachersById) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER, -1);
                if (parts.length < 9) {
                    System.err.println("Skipping corrupted course record at line " + lineNumber);
                    continue;
                }
                try {
                    String type = parts[0].trim();
                    String id = parts[1].trim();
                    String name = parts[2].trim();
                    int capacity = Integer.parseInt(parts[3].trim());
                    Teacher teacher = teachersById.get(parts[4].trim());
                    if (teacher == null) {
                        System.err.println("Missing teacher '" + parts[4].trim() + "' for course at line " + lineNumber);
                        continue;
                    }
                    DayOfWeek day = DayOfWeek.valueOf(parts[5].trim().toUpperCase());
                    LocalTime start = LocalTime.parse(parts[6].trim());
                    LocalTime end = LocalTime.parse(parts[7].trim());
                    String room = parts[8].trim();

                    Course course = courseFactory.createCourse(
                            type, id, name, capacity, teacher, day, start, end, room
                    );
                    if (repo.existsById(course.getId())) {
                        System.err.println("Duplicate course ID skipped at line " + lineNumber + ": " + course.getId());
                        continue;
                    }
                    repo.add(course);
                } catch (IllegalArgumentException | DateTimeException ex) {
                    System.err.println("Invalid course data at line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }
    }

    private void loadEnrollments(
            Path file,
            StudentRepository studentRepo,
            CourseRepository courseRepo,
            EnrollmentRepository enrollmentRepo
    ) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER, -1);
                if (parts.length < 3) {
                    System.err.println("Skipping corrupted enrollment record at line " + lineNumber);
                    continue;
                }
                try {
                    Student student = studentRepo.findById(parts[0].trim()).orElse(null);
                    Course course = courseRepo.findById(parts[1].trim()).orElse(null);
                    if (student == null || course == null) {
                        System.err.println("Orphaned enrollment at line " + lineNumber);
                        continue;
                    }
                    LocalDate date = LocalDate.parse(parts[2].trim());
                    course.enrollStudent(student);
                    enrollmentRepo.add(new Enrollment(student, course, date));
                } catch (IllegalArgumentException | DateTimeException | CourseFullException | TimetableClashException ex) {
                    System.err.println("Failed to restore enrollment at line " + lineNumber + ": " + ex.getMessage());
                }
            }
        }
    }

    private String sanitize(String value) {
        return value == null ? "" : value.replace("|", "/").trim();
    }
}