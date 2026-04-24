package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import dao.SubjectDAO;
import dao.ConfigDAO;
import dao.TimetableDAO;
import model.Subject;
import model.Config;
import util.TimetableGeneratorV3;

public class DataServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json; charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String action = request.getParameter("action");
              if ("subjects".equals(action)) {
                handleSubjects(out);
            } 
            else if ("config".equals(action)) {
                handleConfig(out);
            }
            else if ("timetable".equals(action)) {
                handleTimetable(out);
            }
            else {
                out.println("{\"success\":false,\"error\":\"Unknown action\"}");
            }
            
        } catch (Exception e) {
            out.println("{\"success\":false,\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
            e.printStackTrace();
        }
        
        out.flush();
    }
      private void handleSubjects(PrintWriter out) throws Exception {
        List<Subject> subjects = SubjectDAO.getAllSubjects();
        Config config = ConfigDAO.getConfig();
        int totalSlots = (config != null) ? config.getTotalSlots() : 0;
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":true,");
        json.append("\"totalSlots\":").append(totalSlots).append(",");
        
        if (config != null) {
            json.append("\"slotDuration\":").append(config.getSlotDurationMinutes()).append(",");
            json.append("\"numberOfDays\":").append(config.getNumberOfDays()).append(",");
            json.append("\"startTime\":\"").append(escapeJson(config.getStartTime())).append("\",");
        }
        
        json.append("\"subjects\":[");
        
        if (subjects != null && !subjects.isEmpty()) {
            for (int i = 0; i < subjects.size(); i++) {
                Subject s = subjects.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"id\":").append(s.getId()).append(",");
                json.append("\"name\":\"").append(escapeJson(s.getName())).append("\",");
                json.append("\"hours\":").append(s.getHours()).append(",");
                json.append("\"teachers\":\"").append(escapeJson(String.join(", ", s.getTeacherArray()))).append("\"");
                json.append("}");
            }
        }
        
        json.append("]}");
        out.println(json.toString());
    }private void handleConfig(PrintWriter out) throws Exception {
        Config config = ConfigDAO.getConfig();
        if (config != null) {
            StringBuilder json = new StringBuilder();
            json.append("{\"success\":true,\"config\":{");
            json.append("\"totalSlots\":").append(config.getTotalSlots()).append(",");
            json.append("\"slotDurationMinutes\":").append(config.getSlotDurationMinutes()).append(",");
            json.append("\"startTime\":\"").append(escapeJson(config.getStartTime())).append("\",");
            json.append("\"endTime\":\"").append(escapeJson(config.getEndTime())).append("\",");
            json.append("\"numberOfBreaks\":").append(config.getNumberOfBreaks()).append(",");
            json.append("\"breakDurations\":\"").append(escapeJson(config.getBreakDurations())).append("\"");
            json.append("}}");
            out.println(json.toString());
        } else {
            out.println("{\"success\":false,\"error\":\"No configuration found\"}");
        }
    }
      private void handleTimetable(PrintWriter out) throws Exception {
        Config config = ConfigDAO.getConfig();
        if (config == null) {
            out.println("{\"success\":false,\"error\":\"Configuration not set up\"}");
            return;
        }
        
        List<TimetableGeneratorV3.SlotAllocation> allocations = TimetableDAO.getTimetable();
        
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"success\":true,");
        json.append("\"config\":{");
        json.append("\"totalSlots\":").append(config.getTotalSlots()).append(",");
        json.append("\"numberOfDays\":").append(config.getNumberOfDays()).append(",");
        json.append("\"slotsPerDay\":").append(config.getSlotsPerDay()).append(",");
        json.append("\"slotDuration\":").append(config.getSlotDurationMinutes()).append(",");
        json.append("\"startTime\":\"").append(escapeJson(config.getStartTime())).append("\",");
        json.append("\"endTime\":\"").append(escapeJson(config.getEndTime())).append("\",");
        json.append("\"numberOfBreaks\":").append(config.getNumberOfBreaks()).append(",");
        json.append("\"breakDurations\":\"").append(escapeJson(config.getBreakDurations())).append("\"");
        json.append("},");
        json.append("\"allocations\":[");
        
        if (allocations != null) {
            for (int i = 0; i < allocations.size(); i++) {
                TimetableGeneratorV3.SlotAllocation alloc = allocations.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"dayIndex\":").append(alloc.dayIndex).append(",");
                json.append("\"slotIndex\":").append(alloc.slotIndex).append(",");
                json.append("\"subjectId\":").append(alloc.subjectId).append(",");
                json.append("\"subjectName\":\"").append(escapeJson(alloc.subjectName)).append("\",");
                json.append("\"teacherId\":").append(alloc.teacherId).append(",");
                json.append("\"teacherName\":\"").append(escapeJson(alloc.teacherName)).append("\"");
                json.append("}");
            }
        }
        
        json.append("]}");
        out.println(json.toString());
    }
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
