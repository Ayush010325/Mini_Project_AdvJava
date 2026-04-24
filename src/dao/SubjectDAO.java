package dao;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.Subject;
import util.DBConnection;

public class SubjectDAO {
    private static final Logger LOGGER = Logger.getLogger(SubjectDAO.class.getName());

    public static List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return list;
            }
            String query = "SELECT * FROM subjects ORDER BY id";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    int subjectId = rs.getInt("id");
                    String name = rs.getString("name");
                    int hours = rs.getInt("total_hours");
                    
                    // Build teacher list and hours from subject_teachers table
                    String teachers = getTeacherNamesForSubject(conn, subjectId);
                    String teacherHours = getTeacherHoursForSubject(conn, subjectId);
                    
                    Subject s = new Subject(
                        subjectId,
                        name,
                        hours,
                        teachers,
                        teacherHours,
                        ""  // time_slot not used in new schema
                    );
                    list.add(s);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving subjects from database", e);
        }
        return list;
    }
    
    /**
     * Get teacher names for a subject from subject_teachers table
     */
    private static String getTeacherNamesForSubject(Connection conn, int subjectId) {
        StringBuilder names = new StringBuilder();
        try {
            String query = "SELECT teacher_name FROM subject_teachers WHERE subject_id = ? ORDER BY id";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, subjectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (names.length() > 0) names.append(", ");
                        names.append(rs.getString("teacher_name"));
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error retrieving teacher names for subject", e);
        }
        return names.toString();
    }
    
    /**
     * Get teacher hours for a subject from subject_teachers table
     */
    private static String getTeacherHoursForSubject(Connection conn, int subjectId) {
        StringBuilder hours = new StringBuilder();
        try {
            String query = "SELECT allocated_hours FROM subject_teachers WHERE subject_id = ? ORDER BY id";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, subjectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (hours.length() > 0) hours.append(", ");
                        hours.append(rs.getInt("allocated_hours"));
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error retrieving teacher hours for subject", e);
        }
        return hours.toString();
    }
    
    public static Subject getSubjectById(int id) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return null;
            }
            String query = "SELECT * FROM subjects WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int subjectId = rs.getInt("id");
                        String name = rs.getString("name");
                        int hours = rs.getInt("total_hours");
                        
                        // Build teacher list and hours from subject_teachers table
                        String teachers = getTeacherNamesForSubject(conn, subjectId);
                        String teacherHours = getTeacherHoursForSubject(conn, subjectId);
                        
                        return new Subject(
                            subjectId,
                            name,
                            hours,
                            teachers,
                            teacherHours,
                            ""  // time_slot not used in new schema
                        );
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving subject by id", e);
        }
        return null;
    }
    
    /**
     * Add a subject and return its ID (NEW SCHEMA)
     */
    public static int addSubjectAndGetId(String name, int totalHours) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return -1;
            }
            String query = "INSERT INTO subjects(name, total_hours) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setInt(2, totalHours);
                ps.executeUpdate();
                
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int id = rs.getInt(1);
                        LOGGER.info("Subject added: " + name + " with id: " + id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding subject to database", e);
        }
        return -1;
    }
    

    
    public static boolean deleteSubject(int id) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return false;
            }
            
            // Delete in correct order to respect foreign key constraints:
            // 1. Delete timetable_slots that reference this subject
            String deleteTimeslots = "DELETE FROM timetable_slots WHERE subject_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteTimeslots)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                LOGGER.info("Deleted timetable slots for subject id: " + id);
            }
            
            // 2. Delete subject_teachers (teachers for this subject)
            String deleteTeachers = "DELETE FROM subject_teachers WHERE subject_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteTeachers)) {
                ps.setInt(1, id);
                ps.executeUpdate();
                LOGGER.info("Deleted teachers for subject id: " + id);
            }
            
            // 3. Delete the subject itself
            String deleteSubject = "DELETE FROM subjects WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(deleteSubject)) {
                ps.setInt(1, id);
                int result = ps.executeUpdate();
                if (result > 0) {
                    LOGGER.info("Subject deleted with id: " + id);
                    return true;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting subject from database", e);
        }
        return false;
    }
    
    public static boolean updateSubject(int id, String name, int totalHours) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            String query = "UPDATE subjects SET name = ?, total_hours = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, name);
                ps.setInt(2, totalHours);
                ps.setInt(3, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating subject", e);
        }
        return false;
    }
    

}
