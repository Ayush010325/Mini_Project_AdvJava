package controller;

import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import dao.SubjectDAO;
import java.util.logging.Logger;
import java.util.logging.Level;

public class DeleteSubjectServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(DeleteSubjectServlet.class.getName());

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doPost(req, res);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        try {
            String idStr = req.getParameter("id");
              if (idStr == null || idStr.trim().isEmpty()) {
                res.sendRedirect("index.jsp?error=1");
                return;
            }
            
            int id = Integer.parseInt(idStr);
            
            if (SubjectDAO.deleteSubject(id)) {
                res.sendRedirect("index.jsp?success=2");
            } else {
                res.sendRedirect("index.jsp?error=2");
            }
            
        } catch (NumberFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid ID format", e);
            res.sendRedirect("index.jsp?error=3");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error processing subject deletion", e);
            res.sendRedirect("index.jsp?error=4");
        }
    }
}
