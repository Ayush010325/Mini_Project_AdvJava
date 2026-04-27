package controller;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import dao.ConfigDAO;
import dao.TimetableDAO;
import util.TimetableGeneratorV3;
import util.DBConnection;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

public class GenerateTimetableServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(GenerateTimetableServlet.class.getName());

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            // Generate timetable
            List<TimetableGeneratorV3.SlotAllocation> allocations = TimetableGeneratorV3.generate();
            
            if (allocations == null || allocations.isEmpty()) {
                res.sendRedirect("index.jsp?error=timetable_generation_failed");
                return;
            }
            
            // Save to database
            if (TimetableDAO.saveTimetable(allocations)) {
                res.sendRedirect("index.jsp?success=timetable_generated");
            } else {
                res.sendRedirect("index.jsp?error=save_failed");
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error generating timetable", e);
            res.sendRedirect("index.jsp?error=exception");
        }
    }
}
