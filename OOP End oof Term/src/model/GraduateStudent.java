package model;

public class GraduateStudent extends Student {
    private final String researchTopic;

    public GraduateStudent(String id, String name, String email, String researchTopic) {
        super(id, name, email);
        if (researchTopic == null || researchTopic.isBlank()) {
            throw new IllegalArgumentException("Research topic cannot be null or blank.");
        }
        this.researchTopic = researchTopic.trim();
    }

    public String getResearchTopic() {
        return researchTopic;
    }

    @Override
    public String getPersonType() {
        return "Graduate Student";
    }

    @Override
    public String getAcademicLevel() {
        return "Master (" + researchTopic + ")";
    }
}