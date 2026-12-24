package storage;

import service.EnrollmentService;
import model.Course;
import model.Student;
import model.ClassTime;

import java.nio.charset.MalformedInputException;
import java.nio.file.AccessDeniedException;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TextDataStore {

    private static final int EXPECTED_COURSE_COUNT = 20;

    public static Map<String, Course> loadCourses(Path path)
            throws IOException {

        Map<String, Course> courses = new LinkedHashMap<>();

        List<String> lines = readLines(path);

        for (int i = 0; i < lines.size(); i++) {

            try {
                String line = lines.get(i);
                String[] parts = line.split(",", -1);//保留空字符串

                if (parts.length != 6) {
                    throw new IllegalArgumentException("课程字段数量错误");
                }

                String id = Course.normalizeId(parts[0]);
                String name = parts[1].trim();
                double credits = Double.parseDouble(parts[2]);
                String time = parts[3].trim();
                int capacity = Integer.parseInt(parts[4]);
                int savedCount = Integer.parseInt(parts[5]);

                // 检查格式
                if (id.isEmpty() || name.isEmpty()) {
                    throw new IllegalArgumentException("编号或名称不能为空");
                }

                if (credits < 1.0 || credits > 4.0
                        || credits * 2 % 1 != 0) {
                    throw new IllegalArgumentException("学分不合法");
                }

                if (capacity < 30 || capacity > 60) {
                    throw new IllegalArgumentException("课程容量不合法");
                }

                if (savedCount < 0 || savedCount > capacity) {
                    throw new IllegalArgumentException("已选人数不合法");
                }


                ClassTime.parse(time);

                if (courses.containsKey(id)) {
                    throw new IllegalArgumentException("课程编号重复");
                }

                Course course = new Course(
                        id, name, credits, time, capacity);

                courses.put(course.getId(), course);

            } catch (IllegalArgumentException e) {
                throw new IOException(
                        path + " 第" + (i + 1) + "行：" + e.getMessage(), e);
            }
        }
        //检查课程数目合法性
        if (courses.size() != EXPECTED_COURSE_COUNT) {
            throw new IOException(
                    path + " 应有 " + EXPECTED_COURSE_COUNT
                            + " 门课程，实际有 " + courses.size() + " 门");
        }

        return courses;
    }

    //读取校验
    private static List<String> readLines(Path path)
            throws IOException {

        if (Files.isDirectory(path)) {
            throw new IOException(
                    "无法读取 " + path + "，该路径是目录");
        }

        List<String> lines;

        try {
            lines = new ArrayList<>(
                    Files.readAllLines(path, StandardCharsets.UTF_8));

        } catch (MalformedInputException e) {
            throw new IOException(
                    "无法读取 " + path + "，请使用UTF-8编码", e);

        } catch (AccessDeniedException e) {
            throw new IOException(
                    "无法读取 " + path + "，请检查访问权限", e);

        } catch (IOException e) {
            throw new IOException(
                    "读取 " + path + " 失败：" + e.getMessage(), e);
        }

        if (lines.isEmpty()) {
            throw new IOException(path + " 为空，已停止加载");
        }

        if (lines.get(0).startsWith("\uFEFF")) {
            lines.set(0, lines.get(0).substring(1));//BOM处理
        }

        return lines;
    }

    //写入校验
    private static void writeLines(
            Path path, List<String> lines) throws IOException {

        try {
            Files.write(path, lines, StandardCharsets.UTF_8);

        } catch (AccessDeniedException e) {
            throw new IOException(
                    "无法写入 " + path + "，请检查只读属性和权限", e);

        } catch (IOException e) {
            throw new IOException(
                    "写入 " + path + " 失败：" + e.getMessage(), e);
        }
    }


    public static void restoreStudentSelections(
            Path path,
            Map<String, Student> students,
            Map<String, Course> courses) throws IOException {

        List<String> lines = readLines(path);

        Set<String> seenStudentIds = new HashSet<>();

        for (int i = 0; i < lines.size(); i++) {

            try {
                String[] parts = lines.get(i).split(",", -1);

                String studentId = parts[0].trim();
                Student student = students.get(studentId);

                if (student == null) {
                    throw new IllegalArgumentException("学号不存在");
                }

                if (!seenStudentIds.add(studentId)) {
                    throw new IllegalArgumentException("学生记录重复");
                }

                for (int j = 1; j < parts.length; j++) {

                    String courseId = Course.normalizeId(parts[j]);

                    if (courseId.isEmpty()) {
                        throw new IllegalArgumentException("课程编号不能为空");
                    }

                    Course course = courses.get(courseId);

                    if (course == null) {
                        throw new IllegalArgumentException("课程不存在：" + courseId);
                    }

                    if (student.hasCourse(course.getId())) {
                        throw new IllegalArgumentException("重复选课：" + courseId);
                    }

                    if (course.isFull()) {
                        throw new IllegalArgumentException("课程人数超过容量：" + courseId);
                    }

                    // 恢复选课记录
                    Course conflict =
                            EnrollmentService.findConflict(student, course, courses);

                    if (conflict != null) {
                        throw new IllegalArgumentException(
                                "学号 " + studentId + " 的课程 " + courseId
                                        + " 与 " + conflict.getId() + " 时间冲突");
                    }
                    student.addCourse(course.getId());
                    course.increaseSelectedCount();
                }

            } catch (IllegalArgumentException e) {
                throw new IOException(
                        path + " 第" + (i + 1) + "行：" + e.getMessage(), e);
            }
        }

        // 检查学生记录
        Set<String> missing = new LinkedHashSet<>(students.keySet());

        missing.removeAll(seenStudentIds);

        if (!missing.isEmpty()) {
            throw new IOException(path + " 缺少学生记录：" + missing);
        }

    }

    public static void saveCourses(
            Path path,
            Map<String, Course> courses) throws IOException {

        List<String> lines = new ArrayList<>();

        for (Course course : courses.values()) {

            String line = course.getId() + ","
                    + course.getName() + ","
                    + course.getCredits() + ","
                    + course.getTime() + ","
                    + course.getCapacity() + ","
                    + course.getSelectedCount();

            lines.add(line);
        }

        writeLines(path, lines);
    }
    public static void saveStudents(
            Path path,
            Map<String, Student> students) throws IOException {

        List<String> lines = new ArrayList<>();

        for (Student student : students.values()) {

            String line = student.getId();

            for (String courseId : student.getSelectedCourseIds()) {
                line += "," + courseId;
            }

            lines.add(line);
        }

        writeLines(path, lines);
    }
}
