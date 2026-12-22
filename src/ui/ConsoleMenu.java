package ui;

import model.Student;
import service.EnrollmentService;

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
                    System.out.println("浏览课程");
                    break;

                case "2":
                    System.out.println("选课");
                    break;

                case "3":
                    System.out.println("退课");
                    break;

                case "4":
                    System.out.println("个人课表");
                    break;

                case "0":
                    return true;

                default:
                    System.out.println("无效选项，请重新输入！");
            }
        }

    }
}
