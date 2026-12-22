package model;

public class Course {
    private String id;
    private String name;
    private double credits;
    private String time;
    private int capacity;
    private int selectedCount;


    public Course(String id, String name, double credits, String time, int capacity) {
        this.id = id;
        this.name = name;
        this.credits = credits;
        this.time = time;
        this.capacity = capacity;
        this.selectedCount = 0;
    }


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
    }
    public int getCapacity() {
        return this.capacity;
    }
    public int getSelectedCount() {
        return this.selectedCount;
    }




}
