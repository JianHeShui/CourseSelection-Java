package service;

import model.ClassTime;
import model.Course;
import model.Student;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class EnrollmentService {
    private Map<String, Course> courses;
    private Map<String, Student> students;

    public EnrollmentService(Map<String, Course> courses,
                             Map<String, Student> students) {
        this.courses = courses;
        this.students = students;
    }

    //查找学号
    public Student findStudent(String studentId) {
        return students.get(studentId);
    }

    //查找课程编号
    public Course findCourse(String courseId) {
        return courses.get(courseId);
    }

    //课程排序 先学分后编号
    public List<Course> listCourses() {
        List<Course> courseList = new ArrayList<>(courses.values());
        courseList.sort((a, b) -> {
            int result = Double.compare(b.getCredits(), a.getCredits());

            if (result == 0) {
                return a.getId().compareTo(b.getId());
            }

            return result;
        });

        return courseList;
    }

    //已选课程表
    public List<Course> listSelectedCourses(Student student) {
        List<Course> selectedCourses = new ArrayList<>();

        for (String courseId : student.getSelectedCourseIds()) {
            Course course = findCourse(courseId);

            if (course != null) {
                selectedCourses.add(course);
            }
        }

        return selectedCourses;
    }

    //选课操作
    public String enroll(Student student, String courseId) {
        if (courseId == null || courseId.trim().isEmpty()) {
            return "课程编号不能为空！";
        }

        Course course = findCourse(Course.normalizeId(courseId));   //创建依赖对象

        if (course == null) {
            return "课程不存在！";
        }
        if (course.isFull()) {
            return "课程已满，选课失败！";
        }
        if (student.hasCourse(course.getId())) {
            return "您已经选择了该课程！";
        }
        ClassTime newTime = course.getClassTime();

        for (Course selectedCourse : listSelectedCourses(student)) {
            if (newTime.conflictsWith(selectedCourse.getClassTime())) {
                return "与课程 " + selectedCourse.getName() + " 时间冲突！";
            }
        }
        student.addCourse(course.getId());
        course.increaseSelectedCount();

        return "选课成功！";
    }

    //退课操作
    public String drop(Student student, String courseId) {

        if (courseId == null || courseId.trim().isEmpty()) {
            return "课程编号不能为空！";
        }

        Course course = findCourse(Course.normalizeId(courseId));

        if (course == null) {
            return "课程不存在！";
        }

        if (!student.hasCourse(course.getId())) {
            return "您尚未选择该课程！";
        }

        if (course.getSelectedCount() <= 0) {
            return "课程选课数据异常，退课失败！";
        }

        if (student.removeCourse(course.getId())) {
            course.decreaseSelectedCount();
            return "退课成功！";
        }

        return "退课失败！";
    }
}
