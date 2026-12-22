package service;

import model.Course;
import model.Student;

import java.util.Map;

public class EnrollmentService {
    private Map<String, Course> courses;
    private Map<String, Student> students;
    public EnrollmentService(Map<String, Course> courses,
                             Map<String, Student> students)
    {
        this.courses = courses;
        this.students = students;
    }

    public Student findStudent(String studentId)
        {
        return students.get(studentId);
        }
}
