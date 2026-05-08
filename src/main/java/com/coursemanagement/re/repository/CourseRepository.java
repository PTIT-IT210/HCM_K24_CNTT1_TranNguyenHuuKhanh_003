package com.coursemanagement.re.repository;

import com.coursemanagement.re.model.Course;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CourseRepository {
    private final List<Course> courses = new ArrayList<>();
    private Long nextId = 1L;

    public CourseRepository() {
        courses.add(new Course(1L, "Lập trình Java", "Nguyễn Văn A", 40, "java-course.jpg"));
        courses.add(new Course(2L, "Thiết kế Web", "Trần Thị B", 30, "web-design.png"));
        courses.add(new Course(3L, "Cơ sở dữ liệu", "Lê Văn C", 25, null));
        courses.add(new Course(4L, "Machine Learning", "Phạm Thị D", 50, "ml-course.jpg"));
        nextId = 5L;
    }

    public List<Course> findAll() {
        return new ArrayList<>(courses);
    }

    public Optional<Course> findById(Long id) {
        return courses.stream().filter(c -> c.getID().equals(id)).findFirst();
    }

    public Course save(Course course) {
        if (course.getID() == null) {
            course.setID(nextId++);
            courses.add(course);
        } else {
            courses.removeIf(c -> c.getID().equals(course.getID()));
            courses.add(course);
        }
        return course;
    }

    public void deleteById(Long id) {
        courses.removeIf(c -> c.getID().equals(id));
    }

    public List<Course> findByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String lowerKeyword = keyword.toLowerCase();
        return courses.stream()
                .filter(c -> c.getCourseName().toLowerCase().contains(lowerKeyword) ||
                             c.getInstructor().toLowerCase().contains(lowerKeyword))
                .toList();
    }
}
