package dao;

import java.sql.*;
import model.Config;
import util.DBConnection;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.List;

public class ConfigDAO {
    private static final Logger LOGGER = Logger.getLogger(ConfigDAO.class.getName());
      public static Config getConfig() throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT * FROM config WHERE id = 1";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                if (rs.next()) {
                    int numberOfBreaks = rs.getInt("number_of_breaks");
                    String breakDurations = rs.getString("break_durations");
                    
                    // If new format is used, return with break durations
                    if (numberOfBreaks > 0 && breakDurations != null && !breakDurations.isEmpty()) {
                        return new Config(
                            rs.getInt("slot_duration_minutes"),
                            breakDurations,
                            numberOfBreaks,
                            rs.getInt("total_slots"),
                            rs.getString("start_time") != null ? rs.getString("start_time").substring(0, 5) : "08:00",
                            rs.getString("end_time") != null ? rs.getString("end_time").substring(0, 5) : "16:00",
                            rs.getInt("number_of_days")
                        );
                    } else {
                        // Return with old format for backward compatibility
                        return new Config(
                            rs.getInt("slot_duration_minutes"),
                            rs.getInt("break_duration_minutes"),
                            rs.getInt("break_after_slots"),
                            rs.getInt("total_slots"),
                            rs.getString("start_time") != null ? rs.getString("start_time").substring(0, 5) : "08:00",
                            rs.getString("end_time") != null ? rs.getString("end_time").substring(0, 5) : "16:00",
                            rs.getInt("number_of_days")
                        );
                    }
                }
            }
        }
        return null;
    }
    
    public static void saveConfig(int slotDuration, List<Integer> breakDurationsList, int numberOfBreaks, int totalSlots, String startTime, String endTime, int numberOfDays) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("DEBUG: In saveConfig with break list, conn=" + (conn != null ? "valid" : "null"));
            System.out.flush();
            
            if (conn == null) {
                LOGGER.severe("Database connection is null!");
                throw new Exception("Database connection failed");
            }
            
            LOGGER.info("=== SAVE CONFIG DAO (NEW FORMAT) ===");
            LOGGER.info("Received parameters: slotDuration=" + slotDuration + ", numberOfBreaks=" + numberOfBreaks + 
                       ", breakDurations=" + breakDurationsList + ", totalSlots=" + totalSlots + 
                       ", startTime=" + startTime + ", endTime=" + endTime + ", numberOfDays=" + numberOfDays);
            
            // Convert break list to comma-separated string
            String breakDurationsStr = "";
            if (breakDurationsList != null && !breakDurationsList.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < breakDurationsList.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append(breakDurationsList.get(i));
                }
                breakDurationsStr = sb.toString();
            }
            
            // First check if row exists
            String checkQuery = "SELECT COUNT(*) as cnt FROM config WHERE id = 1";
            System.out.println("DEBUG: About to execute count query");
            System.out.flush();
            
            int rowCount = 0;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(checkQuery)) {
                if (rs.next()) {
                    rowCount = rs.getInt("cnt");
                    System.out.println("DEBUG: rowCount=" + rowCount);
                    System.out.flush();
                    LOGGER.info("Check query result: rowCount=" + rowCount);
                }
            }
            
            if (rowCount > 0) {
                // Update existing row
                System.out.println("DEBUG: Performing UPDATE");
                System.out.flush();
                LOGGER.info("Row exists, performing UPDATE");
                String updateQuery = "UPDATE config SET slot_duration_minutes = ?, total_slots = ?, start_time = ?, end_time = ?, number_of_days = ?, number_of_breaks = ?, break_durations = ? WHERE id = 1";
                try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                    pstmt.setInt(1, slotDuration);
                    pstmt.setInt(2, totalSlots);
                    pstmt.setString(3, startTime + ":00");
                    pstmt.setString(4, endTime + ":00");
                    pstmt.setInt(5, numberOfDays);
                    pstmt.setInt(6, numberOfBreaks);
                    pstmt.setString(7, breakDurationsStr);
                    int result = pstmt.executeUpdate();
                    System.out.println("DEBUG: UPDATE result=" + result);
                    System.out.flush();
                    LOGGER.info("UPDATE executed. Rows affected: " + result);
                }
            } else {
                // Insert new row
                System.out.println("DEBUG: Performing INSERT");
                System.out.flush();
                LOGGER.info("Row does not exist, performing INSERT");
                String insertQuery = "INSERT INTO config (id, slot_duration_minutes, total_slots, start_time, end_time, number_of_days, number_of_breaks, break_durations) VALUES (1, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                    pstmt.setInt(1, slotDuration);
                    pstmt.setInt(2, totalSlots);
                    pstmt.setString(3, startTime + ":00");
                    pstmt.setString(4, endTime + ":00");
                    pstmt.setInt(5, numberOfDays);
                    pstmt.setInt(6, numberOfBreaks);
                    pstmt.setString(7, breakDurationsStr);
                    int result = pstmt.executeUpdate();
                    System.out.println("DEBUG: INSERT result=" + result);
                    System.out.flush();
                    LOGGER.info("INSERT executed. Rows affected: " + result);
                }
            }
            System.out.println("DEBUG: saveConfig completed");
            System.out.flush();
            LOGGER.info("Configuration save completed successfully");
        } catch (Exception e) {
            System.out.println("DEBUG: Exception in saveConfig: " + e.getMessage());
            e.printStackTrace();
            System.out.flush();
            LOGGER.log(Level.SEVERE, "Error in saveConfig: " + e.getMessage(), e);
            throw e;
        }
    }
    
    // Keep old method for backward compatibility
    public static void saveConfig(int slotDuration, int breakDuration, int breakAfter, int totalSlots, String startTime, String endTime, int numberOfDays) throws Exception {
        try (Connection conn = DBConnection.getConnection()) {

            System.out.println("DEBUG: In saveConfig, conn=" + (conn != null ? "valid" : "null"));
            System.out.flush();
            
            if (conn == null) {
                LOGGER.severe("Database connection is null!");
                throw new Exception("Database connection failed");
            }
            
            LOGGER.info("=== SAVE CONFIG DAO ===");
            LOGGER.info("Received parameters: slotDuration=" + slotDuration + ", breakDuration=" + breakDuration + 
                       ", breakAfter=" + breakAfter + ", totalSlots=" + totalSlots + 
                       ", startTime=" + startTime + ", endTime=" + endTime + ", numberOfDays=" + numberOfDays);
            
            // First check if row exists
            String checkQuery = "SELECT COUNT(*) as cnt FROM config WHERE id = 1";
            System.out.println("DEBUG: About to execute count query");
            System.out.flush();
            
            int rowCount = 0;
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(checkQuery)) {
                if (rs.next()) {
                    rowCount = rs.getInt("cnt");
                    System.out.println("DEBUG: rowCount=" + rowCount);
                    System.out.flush();
                    LOGGER.info("Check query result: rowCount=" + rowCount);
                }
            }
            
            if (rowCount > 0) {
                // Update existing row
                System.out.println("DEBUG: Performing UPDATE");
                System.out.flush();
                LOGGER.info("Row exists, performing UPDATE");
                String updateQuery = "UPDATE config SET slot_duration_minutes = ?, break_duration_minutes = ?, break_after_slots = ?, total_slots = ?, start_time = ?, end_time = ?, number_of_days = ? WHERE id = 1";
                try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                    pstmt.setInt(1, slotDuration);
                    pstmt.setInt(2, breakDuration);
                    pstmt.setInt(3, breakAfter);
                    pstmt.setInt(4, totalSlots);
                    pstmt.setString(5, startTime + ":00");
                    pstmt.setString(6, endTime + ":00");
                    pstmt.setInt(7, numberOfDays);
                    int result = pstmt.executeUpdate();
                    System.out.println("DEBUG: UPDATE result=" + result);
                    System.out.flush();
                    LOGGER.info("UPDATE executed. Rows affected: " + result);
                }
            } else {
                // Insert new row
                System.out.println("DEBUG: Performing INSERT");
                System.out.flush();
                LOGGER.info("Row does not exist, performing INSERT");
                String insertQuery = "INSERT INTO config (id, slot_duration_minutes, break_duration_minutes, break_after_slots, total_slots, start_time, end_time, number_of_days) VALUES (1, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
                    pstmt.setInt(1, slotDuration);
                    pstmt.setInt(2, breakDuration);
                    pstmt.setInt(3, breakAfter);
                    pstmt.setInt(4, totalSlots);
                    pstmt.setString(5, startTime + ":00");
                    pstmt.setString(6, endTime + ":00");
                    pstmt.setInt(7, numberOfDays);
                    int result = pstmt.executeUpdate();
                    System.out.println("DEBUG: INSERT result=" + result);
                    System.out.flush();
                    LOGGER.info("INSERT executed. Rows affected: " + result);
                }
            }
            System.out.println("DEBUG: saveConfig completed");
            System.out.flush();
            LOGGER.info("Configuration save completed successfully");
        } catch (Exception e) {
            System.out.println("DEBUG: Exception in saveConfig: " + e.getMessage());
            e.printStackTrace();
            System.out.flush();
            LOGGER.log(Level.SEVERE, "Error in saveConfig: " + e.getMessage(), e);
            throw e;
        }
    }
}
