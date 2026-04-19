package model;

public class Subject {
    private final int id;
    private final String name;
    private final int hours;
    private final String teachers;          // comma-separated list of teachers
    private final String teacherHours;      // comma-separated hours for each teacher (e.g., "2,2,1")
    private final String timeSlot;          // time slot string

    public Subject(int id, String name, int hours, String teachers, String teacherHours, String timeSlot) {
        this.id = id;
        this.name = name;
        this.hours = hours;
        this.teachers = teachers;
        this.teacherHours = teacherHours;
        this.timeSlot = timeSlot;
    }

    public int getId() { 
        return id; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public int getHours() { 
        return hours; 
    }
    
    public String getTeachers() { 
        return teachers; 
    }
    
    public String getTeacherHours() {
        return teacherHours;
    }
    
    public String getTimeSlot() {
        return timeSlot;
    }
    
    public String[] getTeacherArray() {
        if (teachers == null || teachers.isEmpty()) {
            return new String[0];
        }
        return teachers.split(",\\s*");
    }
    
    public int[] getTeacherHoursArray() {
        if (teacherHours == null || teacherHours.isEmpty()) {
            return new int[0];
        }
        String[] hoursStr = teacherHours.split(",\\s*");
        int[] hours = new int[hoursStr.length];
        for (int i = 0; i < hoursStr.length; i++) {
            try {
                hours[i] = Integer.parseInt(hoursStr[i]);
            } catch (NumberFormatException e) {
                hours[i] = 0;
            }
        }
        return hours;
    }
}