package model;

public class Config {
    private int slotDurationMinutes;
    private int breakDurationMinutes;
    private int breakAfterSlots;
    private int totalSlots;
    private String startTime;
    private String endTime;
    private int numberOfDays;
    private int numberOfBreaks;
    private String breakDurations;

    // Constructor with old break parameters (for backward compatibility)
    public Config(int slotDuration, int breakDuration, int breakAfter, int total) {
        this.slotDurationMinutes = slotDuration;
        this.breakDurationMinutes = breakDuration;
        this.breakAfterSlots = breakAfter;
        this.totalSlots = total;
        this.startTime = "08:00";
        this.endTime = "16:00";
        this.numberOfDays = 5;
        this.numberOfBreaks = 0;
        this.breakDurations = "";
    }

    // Constructor with time fields (for backward compatibility)
    public Config(int slotDuration, int breakDuration, int breakAfter, int total, String startTime, String endTime) {
        this.slotDurationMinutes = slotDuration;
        this.breakDurationMinutes = breakDuration;
        this.breakAfterSlots = breakAfter;
        this.totalSlots = total;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfDays = 5;
        this.numberOfBreaks = 0;
        this.breakDurations = "";
    }

    // Constructor with numberOfDays (for backward compatibility)
    public Config(int slotDuration, int breakDuration, int breakAfter, int total, String startTime, String endTime, int numberOfDays) {
        this.slotDurationMinutes = slotDuration;
        this.breakDurationMinutes = breakDuration;
        this.breakAfterSlots = breakAfter;
        this.totalSlots = total;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfDays = numberOfDays;
        this.numberOfBreaks = 0;
        this.breakDurations = "";
    }

    // New constructor with break durations list
    public Config(int slotDuration, String breakDurationsStr, int numberOfBreaks, int total, String startTime, String endTime, int numberOfDays) {
        this.slotDurationMinutes = slotDuration;
        this.breakDurationMinutes = 0; // Deprecated
        this.breakAfterSlots = 0; // Deprecated
        this.totalSlots = total;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfDays = numberOfDays;
        this.numberOfBreaks = numberOfBreaks;
        this.breakDurations = breakDurationsStr;
    }

    public int getSlotDurationMinutes() { return slotDurationMinutes; }
    public int getBreakDurationMinutes() { return breakDurationMinutes; }
    public int getBreakAfterSlots() { return breakAfterSlots; }
    public int getTotalSlots() { return totalSlots; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public int getNumberOfDays() { return numberOfDays; }
    public int getNumberOfBreaks() { return numberOfBreaks; }
    public String getBreakDurations() { return breakDurations; }

    public int getSlotsPerDay() {
        if (numberOfDays <= 0) return totalSlots;
        return (int) Math.ceil((double) totalSlots / numberOfDays);
    }

    public void setSlotDurationMinutes(int val) { this.slotDurationMinutes = val; }
    public void setBreakDurationMinutes(int val) { this.breakDurationMinutes = val; }
    public void setBreakAfterSlots(int val) { this.breakAfterSlots = val; }
    public void setTotalSlots(int val) { this.totalSlots = val; }
    public void setStartTime(String val) { this.startTime = val; }
    public void setEndTime(String val) { this.endTime = val; }
    public void setNumberOfDays(int val) { this.numberOfDays = val; }
    public void setNumberOfBreaks(int val) { this.numberOfBreaks = val; }
    public void setBreakDurations(String val) { this.breakDurations = val; }
}
