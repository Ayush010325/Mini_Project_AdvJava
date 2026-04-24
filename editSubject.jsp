<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="dao.SubjectDAO, model.Subject" %>
<!DOCTYPE html>
<html>
<head>
    <title>Edit Subject - Smart Timetable</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; padding: 20px; }
        .container { background: white; padding: 40px; border-radius: 10px; max-width: 600px; margin: 0 auto; box-shadow: 0 10px 25px rgba(0,0,0,0.2); }
        h1 { color: #333; text-align: center; margin-bottom: 30px; }
        .form-group { margin-bottom: 20px; }
        label { display: block; margin-bottom: 8px; font-weight: bold; color: #555; }
        input { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
        .btn-group { display: flex; gap: 10px; margin-top: 30px; }
        button { flex: 1; padding: 12px; background: #667eea; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; font-weight: bold; }
        button:hover { background: #764ba2; }
        .cancel-btn { background: #999; }
        .cancel-btn:hover { background: #666; }
        .teacher-row { display: grid; grid-template-columns: 1fr 80px; gap: 10px; margin-bottom: 10px; }
        .info { background: #e3f2fd; color: #1565c0; padding: 12px; border-radius: 4px; margin-bottom: 20px; font-size: 13px; }
    </style>
</head>
<body>
    <div class="container">
        <h1>Edit Subject</h1>
        <%
            String idStr = request.getParameter("id");
            if (idStr == null) {
                response.sendRedirect("index.jsp");
                return;
            }
            int id = Integer.parseInt(idStr);
            Subject s = SubjectDAO.getSubjectById(id);
            if (s == null) {
                response.sendRedirect("index.jsp");
                return;
            }
        %>
        
        <div class="info">
            <strong>Note:</strong> Total hours must match the sum of teacher hours.
        </div>

        <form action="updateSubject" method="POST">
            <input type="hidden" name="id" value="<%= s.getId() %>">
            
            <div class="form-group">
                <label for="name">Subject Name:</label>
                <input type="text" id="name" name="name" value="<%= s.getName() %>" required>
            </div>

            <div class="form-group">
                <label for="totalHours">Total Hours Per Week:</label>
                <input type="number" id="totalHours" name="totalHours" value="<%= s.getHours() %>" required min="1">
            </div>

            <div id="teachersContainer">
                <label>Teachers & Allocated Hours:</label>
                <%
                    String[] names = s.getTeachers().split(", ");
                    String[] hours = s.getTeacherHours().split(", ");
                    for (int i = 0; i < names.length; i++) {
                %>
                <div class="teacher-row">
                    <input type="text" name="teacherNames" value="<%= names[i] %>" placeholder="Teacher Name" required>
                    <input type="number" name="teacherHours" value="<%= hours[i] %>" placeholder="Hrs" required min="1">
                </div>
                <% } %>
            </div>
            
            <button type="button" style="background:#eee; color:#333; font-size:12px; padding:5px; margin-bottom:10px;" onclick="addTeacherField()">+ Add Another Teacher</button>

            <div class="btn-group">
                <button type="submit">Update Subject</button>
                <button type="button" class="cancel-btn" onclick="window.location='index.jsp'">Cancel</button>
            </div>
        </form>
    </div>

    <script>
        function addTeacherField() {
            var container = document.getElementById('teachersContainer');
            var div = document.createElement('div');
            div.className = 'teacher-row';
            div.innerHTML = `
                <input type="text" name="teacherNames" placeholder="Teacher Name" required>
                <input type="number" name="teacherHours" placeholder="Hrs" required min="1">
            `;
            container.appendChild(div);
        }
    </script>
</body>
</html>
