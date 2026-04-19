package model;

public class Teacher {
    private int id;
    private int subjectId;
    private String name;
    private int allocatedHours;

    public Teacher(int id, int subjectId, String name, int hours) {
        this.id = id;
        this.subjectId = subjectId;
        this.name = name;
        this.allocatedHours = hours;
    }

    public int getId() { return id; }
    public int getSubjectId() { return subjectId; }
    public String getName() { return name; }
    public int getAllocatedHours() { return allocatedHours; }
}
