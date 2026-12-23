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

    public boolean hasCourse(String courseId) {         //判重
        return selectedCourseIds.contains(courseId);
    }
    public boolean addCourse(String courseId) {         //添加课程
        return selectedCourseIds.add(courseId);
    }

    //创建选课副本表
    public Set<String> getSelectedCourseIds() {
        return new LinkedHashSet<>(selectedCourseIds);
    }

    //移除课程
    public boolean removeCourse(String courseId) {
        return selectedCourseIds.remove(courseId);
    }
}
