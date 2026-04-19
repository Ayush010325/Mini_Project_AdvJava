package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import util.DBConnection;
import java.sql.*;

public class ClearDataServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try (Connection conn = DBConnection.getConnection()) {
            // Clear all data
            String[] tables = {"timetable_slots", "subject_teachers", "subjects"};
            for (String table : tables) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("DELETE FROM " + table);
                }
            }
            response.sendRedirect("setup.jsp?msg=cleared");
        } catch (Exception e) {
            response.sendRedirect("setup.jsp?error=1");
        }
    }
}
