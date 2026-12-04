package model;

import interfaces.Identifiable;
import java.util.Objects;

public abstract class Person implements Identifiable {
    private final String id;
    private final String name;
    private final String email;

    protected Person(String id, String name, String email) {
        this.id = requireNonBlank(id, "ID cannot be null or blank.");
        this.name = requireNonBlank(name, "Name cannot be null or blank.");
        this.email = requireNonBlank(email, "Email cannot be null or blank.");
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    @Override
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public abstract String getPersonType();

    @Override
    public String toString() {
        return getPersonType() + "{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Person person)) {
            return false;
        }
        return id.equals(person.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}