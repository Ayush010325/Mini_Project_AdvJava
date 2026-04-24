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
    
    public static List<SlotAllocation> generate() {
        List<SlotAllocation> result = new ArrayList<>();
        try {
            Config config = ConfigDAO.getConfig();
            if (config == null || config.getTotalSlots() <= 0) return result;
            
            List<Subject> subjects = SubjectDAO.getAllSubjects();
            if (subjects == null || subjects.isEmpty()) return result;
            
            // Build the list of all required lecture slots
            List<SubjectSlotEntry> slotsToFill = new ArrayList<>();
            int slotDuration = config.getSlotDurationMinutes();
            if (slotDuration <= 0) slotDuration = 60; // Safety fallback

            for (Subject s : subjects) {
                int count = (s.getHours() * 60) / slotDuration;
                for (int j = 0; j < count; j++) {
                    slotsToFill.add(new SubjectSlotEntry(s.getId(), s.getName()));
                }
            }

            // Fill remaining with 'Free'
            while (slotsToFill.size() < config.getTotalSlots()) {
                slotsToFill.add(new SubjectSlotEntry(-1, "Free"));
            }
            
            // Truncate if overcapacity
            if (slotsToFill.size() > config.getTotalSlots()) {
                slotsToFill = new ArrayList<>(slotsToFill.subList(0, config.getTotalSlots()));
            }
            
            // Shuffle for distribution
            Collections.shuffle(slotsToFill);
            
            // Prepare teacher rotation maps
            Map<Integer, Integer> teacherRotationIndex = new HashMap<>();
            
            // Allocate teachers and positions
            int slotsPerDay = config.getSlotsPerDay();
            for (int i = 0; i < slotsToFill.size(); i++) {
                SubjectSlotEntry entry = slotsToFill.get(i);
                int dayIndex = i / slotsPerDay;
                int slotIndex = i % slotsPerDay;
                
                if (entry.subjectId == -1) {
                    result.add(new SlotAllocation(dayIndex, slotIndex, -1, -1, "Free", ""));
                } else {
                    List<Teacher> teachers = TeacherDAO.getTeachersBySubjectId(entry.subjectId);
                    Teacher teacher = null;
                    if (teachers != null && !teachers.isEmpty()) {
                        // Rotate through teachers
                        int rotationIdx = teacherRotationIndex.getOrDefault(entry.subjectId, 0);
                        teacher = teachers.get(rotationIdx % teachers.size());
                        teacherRotationIndex.put(entry.subjectId, rotationIdx + 1);
                    }
                    
                    result.add(new SlotAllocation(
                        dayIndex, slotIndex,
                        entry.subjectId, 
                        (teacher != null ? teacher.getId() : -1),
                        entry.subjectName, 
                        (teacher != null ? teacher.getName() : "No Teacher")
                    ));
                }
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error generating timetable", e);
        }
        return result;
    }
    
    private static class SubjectSlotEntry {
        int subjectId;
        String subjectName;
        SubjectSlotEntry(int subjectId, String subjectName) {
            this.subjectId = subjectId;
            this.subjectName = subjectName;
        }
    }
}
