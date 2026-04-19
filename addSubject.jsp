<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Add Subject - Smart Timetable</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; }
        .container { max-width: 600px; margin: 0 auto; background: white; padding: 30px; border-radius: 8px; box-shadow: 0 10px 25px rgba(0,0,0,0.2); }
        h2 { color: #333; text-align: center; }
        .form-group { margin-bottom: 20px; }
        label { display: block; margin-bottom: 8px; font-weight: bold; color: #555; }
        input[type="text"], input[type="number"], select { padding: 10px; width: 100%; box-sizing: border-box; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
        input[type="text"]:focus, input[type="number"]:focus, select:focus { outline: none; border-color: #667eea; box-shadow: 0 0 5px rgba(102, 126, 234, 0.3); }        .teacher-group { background: #f9f9f9; padding: 20px; border-radius: 4px; margin-bottom: 15px; border-left: 4px solid #667eea; }
        .teacher-input-row { display: grid; grid-template-columns: 2fr 1fr auto; gap: 10px; margin-bottom: 12px; align-items: center; }
        .teacher-input-row input { padding: 10px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
        .teacher-input-row input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 5px rgba(102, 126, 234, 0.3); }
        .teacher-input-row input[type="number"] { max-width: 80px; text-align: center; }
        .teacher-name-label { font-size: 12px; color: #888; font-weight: bold; }
        .teacher-hours-label { font-size: 12px; color: #888; font-weight: bold; text-align: center; }
        .add-teacher-btn { background: #4CAF50; color: white; border: none; padding: 10px 15px; border-radius: 4px; cursor: pointer; font-size: 14px; width: 100%; margin-top: 10px; }
        .add-teacher-btn:hover { background: #45a049; }
        .remove-btn { background: #f44336; color: white; border: none; padding: 6px 10px; border-radius: 4px; cursor: pointer; font-size: 12px; white-space: nowrap; }
        .remove-btn:hover { background: #da190b; }
        .teacher-headers { display: grid; grid-template-columns: 2fr 1fr auto; gap: 10px; margin-bottom: 8px; }
        .total-hours-display { background: #e8f5e9; padding: 12px; border-radius: 4px; margin-bottom: 10px; font-weight: bold; color: #2e7d32; text-align: center; border: 1px solid #4caf50; }
        button { padding: 12px 25px; background-color: #667eea; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; width: 100%; }
        button:hover { background-color: #764ba2; }
        .error { color: red; padding: 10px; background-color: #ffebee; border: 1px solid #ef5350; border-radius: 4px; margin: 10px 0; }
        a { color: #0066cc; text-decoration: none; display: block; margin-top: 15px; text-align: center; }
        a:hover { text-decoration: underline; }
    </style>    <script>
        function addTeacherField() {
            const container = document.getElementById('teachersContainer');
            const count = container.children.length;
            const row = document.createElement('div');
            row.className = 'teacher-input-row';
            row.innerHTML = `
                <input type="text" name="teacher" placeholder="Teacher Name ${count + 1}" required>
                <input type="number" name="teacherHours" min="1" max="10" placeholder="Hours" required>
                <button type="button" class="remove-btn" onclick="removeTeacher(this)">🗑️ Remove</button>
            `;
            container.appendChild(row);
            updateTotalHours();
        }
        
        function removeTeacher(btn) {
            btn.parentElement.remove();
            updateTotalHours();
        }
        
        function updateTotalHours() {
            const hoursInputs = document.querySelectorAll('input[name="teacherHours"]');
            let total = 0;
            hoursInputs.forEach(input => {
                const val = parseInt(input.value) || 0;
                total += val;
            });
            
            const subjectHours = parseInt(document.getElementById('hours').value) || 0;
            const display = document.getElementById('totalHoursDisplay');
            
            if (display) {
                if (total === subjectHours) {
                    display.innerHTML = `✅ Total Teacher Hours: ${total}h (Matches subject hours)`;
                    display.style.background = '#e8f5e9';
                    display.style.color = '#2e7d32';
                } else if (total > subjectHours) {
                    display.innerHTML = `⚠️ Total Teacher Hours: ${total}h (Exceeds ${subjectHours}h)`;
                    display.style.background = '#fff3e0';
                    display.style.color = '#e65100';
                } else {
                    display.innerHTML = `⚠️ Total Teacher Hours: ${total}h (Less than ${subjectHours}h)`;
                    display.style.background = '#fff3e0';
                    display.style.color = '#e65100';
                }
            }
        }
        
        // Update on page load and when hours change
        window.addEventListener('load', updateTotalHours);
        document.addEventListener('change', function(e) {
            if (e.target.name === 'teacherHours' || e.target.id === 'hours') {
                updateTotalHours();
            }
        });
        
        // Validate form before submit
        document.querySelector('form').addEventListener('submit', function(e) {
            const subjectHours = parseInt(document.getElementById('hours').value);
            const hoursInputs = document.querySelectorAll('input[name="teacherHours"]');
            let total = 0;
            
            hoursInputs.forEach(input => {
                total += parseInt(input.value) || 0;
            });
            
            if (total !== subjectHours) {
                e.preventDefault();
                alert(`❌ Total teacher hours (${total}h) must equal subject hours (${subjectHours}h)!`);
                return false;
            }
        });
    </script>
</head>
<body>
    <div class="container">
        <h2>➕ Add Subject</h2>
          <%
            String error = request.getParameter("error");
            if (error != null) {
                String errorMsg = "";
                switch(error) {
                    case "1": errorMsg = "All fields are required! Please add at least one teacher with hours."; break;
                    case "2": errorMsg = "Failed to add subject. Please try again."; break;
                    case "3": errorMsg = "Hours must be a valid number!"; break;
                    case "4": errorMsg = "An error occurred. Please try again."; break;
                    case "5": errorMsg = "❌ Total teacher hours must equal subject hours! Please adjust."; break;
                    default: errorMsg = "An unknown error occurred.";
                }
        %>
            <div class="error"><%= errorMsg %></div>
        <% } %>
        
        <form action="addSubject" method="post">
            <div class="form-group">
                <label for="name">📚 Subject Name:</label>
                <input type="text" id="name" name="name" required placeholder="e.g., Mathematics">
            </div>
              <div class="form-group">
                <label for="hours">⏰ Hours per Week:</label>
                <input type="number" id="hours" name="hours" required min="1" max="10" placeholder="e.g., 3">
            </div>
              <div class="form-group">
                <label>👨‍🏫 Teachers with Hour Allocation:</label>
                <div class="teacher-group">
                    <div class="total-hours-display" id="totalHoursDisplay">
                        ✅ Total Teacher Hours: 0h
                    </div>
                    
                    <div class="teacher-headers">
                        <div class="teacher-name-label">Teacher Name</div>
                        <div class="teacher-hours-label">Hours</div>
                        <div style="width: 70px;"></div>
                    </div>
                    
                    <div id="teachersContainer">
                        <div class="teacher-input-row">
                            <input type="text" name="teacher" placeholder="Teacher Name 1" required>
                            <input type="number" name="teacherHours" min="1" max="10" placeholder="Hours" required>
                            <button type="button" class="remove-btn" onclick="removeTeacher(this)">🗑️ Remove</button>
                        </div>
                    </div>
                    <button type="button" class="add-teacher-btn" onclick="addTeacherField()">+ Add Another Teacher</button>
                </div>
            </div>
              <button type="submit">✅ Add Subject</button>
        </form>
        
        <a href="index.jsp">← Back to Dashboard</a>
    </div>
</body>
</html>