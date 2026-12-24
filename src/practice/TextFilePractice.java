package practice;

import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class TextFilePractice {

    public static void main(String[] args) {

        Path path = Path.of("practice-students.txt");//创建路径

        List<String> lines = new ArrayList<>();

        lines.add("2024001,C01,C03");
        lines.add("2024002");

        try {
            Files.write(path, lines, StandardCharsets.UTF_8);// 写入文件
            List<String> loadedLines =
                    Files.readAllLines(path, StandardCharsets.UTF_8);// 读取文件

            for (String line : loadedLines) {

                String[] parts = line.split(",", -1);

                System.out.println("学号：" + parts[0]);

                for (int i = 1; i < parts.length; i++) {        //part【0】为学号
                    System.out.println("已选课程：" + parts[i]);
                }
            }

        } catch (IOException e) {
            System.out.println("文件读写失败：" + e.getMessage());
        }
    }
}