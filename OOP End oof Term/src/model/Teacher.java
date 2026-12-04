package model;

public class Teacher extends Person {
    private final String department;

    public Teacher(String id, String name, String email, String department) {
        super(id, name, email);
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("Department cannot be null or blank.");
        }
        this.department = department.trim();
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getPersonType() {
        return "Teacher";
    }
}