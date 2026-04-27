package dao;

import java.sql.*;
import java.util.*;
import util.DBConnection;
import util.TimetableGeneratorV3;
import java.util.logging.Logger;
import java.util.logging.Level;

public class TimetableDAO {
    private static final Logger LOGGER = Logger.getLogger(TimetableDAO.class.getName());
    
    /**
     * Save timetable allocations to database
     */
    public static boolean saveTimetable(List<TimetableGeneratorV3.SlotAllocation> allocations) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return false;
            }
            
            // Clear previous timetable
            String deleteQuery = "DELETE FROM timetable_slots";
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(deleteQuery);
            }
            
            // Insert new allocations
            String insertQuery = "INSERT INTO timetable_slots(day_index, slot_index, subject_id, teacher_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertQuery)) {
                for (TimetableGeneratorV3.SlotAllocation alloc : allocations) {
                    if (alloc.subjectId != -1) {
                        ps.setInt(1, alloc.dayIndex);
                        ps.setInt(2, alloc.slotIndex);
                        ps.setInt(3, alloc.subjectId);
                        ps.setInt(4, alloc.teacherId);
                        ps.addBatch();
                    }
                }
                ps.executeBatch();
            }
            
            LOGGER.info("Saved " + allocations.size() + " slot allocations to database");
            return true;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving timetable to database", e);
            return false;
        }
    }
    
    /**
     * Retrieve timetable from database
     */
    public static List<TimetableGeneratorV3.SlotAllocation> getTimetable() {
        List<TimetableGeneratorV3.SlotAllocation> allocations = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return allocations;
            }
            
            String query = "SELECT ts.day_index, ts.slot_index, ts.subject_id, ts.teacher_id, " +
                          "s.name as subject_name, st.teacher_name " +
                          "FROM timetable_slots ts " +
                          "LEFT JOIN subjects s ON ts.subject_id = s.id " +
                          "LEFT JOIN subject_teachers st ON ts.teacher_id = st.id " +
                          "ORDER BY ts.day_index, ts.slot_index";
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    String subName = rs.getString("subject_name");
                    if (rs.getInt("subject_id") == -1) {
                        subName = "Free";
                    }
                    
                    TimetableGeneratorV3.SlotAllocation alloc = new TimetableGeneratorV3.SlotAllocation(
                        rs.getInt("day_index"),
                        rs.getInt("slot_index"),
                        rs.getInt("subject_id"),
                        rs.getInt("teacher_id"),
                        subName,
                        rs.getString("teacher_name")
                    );
                    allocations.add(alloc);
                }
            }
            
            LOGGER.info("Retrieved " + allocations.size() + " slot allocations from database");
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving timetable from database", e);
        }
        
        return allocations;
    }
    
    /**
     * Clear all timetable slots
     */
    public static boolean clearTimetable() {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return false;
            }
            
            String query = "DELETE FROM timetable_slots";
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(query);
            }
            
            LOGGER.info("Timetable cleared");
            return true;
            
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error clearing timetable", e);
            return false;
        }
    }
}
