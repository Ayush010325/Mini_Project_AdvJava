package controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import dao.ConfigDAO;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.ArrayList;
import java.util.List;

public class SaveConfigServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(SaveConfigServlet.class.getName());
      protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
          try {
            // Log all incoming parameters
            LOGGER.info("=== SAVE CONFIG REQUEST RECEIVED ===");
            LOGGER.info("Parameters: slotDuration=" + request.getParameter("slotDuration"));
            LOGGER.info("Parameters: totalSlots=" + request.getParameter("totalSlots"));
            LOGGER.info("Parameters: numberOfDays=" + request.getParameter("numberOfDays"));
            LOGGER.info("Parameters: numberOfBreaks=" + request.getParameter("numberOfBreaks"));
            LOGGER.info("Parameters: startTime=" + request.getParameter("startTime"));
            LOGGER.info("Parameters: endTime=" + request.getParameter("endTime"));
            
            int slotDuration = Integer.parseInt(request.getParameter("slotDuration"));
            int totalSlots = Integer.parseInt(request.getParameter("totalSlots"));
            int numberOfDays = Integer.parseInt(request.getParameter("numberOfDays"));
            int numberOfBreaks = Integer.parseInt(request.getParameter("numberOfBreaks"));
            String startTime = request.getParameter("startTime");
            String endTime = request.getParameter("endTime");
            
            // Collect all break durations
            List<Integer> breakDurations = new ArrayList<>();
            int totalBreakTimePerDay = 0;
            for (int i = 1; i <= numberOfBreaks; i++) {
                String breakDurationParam = request.getParameter("breakDuration" + i);
                if (breakDurationParam != null && !breakDurationParam.isEmpty()) {
                    int breakDuration = Integer.parseInt(breakDurationParam);
                    breakDurations.add(breakDuration);
                    totalBreakTimePerDay += breakDuration;
                    LOGGER.info("Break " + i + ": " + breakDuration + " minutes");
                }
            }
            
            LOGGER.info("Parsed values: slotDuration=" + slotDuration + ", totalSlots=" + totalSlots + ", numberOfDays=" + numberOfDays + ", numberOfBreaks=" + numberOfBreaks + ", totalBreakTimePerDay=" + totalBreakTimePerDay);
            LOGGER.info("Parsed times: startTime=" + startTime + ", endTime=" + endTime);
            
            // Validate times
            if (startTime == null || startTime.isEmpty()) startTime = "08:00";
            if (endTime == null || endTime.isEmpty()) endTime = "16:00";
            
            // Validate that startTime < endTime
            String[] startParts = startTime.split(":");
            String[] endParts = endTime.split(":");
            int startHour = Integer.parseInt(startParts[0]);
            int endHour = Integer.parseInt(endParts[0]);
            
            LOGGER.info("Parsed hours: startHour=" + startHour + ", endHour=" + endHour);
            
            if (startHour >= endHour) {
                LOGGER.warning("Invalid time range: start >= end");
                response.sendRedirect("setup.jsp?error=time");
                return;
            }
            
            // Calculate total available minutes per day (including breaks)
            int totalMinutesPerDay = (endHour - startHour) * 60;
            
            // Check if breaks fit within the day
            if (totalBreakTimePerDay >= totalMinutesPerDay) {
                LOGGER.warning("Breaks exceed total available time per day. Total time: " + totalMinutesPerDay + " minutes, Breaks: " + totalBreakTimePerDay + " minutes");
                response.sendRedirect("setup.jsp?error=breaks");
                return;
            }
            
            // Calculate available time for slots (total time - break time)
            int availableMinutesForSlots = totalMinutesPerDay - totalBreakTimePerDay;
            int slotsPerDay = availableMinutesForSlots / slotDuration;
            int totalAvailableSlots = slotsPerDay * numberOfDays;
            
            LOGGER.info("Slot calculation: totalMinutesPerDay=" + totalMinutesPerDay + ", totalBreakTimePerDay=" + totalBreakTimePerDay + ", availableMinutesForSlots=" + availableMinutesForSlots + ", slotsPerDay=" + slotsPerDay + ", numberOfDays=" + numberOfDays + ", totalAvailableSlots=" + totalAvailableSlots);
            
            if (totalAvailableSlots < totalSlots) {
                LOGGER.warning("Insufficient slots for total needed. Available: " + totalAvailableSlots + " (" + slotsPerDay + " per day × " + numberOfDays + " days), Needed: " + totalSlots);
                response.sendRedirect("setup.jsp?error=slots");
                return;
            }              
            
            LOGGER.info("Calling ConfigDAO.saveConfig()...");
            System.out.println("DEBUG: Calling saveConfig with params: slotDuration=" + slotDuration + ", totalSlots=" + totalSlots + ", numberOfDays=" + numberOfDays + ", numberOfBreaks=" + numberOfBreaks + ", breakDurations=" + breakDurations);
            System.out.flush();
            ConfigDAO.saveConfig(slotDuration, breakDurations, numberOfBreaks, totalSlots, startTime, endTime, numberOfDays);
            System.out.println("DEBUG: saveConfig returned successfully");
            System.out.flush();
            LOGGER.info("Configuration saved successfully");
            response.sendRedirect("index.jsp?msg=saved");
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid number format in configuration", e);
            response.sendRedirect("setup.jsp?error=format");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error saving configuration", e);
            e.printStackTrace();
            response.sendRedirect("setup.jsp?error=1");
        }
    }
}
