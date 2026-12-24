package model;
import java.util.Locale;

public class Course {
    private String id;
    private String name;
    private double credits;
    private String time;
    private int capacity;
    private int selectedCount;

    public Course(String id, String name, double credits, String time, int capacity) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("课程编号不能为空");
        }

        this.id = normalizeId(id);
        this.name = name;
        this.credits = credits;
        this.time = time;
        this.capacity = capacity;
        this.selectedCount = 0;
    }

    //从外部获取
    public String getId() {
        return this.id;
    }
    public String getName() {
        return this.name;
    }
    public double getCredits() {
        return this.credits;
    }
    public String getTime() {
        return this.time;
    }       //字符串时间
    public int getCapacity() {
        return this.capacity;
    }
    public int getSelectedCount() {
        return this.selectedCount;
    }
    public ClassTime getClassTime() {
        return ClassTime.parse(this.time);          //解析时间
    }

    //课程满否
    public boolean isFull() {
        return selectedCount >= capacity;
    }

    //选课判断
    public void increaseSelectedCount() {
        if (isFull()) {
            throw new IllegalStateException("课程已满");
        }
        selectedCount++;
    }

    //标准化编号 去空格 大写
    public static String normalizeId(String rawId) {
        return rawId.trim().toUpperCase(Locale.ROOT);
    }

    //减少已选人数
    public void decreaseSelectedCount() {
        if (selectedCount <= 0) {
            throw new IllegalStateException("已选人数不能小于0");
        }

        selectedCount--;
    }
}
