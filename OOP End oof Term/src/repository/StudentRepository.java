package repository;

import java.util.List;
import java.util.Optional;
import model.Student;

public class StudentRepository {
    private final Repository<Student> delegate;

    public StudentRepository() {
        this.delegate = new Repository<>();
    }

    public void add(Student student) {
        delegate.add(student);
    }

    public Optional<Student> findById(String id) {
        return delegate.findById(id);
    }

    public List<Student> findAll() {
        return delegate.findAll();
    }

    public boolean remove(String id) {
        return delegate.remove(id);
    }

    public boolean existsById(String id) {
        return delegate.existsById(id);
    }

    public int count() {
        return delegate.count();
    }
}