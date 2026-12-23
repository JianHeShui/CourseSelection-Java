package ui;

import model.Student;
import service.EnrollmentService;
import model.Course;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private Scanner scanner;
    private EnrollmentService service;
    public ConsoleMenu(Scanner scanner, EnrollmentService service) {
        this.scanner = scanner;
        this.service = service;
    }

    public boolean run() {        //进入系统，验证学生身份
        while (true) {
            System.out.print("请输入学号（输入0退出）：");
            if (!scanner.hasNextLine()) {
                return false;
            }
            String studentId = scanner.nextLine().trim();
            if (studentId.equals("0")) {
                return true;
            }
            Student student = service.findStudent(studentId);
            if (student == null) {
                System.out.println("学号不存在，请重新输入！");
                continue;
            }
            return  runMenu(student);
        }
    }

    private boolean runMenu(Student student)
    {
        while (true) {
            System.out.println("========== 学生选课系统 ==========");
            System.out.println("当前学生：" + student.getId());
            System.out.println("1. 浏览课程");
            System.out.println("2. 选课");
            System.out.println("3. 退课");
            System.out.println("4. 查看个人课表");
            System.out.println("0. 退出系统");
            System.out.println("==================================");
            System.out.print("请选择：");
            if (!scanner.hasNextLine()) {
                return false;
            }

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    printCourses();
                    break;

                case "2": {
                    System.out.print("请输入要选择的课程编号：");

                    if (!scanner.hasNextLine()) {
                        return false;
                    }

                    String courseId = scanner.nextLine().trim();

                    String result = service.enroll(student, courseId);

                    System.out.println(result);
                    break;
                }

                case "3": {
                    System.out.print("请输入要退选的课程编号：");

                    if (!scanner.hasNextLine()) {
                        return false;
                    }

                    String courseId = scanner.nextLine().trim();

                    String result = service.drop(student, courseId);

                    System.out.println(result);
                    break;
                }

                case "4":
                    printSchedule(student);
                    break;

                case "0":
                    return true;

                default:
                    System.out.println("无效选项，请重新输入！");
            }
        }

    }

    //浏览课程
    private void printCourses()
    {
        List<Course> courses = service.listCourses();
        System.out.printf("%-6s %-15s %-6s %-16s %-6s %-6s%n",
                "编号", "名称", "学分", "上课时间", "容量", "已选人数");
        for (Course course : courses) {
            System.out.printf("%-6s %-15s %-6.1f %-16s %-6d %-6d%n",
                    course.getId(),
                    course.getName(),
                    course.getCredits(),
                    course.getTime(),
                    course.getCapacity(),
                    course.getSelectedCount());
        }
    }

    //打印个人课表
    private void printSchedule(Student student) {
        List<Course> selectedCourses =
                service.listSelectedCourses(student);

        if (selectedCourses.isEmpty()) {
            System.out.println("当前没有已选课程！");
            return;
        }

        String[] weekNames = {
                "周一", "周二", "周三", "周四",
                "周五", "周六", "周日"
        };

        System.out.println("========== 个人课表 ==========");

        for (int day = 1; day <= 7; day++) {

            boolean printed = false;

            for (Course course : selectedCourses) {

                if (course.getClassTime().getDayOfWeek() == day) {

                    if (!printed) {
                        System.out.println(weekNames[day - 1]);
                        printed = true;
                    }

                    System.out.printf("  %-15s %-16s %.1f学分%n",
                            course.getName(),
                            course.getTime(),
                            course.getCredits());
                }
            }
        }
    }
}
