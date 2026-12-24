package app;
import model.Course;
import model.Student;
import service.EnrollmentService;
import ui.ConsoleMenu;
import storage.TextDataStore;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public class Main {

    public static void main(String[] args) {

        System.out.println("学生选课系统");

        Path coursePath = Path.of("courses.txt");
        Path studentPath = Path.of("students.txt");//创建路径

        try {
            // 初始化，加载课程
            Map<String, Course> courses;

            if (Files.notExists(coursePath)) {          //确认文件不存在
                courses = createDefaultCourses();       //创建默认数据
            } else {
                courses = TextDataStore.loadCourses(coursePath);
            }

            // 初始化学生
            Map<String, Student> students = createDefaultStudents();

            if (!Files.notExists(studentPath)) {
                TextDataStore.restoreStudentSelections(
                        studentPath, students, courses);
            }

            System.out.println("课程总数：" + courses.size());
            System.out.println("学生总数：" + students.size());

            // 启动系统
            EnrollmentService service =
                    new EnrollmentService(courses, students);

            Scanner scanner = new Scanner(System.in);

            ConsoleMenu menu = new ConsoleMenu(scanner, service);

            boolean normalExit = menu.run();

            // 退出保存
            if (normalExit) {
                TextDataStore.saveCourses(coursePath, courses);
                TextDataStore.saveStudents(studentPath, students);

                System.out.println("数据保存成功！");
            }

        } catch (IOException e) {
            System.out.println("数据读写失败：" + e.getMessage());
        }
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
    private static Map<String, Course> createDefaultCourses() {
        Map<String, Course> courses = new LinkedHashMap<>();

        addDefaultCourse(courses, new Course("C01", "Chinese", 3.0, "周一第3-4节", 30));
        addDefaultCourse(courses, new Course("C02", "English", 3.0, "周一第4-5节", 35));
        addDefaultCourse(courses, new Course("C03", "Mathematics", 4.0, "周二第3-4节", 40));
        addDefaultCourse(courses, new Course("C04", "Physics", 4.0, "周一第1-2节", 40));
        addDefaultCourse(courses, new Course("C05", "Chemistry", 3.0, "周二第1-2节", 30));
        addDefaultCourse(courses, new Course("C06", "Biology", 2.0, "周三第1-2节", 30));
        addDefaultCourse(courses, new Course("C07", "Art", 2.0, "周日第1-2节", 30));
        addDefaultCourse(courses, new Course("C08", "Music", 2.0, "周日第2-3节", 30));
        addDefaultCourse(courses, new Course("C09", "History", 2.5, "周三第3-4节", 35));
        addDefaultCourse(courses, new Course("C10", "Geography", 2.5, "周四第1-2节", 35));
        addDefaultCourse(courses, new Course("C11", "Java", 4.0, "周四第3-4节", 40));
        addDefaultCourse(courses, new Course("C12", "C Programming", 4.0, "周五第1-2节", 40));
        addDefaultCourse(courses, new Course("C13", "Database", 3.0, "周五第3-4节", 30));
        addDefaultCourse(courses, new Course("C14", "Computer Network", 3.0, "周六第1-2节", 30));
        addDefaultCourse(courses, new Course("C15", "Psychology", 2.0, "周六第3-4节", 30));
        addDefaultCourse(courses, new Course("C16", "Economics", 3.0, "周一第5-6节", 40));
        addDefaultCourse(courses, new Course("C17", "Philosophy", 2.0, "周二第5-6节", 30));
        addDefaultCourse(courses, new Course("C18", "PE", 1.0, "周三第5-6节", 50));
        addDefaultCourse(courses, new Course("C19", "Design", 2.0, "周四第5-6节", 30));
        addDefaultCourse(courses, new Course("C20", "AI", 3.5, "周五第5-6节", 30));

        return courses;
    }

    private static void addDefaultCourse(
            Map<String, Course> courses, Course course) {

        courses.put(course.getId(), course);
    }

}









