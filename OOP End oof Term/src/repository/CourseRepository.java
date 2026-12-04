package repository;

import java.util.List;
import java.util.Optional;
import model.Course;

public class CourseRepository {
    private final Repository<Course> delegate;

    public CourseRepository() {
        this.delegate = new Repository<>();
    }

    public void add(Course course) {
        delegate.add(course);
    }

    public Optional<Course> findById(String id) {
        return delegate.findById(id);
    }

    public List<Course> findAll() {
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