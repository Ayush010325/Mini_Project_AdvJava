package controller;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import dao.SubjectDAO;
import dao.TeacherDAO;
import java.util.logging.Logger;
import java.util.logging.Level;

public class AddSubjectServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AddSubjectServlet.class.getName());

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        try {
            String name = req.getParameter("name");
            String hoursStr = req.getParameter("hours");
            
            // Get multiple teachers
            String[] teacherArray = req.getParameterValues("teacher");
            String[] teacherHoursArray = req.getParameterValues("teacherHours");
            
            // Validation
            if (name == null || name.trim().isEmpty() || 
                hoursStr == null || hoursStr.trim().isEmpty() ||
                teacherArray == null || teacherArray.length == 0 ||
                teacherHoursArray == null || teacherHoursArray.length == 0) {
                res.sendRedirect("addSubject.jsp?error=1");
                return;
            }
            
            int hours = Integer.parseInt(hoursStr);
            int totalTeacherHours = 0;
            
            // Collect valid teachers and validate hours
            java.util.List<TeacherInfo> teachers = new java.util.ArrayList<>();
            for (int i = 0; i < teacherArray.length; i++) {
                if (teacherArray[i] != null && !teacherArray[i].trim().isEmpty() &&
                    teacherHoursArray[i] != null && !teacherHoursArray[i].trim().isEmpty()) {
                    
                    try {
                        int teacherHours = Integer.parseInt(teacherHoursArray[i].trim());
                        teachers.add(new TeacherInfo(teacherArray[i].trim(), teacherHours));
                        totalTeacherHours += teacherHours;
                    } catch (NumberFormatException e) {
                        LOGGER.warning("Invalid hours for teacher: " + teacherArray[i]);
                        res.sendRedirect("addSubject.jsp?error=3");
                        return;
                    }
                }
            }
            
            if (teachers.isEmpty()) {
                res.sendRedirect("addSubject.jsp?error=1");
                return;
            }
            
            // Validate that total teacher hours equals subject hours
            if (totalTeacherHours != hours) {
                res.sendRedirect("addSubject.jsp?error=5");
                return;
            }
            
            // Add subject to database (NEW SCHEMA: subjects table)
            int subjectId = SubjectDAO.addSubjectAndGetId(name, hours);
            
            if (subjectId <= 0) {
                res.sendRedirect("addSubject.jsp?error=2");
                return;
            }
            
            // Add teachers to subject_teachers table
            for (TeacherInfo teacher : teachers) {
                if (!TeacherDAO.addTeacher(subjectId, teacher.name, teacher.hours)) {
                    LOGGER.warning("Failed to add teacher: " + teacher.name);
                }
            }
            
            res.sendRedirect("index.jsp?success=1");
            
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid hours format", e);
            res.sendRedirect("addSubject.jsp?error=3");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error processing subject addition", e);
            res.sendRedirect("addSubject.jsp?error=4");
        }
    }
    
    /**
     * Helper class to hold teacher information
     */
    private static class TeacherInfo {
        String name;
        int hours;
        
        TeacherInfo(String name, int hours) {
            this.name = name;
            this.hours = hours;
        }
    }
}