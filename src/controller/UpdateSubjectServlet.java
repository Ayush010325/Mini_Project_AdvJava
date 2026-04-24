package controller;

import dao.SubjectDAO;
import dao.TeacherDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/updateSubject")
public class UpdateSubjectServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String name = request.getParameter("name");
            int totalHours = Integer.parseInt(request.getParameter("totalHours"));
            String[] teacherNames = request.getParameterValues("teacherNames");
            String[] teacherHoursStr = request.getParameterValues("teacherHours");

            // 1. Update subject basic info
            boolean success = SubjectDAO.updateSubject(id, name, totalHours);

            if (success) {
                // 2. Update teachers: Simple approach is delete all and re-add
                TeacherDAO.deleteTeachersBySubjectId(id);
                if (teacherNames != null) {
                    for (int i = 0; i < teacherNames.length; i++) {
                        if (teacherNames[i] != null && !teacherNames[i].trim().isEmpty()) {
                            int hrs = Integer.parseInt(teacherHoursStr[i]);
                            TeacherDAO.addTeacher(id, teacherNames[i].trim(), hrs);
                        }
                    }
                }
                response.sendRedirect("index.jsp?msg=updated");
            } else {
                response.sendRedirect("editSubject.jsp?id=" + id + "&error=1");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("index.jsp?error=1");
        }
    }
}
