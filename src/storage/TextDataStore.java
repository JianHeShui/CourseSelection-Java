package storage;


import model.Course;
import model.Student;
import model.ClassTime;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class TextDataStore {

    public static Map<String, Course> loadCourses(Path path)
            throws IOException {

        Map<String, Course> courses = new LinkedHashMap<>();

        List<String> lines =
                Files.readAllLines(path, StandardCharsets.UTF_8);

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

        return courses;
    }
    public static void restoreStudentSelections(
            Path path,
            Map<String, Student> students,
            Map<String, Course> courses) throws IOException {

        List<String> lines =
                Files.readAllLines(path, StandardCharsets.UTF_8);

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
                    student.addCourse(course.getId());
                    course.increaseSelectedCount();
                }

            } catch (IllegalArgumentException e) {
                throw new IOException(
                        path + " 第" + (i + 1) + "行：" + e.getMessage(), e);
            }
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

        Files.write(path, lines, StandardCharsets.UTF_8);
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

        Files.write(path, lines, StandardCharsets.UTF_8);
    }
}
