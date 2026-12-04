package model;

public class UndergraduateStudent extends Student {
    private final int yearOfStudy;

    public UndergraduateStudent(String id, String name, String email, int yearOfStudy) {
        super(id, name, email);
        if (yearOfStudy < 1 || yearOfStudy > 4) {
            throw new IllegalArgumentException("Undergraduate year of study must be between 1 and 4.");
        }
        this.yearOfStudy = yearOfStudy;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    @Override
    public String getPersonType() {
        return "Undergraduate Student";
    }

    @Override
    public String getAcademicLevel() {
        return "Bachelor (Year " + yearOfStudy + ")";
    }
}