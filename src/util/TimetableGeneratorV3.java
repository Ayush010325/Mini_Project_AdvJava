package util;

import java.util.*;
import java.util.logging.Logger;
import java.util.logging.Level;
import dao.SubjectDAO;
import dao.ConfigDAO;
import dao.TeacherDAO;
import model.Subject;
import model.Config;
import model.Teacher;

/**
 * TimetableGeneratorV3: Generates timetable with randomized subject distribution
 * and ONE teacher per slot constraint.
 * 
 * Algorithm:
 * 1. Fetch all subjects with their teachers and allocated hours
 * 2. Create a list of "slots to fill" where each subject appears as many times as its hours
 * 3. Shuffle the list randomly
 * 4. For each slot, pick the next subject from the shuffled list
 * 5. For that subject, pick ONE available teacher (not yet scheduled in this slot)
 * 6. Assign teacher to the slot
 */
public class TimetableGeneratorV3 {
    private static final Logger LOGGER = Logger.getLogger(TimetableGeneratorV3.class.getName());
    
    public static class SlotAllocation {
        public int dayIndex;
        public int slotIndex;
        public int subjectId;
        public int teacherId;
        public String subjectName;
        public String teacherName;
        
        public SlotAllocation(int dayIndex, int slotIndex, int subjectId, int teacherId, String subjectName, String teacherName) {
            this.dayIndex = dayIndex;
            this.slotIndex = slotIndex;
            this.subjectId = subjectId;
            this.teacherId = teacherId;
            this.subjectName = subjectName;
            this.teacherName = teacherName;
        }
    }
    
    /**
     * Generate timetable with randomized distribution
     * @return List of SlotAllocation objects representing the timetable
     */
    public static List<SlotAllocation> generate() {
        List<SlotAllocation> result = new ArrayList<>();
        
        try {
            // Step 1: Get configuration
            Config config = ConfigDAO.getConfig();
            if (config == null || config.getTotalSlots() <= 0) {
                LOGGER.warning("Configuration not set properly");
                return result;
            }
            
            int totalSlots = config.getTotalSlots();
            
            // Step 2: Get all subjects
            List<Subject> subjects = SubjectDAO.getAllSubjects();
            if (subjects == null || subjects.isEmpty()) {
                LOGGER.info("No subjects found");
                return result;
            }
            
            // Step 3: Build list of subject slots to fill (with randomization)
            List<SubjectSlotEntry> slotsToFill = buildShuffledSlotList(subjects);
            
            if (slotsToFill.size() != totalSlots) {
                LOGGER.warning("Total subject hours (" + slotsToFill.size() + 
                               ") doesn't match total slots (" + totalSlots + ")");
                return result; // Don't generate if mismatch
            }
            
            // Step 4: Allocate slots with teacher assignment
            result = allocateSlots(slotsToFill, totalSlots, subjects);
            
            LOGGER.info("Generated timetable with " + result.size() + " slot allocations");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error generating timetable", e);
        }
        
        return result;
    }
    
    /**
     * Build a shuffled list of subject slots
     * Each subject appears as many times as its total_hours
     */
    private static List<SubjectSlotEntry> buildShuffledSlotList(List<Subject> subjects) {
        List<SubjectSlotEntry> slots = new ArrayList<>();
        
        for (Subject subject : subjects) {
            // Each subject appears in the list 'hours' times
            for (int i = 0; i < subject.getHours(); i++) {
                slots.add(new SubjectSlotEntry(subject.getId(), subject.getName()));
            }
        }
        
        // Shuffle the list for randomized distribution
        Collections.shuffle(slots);
        
        LOGGER.info("Built shuffled slot list with " + slots.size() + " total slots");
        return slots;
    }
    
    /**
     * Allocate subjects and teachers to slots
     */
    private static List<SlotAllocation> allocateSlots(List<SubjectSlotEntry> slotsToFill, 
                                                        int totalSlots, 
                                                        List<Subject> subjects) {
        List<SlotAllocation> allocations = new ArrayList<>();
        Map<Integer, Subject> subjectMap = new HashMap<>();
        
        // Build subject map for quick lookup
        for (Subject s : subjects) {
            subjectMap.put(s.getId(), s);
        }
        
        // Track teacher usage: teacherName -> hoursUsed
        Map<String, Integer> teacherUsage = new HashMap<>();
        
        // Track teachers already in current slot (to prevent duplicate teacher in same slot)
        Set<Integer> teachersInCurrentSlot = new HashSet<>();
        
        int dayIndex = 0;
        int slotIndex = 0;
        
        for (SubjectSlotEntry entry : slotsToFill) {
            try {
                Subject subject = subjectMap.get(entry.subjectId);
                if (subject == null) {
                    LOGGER.warning("Subject not found: " + entry.subjectId);
                    continue;
                }
                
                // Get teachers for this subject
                List<Teacher> teachers = TeacherDAO.getTeachersBySubjectId(entry.subjectId);
                if (teachers == null || teachers.isEmpty()) {
                    LOGGER.warning("No teachers found for subject: " + subject.getName());
                    continue;
                }
                
                // Find available teacher (not exceeding allocated hours, not already in this slot)
                Teacher assignedTeacher = findAvailableTeacher(teachers, teacherUsage, teachersInCurrentSlot);
                
                if (assignedTeacher == null) {
                    LOGGER.warning("No available teacher for subject: " + subject.getName() + 
                                   " in slot [" + dayIndex + "][" + slotIndex + "]");
                    continue;
                }
                
                // Record allocation
                SlotAllocation alloc = new SlotAllocation(
                    dayIndex, slotIndex,
                    entry.subjectId, assignedTeacher.getId(),
                    subject.getName(), assignedTeacher.getName()
                );
                allocations.add(alloc);
                
                // Update teacher usage
                String teacherKey = assignedTeacher.getName();
                teacherUsage.put(teacherKey, teacherUsage.getOrDefault(teacherKey, 0) + 1);
                
                // Move to next slot
                slotIndex++;
                if (slotIndex >= 8) { // Assuming 8 slots per day (can be made configurable)
                    slotIndex = 0;
                    dayIndex++;
                    teachersInCurrentSlot.clear(); // Reset for new day/slot
                }
                
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Error allocating slot", e);
            }
        }
        
        return allocations;
    }
    
    /**
     * Find an available teacher for the subject
     * Rules:
     * 1. Teacher hasn't exceeded their allocated hours
     * 2. Teacher is not already assigned to this slot (prevents duplicate)
     */
    private static Teacher findAvailableTeacher(List<Teacher> teachers, 
                                                 Map<String, Integer> teacherUsage,
                                                 Set<Integer> teachersInCurrentSlot) {
        // Shuffle teachers for randomization
        List<Teacher> shuffledTeachers = new ArrayList<>(teachers);
        Collections.shuffle(shuffledTeachers);
        
        for (Teacher teacher : shuffledTeachers) {
            // Check if teacher already in this slot
            if (teachersInCurrentSlot.contains(teacher.getId())) {
                continue;
            }
            
            // Check if teacher hasn't exceeded allocated hours
            int usedHours = teacherUsage.getOrDefault(teacher.getName(), 0);
            if (usedHours < teacher.getAllocatedHours()) {
                teachersInCurrentSlot.add(teacher.getId());
                return teacher;
            }
        }
        
        return null;
    }
    
    /**
     * Inner class to represent a subject slot entry
     */
    private static class SubjectSlotEntry {
        int subjectId;
        String subjectName;
        
        SubjectSlotEntry(int subjectId, String subjectName) {
            this.subjectId = subjectId;
            this.subjectName = subjectName;
        }
    }
}
