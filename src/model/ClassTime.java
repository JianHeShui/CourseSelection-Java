package model;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class ClassTime {
    private int dayOfWeek;                  //星期几
    private int startSection;               //开始节次
    private int endSection;                 //结束节次

    public ClassTime(int dayOfWeek, int startSection, int endSection)
    {
        if (dayOfWeek < 1 || dayOfWeek > 7) {
            throw new IllegalArgumentException("星期编号必须在 1 到 7 之间");
        }
        if (startSection < 1 || startSection > 8 || endSection < 1 || endSection > 8) {
            throw new IllegalArgumentException("开始节次和结束节次必须在 1 到 8 之间");
        }
        if (startSection > endSection) {
            throw new IllegalArgumentException("开始节次不能晚于结束节次");
        }
        this.dayOfWeek = dayOfWeek;
        this.startSection = startSection;
        this.endSection = endSection;
    }
    public int getDayOfWeek() {
        return dayOfWeek;
    }
    public int getStartSection()
        {
        return startSection;
        }
    public int getEndSection()
        {
        return endSection;
        }

    public static ClassTime parse(String text) {        //解析时间
        Pattern pattern = Pattern.compile(              //创建匹配规则
                "周([一二三四五六日])第(\\d+)-(\\d+)节");

        Matcher matcher = pattern.matcher(text);
        if (!matcher.matches()) {                       //判断正则
            throw new IllegalArgumentException("上课时间格式错误：" + text);
        }
        int dayOfWeek = "一二三四五六日".indexOf(matcher.group(1)) + 1;    //星期编号

        int startSection = Integer.parseInt(matcher.group(2));      //开始节次编号

        int endSection = Integer.parseInt(matcher.group(3));        //结束节次编号
        return new ClassTime(dayOfWeek, startSection, endSection);
    }

    public boolean conflictsWith(ClassTime other) {         //冲突判断
        if (this.dayOfWeek != other.dayOfWeek) {
            return false;
        }
        return this.startSection <= other.endSection
                && other.startSection <= this.endSection;

    }
}
