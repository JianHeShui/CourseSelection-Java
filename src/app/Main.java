package app;
import model.Course;
import model.Student;
import service.EnrollmentService;
import ui.ConsoleMenu;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Scanner;



public class Main {

    public static void main(String[] args) {
        System.out.println("学生选课系统");

        Map<String,Course> courses = createDefaultCourses();
        System.out.println("课程总数："+courses.size());

        Map<String, Student> students = createDefaultStudents();
        System.out.println("学生总数："+ students.size());

        EnrollmentService service = new EnrollmentService(courses, students);
        Scanner scanner = new Scanner(System.in);
        ConsoleMenu menu = new ConsoleMenu(scanner, service);
        menu.run();

    }

    private static void printCourse(Course course) {
        System.out.println(course.getId() + "," + course.getName() + "," +
                course.getCredits() + "," + course.getTime()
                + "," + course.getCapacity() + "," + course.getSelectedCount());
    }

    private static Map<String, Student> createDefaultStudents() {
        Map<String, Student> students = new LinkedHashMap<>();
        for (int i = 2024001; i <= 2024050; i++) {
            String id=String.valueOf(i);
            Student student= new Student(id);
            students.put(id,student);
        }
        return students;

    }
    private  static Map<String, Course> createDefaultCourses() {
        Map<String, Course> courses = new LinkedHashMap<>();
        Course course01 = new Course("C01", "Chinese", 3.0,
                "周一第3-4节", 30);
        Course course02 = new Course("C02", "English", 3.0,
                "周一第4-5节", 35);
        courses.put("C01",course01);
        courses.put("C02",course02);
        return courses;
    }

}









