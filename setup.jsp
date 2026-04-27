<%@ page contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>System Configuration - Smart Timetable</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: Arial, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); min-height: 100vh; padding: 20px; }
        .container { background: white; padding: 40px; border-radius: 10px; max-width: 900px; margin: 0 auto; box-shadow: 0 10px 25px rgba(0,0,0,0.2); }
        h1 { color: #333; text-align: center; margin-bottom: 30px; }
        h3 { color: #333; margin-top: 30px; margin-bottom: 15px; font-size: 18px; }
        .form-group { margin-bottom: 20px; }
        label { display: block; margin-bottom: 8px; font-weight: bold; color: #555; }
        input, select { width: 100%; padding: 10px; border: 1px solid #ddd; border-radius: 4px; font-size: 14px; }
        input:focus, select:focus { outline: none; border-color: #667eea; box-shadow: 0 0 5px rgba(102, 126, 234, 0.3); }
        .info { background: #e3f2fd; color: #1565c0; padding: 12px; border-radius: 4px; margin-bottom: 20px; border-left: 4px solid #1565c0; font-size: 13px; }
        .button-group { display: flex; gap: 10px; margin-top: 30px; }
        button { flex: 1; padding: 12px; background: #667eea; color: white; border: none; border-radius: 4px; cursor: pointer; font-size: 16px; font-weight: bold; }
        button:hover { background: #764ba2; }
        .danger-btn { background: #f44336; }
        .danger-btn:hover { background: #da190b; }
        a { color: #667eea; text-decoration: none; display: block; margin-top: 15px; text-align: center; }
        a:hover { text-decoration: underline; }
        .success { background: #c8e6c9; color: #2e7d32; padding: 12px; border-radius: 4px; margin-bottom: 20px; }
        .error { background: #ffcdd2; color: #c62828; padding: 12px; border-radius: 4px; margin-bottom: 20px; }
        .warning { background: #fff3cd; color: #856404; padding: 12px; border-radius: 4px; margin-bottom: 20px; border-left: 4px solid #ffc107; }
        .row { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
        .calc-info { background: #f5f5f5; padding: 12px; border-radius: 4px; font-size: 13px; color: #666; margin-top: 8px; border-left: 4px solid #667eea; }
        small { display: block; color: #999; font-size: 12px; margin-top: 5px; }
    </style>
</head>
<body>
    <div class="container">        <h1>Configure Timetable System</h1>
          <%
            String error = request.getParameter("error");
            String msg = request.getParameter("msg");
            if ("1".equals(error)) {
        %>
            <div class="error">Error saving configuration. Please try again.</div>
        <%
            } else if ("time".equals(error)) {
        %>
            <div class="error">Error: Start time must be before end time.</div>
        <%
            } else if ("breaks".equals(error)) {
        %>
            <div class="error">Error: Breaks exceed total available time per day. Reduce break durations or increase end time.</div>
        <%
            } else if ("slots".equals(error)) {
        %>
            <div class="error">Error: After accounting for breaks, time is too short for the number of slots. Increase end time, reduce breaks, or reduce total slots.</div>
        <%
            } else if ("format".equals(error)) {
        %>
            <div class="error">Error: Invalid number format in configuration.</div>
        <%
            } else if ("cleared".equals(msg)) {
        %>
            <div class="success">All data cleared successfully. You can now reconfigure the system.</div>
        <%
            }
        %>
        
        <div class="info">
            <strong>CONFIGURATION STEPS:</strong><br>
            1. Set starting and ending times of the school day<br>
            2. Choose slot duration and configure breaks<br>
            3. System will verify total slots fits within your time range<br>
            4. Save and start adding subjects
        </div>        <form method="POST" action="saveConfig">
            <%
                model.Config sysConfig = dao.ConfigDAO.getConfig();
                String startTime = (sysConfig != null) ? sysConfig.getStartTime() : "08:00";
                String endTime = (sysConfig != null) ? sysConfig.getEndTime() : "16:00";
                int slotDuration = (sysConfig != null) ? sysConfig.getSlotDurationMinutes() : 60;
                int numDays = (sysConfig != null) ? sysConfig.getNumberOfDays() : 5;
                int numBreaks = (sysConfig != null) ? sysConfig.getNumberOfBreaks() : 0;
            %>
            <h3>Daily Schedule</h3>
            
            <div class="row">
                <div class="form-group">
                    <label for="startTime">Start Time:</label>
                    <input type="time" id="startTime" name="startTime" value="<%= startTime %>" required onchange="calculateSlots()">
                    <small>School day starts at this time</small>
                </div>

                <div class="form-group">
                    <label for="endTime">End Time:</label>
                    <input type="time" id="endTime" name="endTime" value="<%= endTime %>" required onchange="calculateSlots()">
                    <small>School day ends at this time</small>
                </div>
            </div>            <h3>Slot Configuration</h3>
            
            <div class="row">
                <div class="form-group">
                    <label for="slotDuration">Duration Per Slot:</label>
                    <select id="slotDuration" name="slotDuration" required onchange="calculateSlots()">
                        <option value="30" <%= slotDuration == 30 ? "selected" : "" %>>30 minutes</option>
                        <option value="60" <%= slotDuration == 60 ? "selected" : "" %>>1 hour</option>
                        <option value="90" <%= slotDuration == 90 ? "selected" : "" %>>1.5 hours</option>
                        <option value="120" <%= slotDuration == 120 ? "selected" : "" %>>2 hours</option>
                    </select>
                </div>

                <div class="form-group">
                    <label for="numberOfDays">Working Days Per Week:</label>
                    <input type="number" id="numberOfDays" name="numberOfDays" min="1" max="7" value="<%= numDays %>" required onchange="calculateSlots()">
                    <small>How many days per week? (e.g., 5 for Mon-Fri)</small>
                </div>
            </div>

            <div class="row">
                <div class="form-group">
                    <label for="totalSlots">Total Slots Per Week:</label>
                    <input type="number" id="totalSlots" name="totalSlots" min="1" max="500" value="40" required onchange="calculateSlots()">
                    <small>Example: 5 days × 8 hours per day = 40 slots (if 1 hour per slot)</small>
                </div>
            </div>

            <div class="calc-info" id="calcInfo">
                Available slots from selected time range: <strong id="availableSlots">8</strong> slots<br>
                Total slots needed: <strong id="neededSlots">40</strong> slots
            </div>            <h3>Break Configuration</h3>
            
            <div class="form-group">
                <label for="numberOfBreaks">Number of Breaks Per Day:</label>
                <input type="number" id="numberOfBreaks" name="numberOfBreaks" min="0" max="10" value="2" required onchange="updateBreakFields()">
                <small>How many breaks per day? (0 = no breaks)</small>
            </div>

            <div id="breaksList" style="margin-top: 20px;">
                <!-- Break duration inputs will be dynamically added here -->
            </div>

            <div class="break-summary" id="breakSummary" style="margin-top: 15px; padding: 12px; background: #f0f0f0; border-radius: 4px; display: none;">
                <strong>Break Details:</strong><br>
                <span id="breakTotalTime">Total break time per day: 0 minutes</span><br>
                <span id="breakSlotTime">Time available for slots: </span>
            </div>

            <div class="button-group">
                <button type="submit">Save Configuration</button>
                <button type="button" class="danger-btn" onclick="if(confirm('Clear all data and start fresh?')) window.location='clearData'">Clear All Data</button>
            </div>
        </form>

        <a href="index.jsp">← Back to Home</a>
    </div>    <script>
        function updateBreakFields(initialValues) {
            var numberOfBreaks = parseInt(document.getElementById('numberOfBreaks').value);
            var breaksList = document.getElementById('breaksList');
            
            // If fields already exist and count matches, don't rebuild
            if (!initialValues && breaksList.children.length === numberOfBreaks) return;
            
            breaksList.innerHTML = '';
            if (numberOfBreaks > 0) {
                for (var i = 1; i <= numberOfBreaks; i++) {
                    var val = (initialValues && initialValues[i-1]) ? initialValues[i-1] : 30;
                    var breakDiv = document.createElement('div');
                    breakDiv.className = 'form-group';
                    breakDiv.innerHTML = `
                        <label for="breakDuration\${i}">Break \${i} Duration (Minutes):</label>
                        <input type="number" id="breakDuration\${i}" name="breakDuration\${i}" min="1" max="120" value="\${val}" onchange="calculateSlots()">
                        <small>Duration for break \${i}</small>
                    `;
                    breaksList.appendChild(breakDiv);
                }
                document.getElementById('breakSummary').style.display = 'block';
            } else {
                document.getElementById('breakSummary').style.display = 'none';
            }
            calculateSlots();
        }

        function calculateSlots() {
            var startTime = document.getElementById('startTime').value;
            var endTime = document.getElementById('endTime').value;
            var slotDuration = parseInt(document.getElementById('slotDuration').value);
            var numberOfDays = parseInt(document.getElementById('numberOfDays').value);
            var numberOfBreaks = parseInt(document.getElementById('numberOfBreaks').value);
            var totalSlots = parseInt(document.getElementById('totalSlots').value);

            if (startTime && endTime) {
                var startParts = startTime.split(':');
                var endParts = endTime.split(':');
                var startHour = parseInt(startParts[0]);
                var startMin = parseInt(startParts[1]);
                var endHour = parseInt(endParts[0]);
                var endMin = parseInt(endParts[1]);

                // Calculate total minutes per day
                var totalMinutesPerDay = (endHour * 60 + endMin) - (startHour * 60 + startMin);
                
                // Calculate total break time per day
                var totalBreakTimePerDay = 0;
                var breakDurations = [];
                for (var i = 1; i <= numberOfBreaks; i++) {
                    var breakDurationElement = document.getElementById('breakDuration' + i);
                    if (breakDurationElement) {
                        var breakDuration = parseInt(breakDurationElement.value);
                        breakDurations.push(breakDuration);
                        totalBreakTimePerDay += breakDuration;
                    }
                }
                
                // Calculate available time for slots (excluding breaks)
                var availableMinutesForSlots = totalMinutesPerDay - totalBreakTimePerDay;
                var slotsPerDay = Math.floor(availableMinutesForSlots / slotDuration);
                
                // Calculate total available slots for the week
                var availableSlots = slotsPerDay * numberOfDays;

                // Update display
                var slotsInfo = slotsPerDay + ' lectures/day × ' + numberOfDays + ' days';
                if (numberOfBreaks > 0) {
                    slotsInfo += ' (after ' + totalBreakTimePerDay + 'min total breaks)';
                }
                document.getElementById('availableSlots').textContent = availableSlots + ' (' + slotsInfo + ')';
                document.getElementById('neededSlots').textContent = totalSlots;

                // Update break summary
                if (numberOfBreaks > 0) {
                    var breakSummaryText = breakDurations.length > 0 ? breakDurations.join('min, ') + 'min' : '0min';
                    document.getElementById('breakTotalTime').textContent = 'Break durations: ' + breakSummaryText + ' (Total: ' + totalBreakTimePerDay + ' minutes)';
                    document.getElementById('breakSlotTime').textContent = 'Net teaching time: ' + availableMinutesForSlots + ' minutes = ' + slotsPerDay + ' lectures per day';
                }

                // Color coding based on validation
                var calcInfo = document.getElementById('calcInfo');
                if (availableSlots >= totalSlots) {
                    calcInfo.style.background = '#c8e6c9';
                    calcInfo.style.color = '#2e7d32';
                    calcInfo.style.borderLeftColor = '#2e7d32';
                } else {
                    calcInfo.style.background = '#ffcdd2';
                    calcInfo.style.color = '#c62828';
                    calcInfo.style.borderLeftColor = '#c62828';
                }
            }
        }

        window.addEventListener('DOMContentLoaded', function() {
            // Collect initial values from JSP-rendered fields
            var initialValues = [];
            var num = parseInt(document.getElementById('numberOfBreaks').value);
            for(var i=1; i<=num; i++) {
                var el = document.getElementById('breakDuration' + i);
                if(el) initialValues.push(el.value);
            }
            
            if (initialValues.length > 0) {
                updateBreakFields(initialValues);
            } else {
                updateBreakFields();
            }
            calculateSlots();
        });
    </script>
</body>
</html>
