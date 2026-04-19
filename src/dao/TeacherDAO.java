package dao;

import java.sql.*;
import java.util.*;
import model.Teacher;
import util.DBConnection;
import java.util.logging.Logger;
import java.util.logging.Level;

public class TeacherDAO {
    private static final Logger LOGGER = Logger.getLogger(TeacherDAO.class.getName());
    
    /**
     * Get all teachers for a specific subject
     */
    public static List<Teacher> getTeachersBySubjectId(int subjectId) {
        List<Teacher> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return list;
            }
            String query = "SELECT * FROM subject_teachers WHERE subject_id = ? ORDER BY id";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, subjectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Teacher t = new Teacher(
                            rs.getInt("id"),
                            rs.getInt("subject_id"),
                            rs.getString("teacher_name"),
                            rs.getInt("allocated_hours")
                        );
                        list.add(t);
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving teachers for subject", e);
        }
        return list;
    }
    
    /**
     * Get a specific teacher by ID
     */
    public static Teacher getTeacherById(int id) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return null;
            }
            String query = "SELECT * FROM subject_teachers WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Teacher(
                            rs.getInt("id"),
                            rs.getInt("subject_id"),
                            rs.getString("teacher_name"),
                            rs.getInt("allocated_hours")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving teacher by id", e);
        }
        return null;
    }
    
    /**
     * Add a teacher to a subject
     */
    public static boolean addTeacher(int subjectId, String teacherName, int allocatedHours) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return false;
            }
            String query = "INSERT INTO subject_teachers(subject_id, teacher_name, allocated_hours) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, subjectId);
                ps.setString(2, teacherName);
                ps.setInt(3, allocatedHours);
                ps.executeUpdate();
                LOGGER.info("Teacher added: " + teacherName + " for subject " + subjectId);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error adding teacher to database", e);
            return false;
        }
    }
    
    /**
     * Delete all teachers for a subject
     */
    public static boolean deleteTeachersBySubjectId(int subjectId) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return false;
            }
            String query = "DELETE FROM subject_teachers WHERE subject_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, subjectId);
                ps.executeUpdate();
                LOGGER.info("Teachers deleted for subject: " + subjectId);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting teachers", e);
            return false;
        }
    }
    
    /**
     * Delete a specific teacher
     */
    public static boolean deleteTeacher(int teacherId) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                LOGGER.warning("Failed to get database connection");
                return false;
            }
            String query = "DELETE FROM subject_teachers WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, teacherId);
                int result = ps.executeUpdate();
                return result > 0;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting teacher", e);
            return false;
        }
    }
}
