package model;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Set;

public class Student {
    private String id;
    private Set<String> selectedCourseIds;

    public Student(String id) {
        this.id = id;
        this.selectedCourseIds = new LinkedHashSet<>();
    }

    public String getId() {
        return this.id;
    }

    public boolean hasCourse(String courseId) {
        return selectedCourseIds.contains(courseId);
    }
    public boolean addCourse(String courseId) {
        return selectedCourseIds.add(courseId);
    }
}
